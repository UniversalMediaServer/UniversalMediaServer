/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is a free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51
 * Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package net.pms.network.mediaserver.servlets;

import jakarta.servlet.AsyncContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.pms.configuration.RendererConfigurations;
import net.pms.dlna.DLNAImageInputStream;
import net.pms.dlna.DLNAImageProfile;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.dlna.protocolinfo.PanasonicDmpProfiles;
import net.pms.encoders.HlsHelper;
import net.pms.encoders.ResourceVariantHls;
import net.pms.encoders.ImageEngine;
import net.pms.formats.Format;
import net.pms.formats.v2.SubtitleType;
import net.pms.image.BufferedImageFilterChain;
import net.pms.image.ImagesUtil;
import net.pms.io.OutputParams;
import net.pms.io.ProcessWrapper;
import net.pms.io.SizeLimitInputStream;
import net.pms.media.MediaInfo;
import net.pms.media.MediaType;
import net.pms.media.subtitle.MediaSubtitle;
import net.pms.network.HTTPResource;
import net.pms.network.StartStopListener;
import net.pms.network.mediaserver.MediaServer;
import net.pms.network.mediaserver.MediaServerRequest;
import net.pms.network.mediaserver.MediaServerRequestType;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.DlnaHelper;
import net.pms.parsers.YoutubeParser;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.service.Services;
import net.pms.service.sleep.SleepManager;
import net.pms.store.IcyMetadataSource;
import net.pms.store.MediaStoreIds;
import net.pms.store.ResourceVariant;
import net.pms.store.ResourceVariants;
import net.pms.store.StoreItem;
import net.pms.store.StoreResource;
import net.pms.store.ThumbnailStore;
import net.pms.store.item.ResourceVariantItem;
import net.pms.store.item.WebStream;
import net.pms.util.ByteRange;
import net.pms.util.FullyPlayed;
import net.pms.util.Range;
import net.pms.util.SortedHeaderMap;
import net.pms.util.StringUtil;
import net.pms.util.SubtitleUtils;
import net.pms.util.TimeRange;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This is the core stream server.
 *
 * It serve media stream, thumbnails and subtitles for media items.
 */
@WebServlet(name = "MEDIA HTTP SERVER", urlPatterns = { "/ums" }, displayName = "Media Server Servlet")
public class MediaServerServlet extends MediaServerHttpServlet {

	private static final Logger LOGGER = LoggerFactory.getLogger(MediaServerServlet.class);
	private static final SimpleDateFormat SDF = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss", Locale.US);
	private static final String GET = "GET";
	private static final String HEAD = "HEAD";
	private static final int BUFFER_SIZE = 8 * 1024;
	private static final String HTTP_HEADER_RANGE_PREFIX = "bytes=";
	private static final Pattern YOUTUBE_BYTE_RANGE = Pattern.compile("bytes=(?:[0-9]+-[0-9]*|-[0-9]+)", Pattern.CASE_INSENSITIVE);
	private static final Pattern YOUTUBE_CONTENT_RANGE = Pattern.compile("bytes ([0-9]+)-([0-9]+)/([0-9]+)");

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		doGetHead(req, resp);
	}

	protected void doGetHead(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Renderer renderer = null;
		try {
			String uri = req.getRequestURI();
			MediaServerRequest mediaServerRequest = new MediaServerRequest(uri);
			if (mediaServerRequest.isBadRequest()) {
				// Bad Request
				if (LOGGER.isTraceEnabled()) {
					logHttpServletRequest(req, "");
				}
				respondBadRequest(req, resp);
				return;
			}

			if (CONFIGURATION.isAuthenticationEnabled()) {
				// Authentication enabled: the renderer is bound to the browse
				// UUID (2-box setup)
				// and access is filtered per account/renderer.
				renderer = ConnectedRenderers.getUuidRenderer(mediaServerRequest.getUuid());

				if (renderer == null) {
					renderer = ConnectedRenderers.getRendererBySocketAddress(getInetAddress(req));
					if (renderer != null && !mediaServerRequest.getUuid().equals(renderer.getId())) {
						if (LOGGER.isTraceEnabled()) {
							LOGGER.trace("Recognized media renderer \"{}\" is not matching UUID \"{}\"", renderer.getRendererName(),
								mediaServerRequest.getUuid());
						}
					}
				}

				if (renderer == null) {
					// If uuid not known, it mean the renderer is not registred
					if (LOGGER.isTraceEnabled()) {
						logHttpServletRequest(req, "");
					}
					// Forbidden
					respondForbidden(req, resp);
					return;
				}

				if (!renderer.isAllowed()) {
					if (LOGGER.isTraceEnabled()) {
						logHttpServletRequest(req, "", getRendererNameForLogging(req, renderer));
						LOGGER.trace("Recognized media renderer \"{}\" is not allowed", renderer.getRendererName());
					}
					// Unauthorized
					respondUnauthorized(req, resp);
					return;
				}
			} else {
				// Authentication disabled: flexible 3-box UPnP setup. The
				// browse UUID in the URL
				// belongs to the control point, not the playback renderer, so
				// identify the real
				// renderer just-in-time from the request headers (User-Agent
				// etc.) and IP.
				// Transcoding is then resolved for that renderer via its own
				// media store.
				SortedHeaderMap headerMap = getHeaderMapFromRequest(req);
				renderer = ConnectedRenderers.getRendererConfigurationByHeaders(headerMap, getInetAddress(req));
				if (renderer == null) {
					// Fallback to IP association
					renderer = ConnectedRenderers.getRendererBySocketAddress(getInetAddress(req));
				}
				if (renderer == null) {
					if (LOGGER.isTraceEnabled()) {
						LOGGER.trace("Renderer not identified by header or address, using default renderer. Request headers were: {}",
							headerMap);
					}
					renderer = RendererConfigurations.getDefaultRenderer();
				}
			}

			if (req.getHeader("X-PANASONIC-DMP-Profile") != null) {
				PanasonicDmpProfiles.parsePanasonicDmpProfiles(req.getHeader("X-PANASONIC-DMP-Profile"), renderer);
			}

			if (LOGGER.isTraceEnabled()) {
				logHttpServletRequest(req, null, getRendererNameForLogging(req, renderer));
			}

			String method = req.getMethod().toUpperCase();

			if (GET.equals(method) || HEAD.equals(method)) {
				boolean variantPath = mediaServerRequest.isMediaRequest() &&
					ResourceVariants.isVariantPath(mediaServerRequest.getOptionalPath());
				ResourceVariant variant = variantPath ? ResourceVariants.fromPath(mediaServerRequest.getOptionalPath()) : null;
				if (variantPath && variant == null) {
					respondNotFound(req, resp);
					return;
				}
				// Get resource
				StoreResource resource = null;
				if (!CONFIGURATION.isAuthenticationEnabled() && (mediaServerRequest.getRequestType() == MediaServerRequestType.THUMBNAIL ||
					variantPath) && ControlPoint.getRenderer() != null) {
					resource = ControlPoint.getRenderer().getMediaStore().getResource(mediaServerRequest.getResourceId());
				}
				if (resource == null) {
					resource = renderer.getMediaStore().getResource(mediaServerRequest.getResourceId());
				}
				if (resource == null) {
					// resource not found
					respondNotFound(req, resp);
					return;
				}
				switch (mediaServerRequest.getRequestType()) {
					case MEDIA -> {
						if (variant != null) {
							if (!(resource instanceof StoreItem source) || !source.isCodeValid(source)) {
								respondForbidden(req, resp);
								return;
							}
							try {
								String filename = mediaServerRequest.getOptionalPath().split("/", 3)[2];
								StoreItem fallback = variant == ResourceVariant.ORIGINAL ?
									originalTranscodeFallback(source, renderer, mediaServerRequest.getResourceId()) : null;
								if (fallback != null) {
									sendMediaResponse(req, resp, renderer, fallback, filename);
								} else {
									sendVariantResponse(req, resp, renderer, ResourceVariants.bind(source, renderer, variant), filename);
								}
							} catch (IllegalArgumentException e) {
								respondNotFound(req, resp);
							} catch (IOException e) {
								LOGGER.debug("Cannot serve representation {}: {}", variant.getId(), e.getMessage());
								resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
							}
						} else {
							sendMediaResponse(req, resp, renderer, resource, mediaServerRequest.getOptionalPath());
						}
					}
					case THUMBNAIL -> {
						sendThumbnailResponse(req, resp, renderer, resource, mediaServerRequest.getOptionalPath());
					}
					case SUBTITLES -> {
						sendSubtitlesResponse(req, resp, renderer, resource);
					}
					default -> {
						// Bad Request
						respondBadRequest(req, resp);
					}
				}
			} else {
				// Method Not Allowed
				respondNotAllowed(req, resp);
			}
		} catch (IOException e) {
			String message = e.getMessage();
			if (message != null && LOGGER.isTraceEnabled()) {
				if (message.equals("Connection reset by peer")) {
					LOGGER.trace("Http request from {}: {}", getRendererNameForLogging(req, renderer), message);
				}
			} else {
				LOGGER.error("Http request error:", e);
			}
		}
	}

	static StoreItem originalTranscodeFallback(StoreItem source, Renderer renderer, String resourceId) {
		Format format = source.getFormat();
		if (format == null || format.isCompatible(source, renderer) ||
			source instanceof WebStream && renderer.getFormatConfiguration() != null &&
			renderer.getFormatConfiguration().supportsMimeType(ResourceVariants.sourceMimeType(source))) {
			return null;
		}

		StoreResource deviceResource = source.getDefaultRenderer() == renderer ? source : renderer.getMediaStore().getResource(resourceId);
		if (deviceResource instanceof StoreItem item && item.isCodeValid(item) && item.isTranscoded()) {
			LOGGER.debug("Serving the renderer's transcode for {} because {} cannot stream the original", resourceId, renderer.getRendererName());
			return item;
		}
		return null;
	}

	private SortedHeaderMap getHeaderMapFromRequest(HttpServletRequest req) {
		SortedHeaderMap headerMap = new SortedHeaderMap();
		for (String headerField : Collections.list(req.getHeaderNames())) {
			headerMap.put(headerField, req.getHeader(headerField));
		}
		return headerMap;
	}

	private static void sendResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer, int code, String message,
		String contentType) throws IOException {
		resp.setHeader("Server", MediaServer.getServerName());
		resp.setContentType(contentType);
		if (StringUtils.isEmpty(message)) {
			// No response data. Seems we are merely serving up headers.
			resp.setContentLength(0);
			resp.setStatus(204);
			if (LOGGER.isTraceEnabled()) {
				logHttpServletResponse(req, resp, null, false, getRendererNameForLogging(req, renderer));
			}
			return;
		}
		// A response message was constructed; convert it to data ready to be
		// sent.
		byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
		resp.setContentLength(bytes.length);
		resp.setStatus(code);
		// HEAD requests only require headers to be set, no need to set
		// contents.
		if (!HEAD.equalsIgnoreCase(req.getMethod())) {
			// Not a HEAD request, so set the contents of the response.
			try (OutputStream os = resp.getOutputStream()) {
				os.write(bytes);
			} catch (Exception e) {
				LOGGER.debug("Error sending response: " + e);
			}
		}
		if (LOGGER.isTraceEnabled()) {
			logHttpServletResponse(req, resp, message, false, getRendererNameForLogging(req, renderer));
		}
	}

	private static void sendResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer, int code,
		InputStream inputStream) throws IOException {
		sendResponse(req, resp, renderer, code, inputStream, -2, true, null);
	}

	private static void sendResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer, int code, InputStream inputStream, long cLoverride, boolean writeStream, StartStopListener startStopListener) throws IOException {
		sendResponse(req, resp, renderer, code, inputStream, cLoverride, writeStream, startStopListener, false);
	}

	private static void sendResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer, int code, InputStream inputStream, long cLoverride, boolean writeStream, StartStopListener startStopListener, boolean noTimeout) throws IOException {
		// There is an input stream to send as a response.
		resp.setHeader("Server", MediaServer.getServerName());
		AsyncContext async = req.startAsync();
		if (noTimeout) {
			// Full-track HLS subtitle extraction uses the cache's encoder progress timeout.
			async.setTimeout(0);
		}
		if (inputStream == null) {
			// No input stream. Seems we are merely serving up headers.
			resp.setContentLength(0);
			resp.setStatus(204);
			if (LOGGER.isTraceEnabled()) {
				logHttpServletResponse(req, resp, null, false, getRendererNameForLogging(req, renderer));
			}
			async.complete();
			return;
		}
		long contentLength = 0;
		if (cLoverride > -2) {
			// Content-Length override has been set, send or omit as appropriate
			if (cLoverride == 0) {
				// mean no content, HttpExchange use the -1 value for it.
				contentLength = -1;
			} else if (cLoverride > -1 && cLoverride != StoreResource.TRANS_SIZE) {
				// Since PS3 firmware 2.50, it is wiser not to send an arbitrary
				// Content-Length,
				// as the PS3 will display a network error and request the last
				// seconds of the
				// transcoded video. Better to send no Content-Length at all.
				contentLength = cLoverride;
			} else if (cLoverride == -1) {
				// chunked, HttpExchange use the 0 value for it.
				contentLength = 0;
			}
		} else {
			contentLength = inputStream.available();
			LOGGER.trace("Available Content-Length: {}", contentLength);
		}
		if (contentLength > 0) {
			resp.setContentLengthLong(contentLength);
		}
		// Send the response headers to the client.
		resp.setStatus(code);
		if (LOGGER.isTraceEnabled()) {
			logHttpServletResponse(req, resp, null, true, getRendererNameForLogging(req, renderer));
		}
		// send only if no HEAD method is being used.
		if (writeStream && !HEAD.equalsIgnoreCase(req.getMethod())) {
			// Send the response body to the client in chunks.
			OutputStream os = new BufferedOutputStream(resp.getOutputStream(), BUFFER_SIZE);
			copyStreamAsync(inputStream, os, async, startStopListener);
		} else {
			if (HEAD.equalsIgnoreCase(req.getMethod()) && contentLength < 1) {
				resp.flushBuffer();
			}
			try {
				inputStream.close();
			} catch (IOException ioe) {
				LOGGER.error("Caught exception", ioe);
			}
			async.complete();
		}
	}

	/**
	 * Fixed representation URLs do not pass through automatic renderer format
	 * selection.
	 */
	static void sendVariantResponse(HttpServletRequest req, HttpServletResponse resp, Renderer renderer, ResourceVariantItem item)
		throws IOException {
		sendVariantResponse(req, resp, renderer, item, "stream." + item.getVariant().getExtension());
	}

	static void sendVariantResponse(HttpServletRequest req, HttpServletResponse resp, Renderer renderer,
		ResourceVariantItem item, String filename) throws IOException {
		if (item.getVariant().isHls()) {
			sendHlsVariantResponse(req, resp, renderer, item, filename);
			return;
		}
		boolean original = item.getVariant() == ResourceVariant.ORIGINAL;
		long length = original && !item.isUnboundedLiveStream() && item.length() != StoreResource.TRANS_SIZE ? item.length() : -1;
		boolean seekable = length >= 0;
		if (req.getHeader("timeseekrange.dlna.org") != null) {
			resp.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
			return;
		}
		resp.setHeader("Server", MediaServer.getServerName());
		resp.setContentType(item.getMimeType());
		resp.setHeader("Accept-Ranges", seekable ? "bytes" : "none");
		if (req.getHeader("getcontentfeatures.dlna.org") != null) {
			resp.setHeader("ContentFeatures.DLNA.ORG",
				"DLNA.ORG_OP=" + (seekable ? "01" : "00") + ";DLNA.ORG_CI=" + (original ? "0" : "1"));
		}
		long start = 0;
		long end = seekable ? length - 1 : -1;
		int status = 200;
		if (seekable && req.getHeader("Range") != null) {
			List<ByteRange> ranges = parseRanges(req.getHeader("Range"), length);
			if (ranges.size() != 1) {
				resp.setHeader("Content-Range", "bytes */" + length);
				resp.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
				return;
			}
			start = ranges.getFirst().getStartOrZero();
			end = ranges.getFirst().getEnd();
			resp.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + length);
			status = 206;
		}
		long contentLength = seekable ? end - start + 1 : -1;
		if (contentLength >= 0) {
			resp.setContentLengthLong(contentLength);
		}
		resp.setStatus(status);
		if (HEAD.equalsIgnoreCase(req.getMethod())) {
			// Inspecting a representation must not launch its transcoder or
			// open the source.
			resp.flushBuffer();
			return;
		}
		InputStream input;
		if ("1".equals(req.getHeader("Icy-MetaData")) && item.isIcyMetadataEnabled()) {
			int interval = item.getIcyMetaInt();
			resp.setHeader("icy-metaint", Integer.toString(interval));
			input = item.getIcyInputStream(interval);
		} else {
			input = item.getInputStream(new ByteRange(start, end >= 0 ? end : null));
		}
		if (input == null) {
			throw new IOException("Cannot open the requested representation");
		}
		sendResponse(req, resp, renderer, status, input, contentLength, true, new StartStopListener(req.getRemoteAddr(), item));
	}

	private static void sendHlsVariantResponse(HttpServletRequest req, HttpServletResponse resp, Renderer renderer,
		ResourceVariantItem item, String filename) throws IOException {
		if (req.getHeader("timeseekrange.dlna.org") != null) {
			resp.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
			return;
		}
		resp.setHeader("Accept-Ranges", "none");
		if (req.getHeader("getcontentfeatures.dlna.org") != null) {
			resp.setHeader("ContentFeatures.DLNA.ORG", "DLNA.ORG_OP=00;DLNA.ORG_CI=1");
		}
		if (!filename.contains("/") && filename.endsWith(".m3u8")) {
			respond(req, resp, ResourceVariantHls.playlist(item), 200, item.getMimeType());
			return;
		}
		ResourceVariantHls.Segment segment = ResourceVariantHls.segment(item, filename);
		if (segment == null) {
			respondNotFound(req, resp);
			return;
		}
		resp.setContentType("video/mp2t");
		resp.setStatus(200);
		if (HEAD.equalsIgnoreCase(req.getMethod())) {
			resp.flushBuffer();
			return;
		}
		InputStream input = item.getHlsSegmentInputStream(segment);
		sendResponse(req, resp, renderer, 200, input, -1, true, new StartStopListener(req.getRemoteAddr(), item));
	}

	static void sendMediaResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer, StoreResource resource,
		String filename) throws IOException {
		// Request to retrieve a file
		if (resource instanceof StoreItem item) {
			if (item instanceof WebStream webStream) {
				webStream.prepareForPlayback();
			}
			TimeRange timeseekrange = getTimeSeekRange(req.getHeader("timeseekrange.dlna.org"));
			long itemLength = item.length();
			ByteRange requestedRange = getRequestedRange(req.getHeader("Range"), itemLength);
			ByteRange range = requestedRange == null ? new ByteRange(0L, 0L) : requestedRange;
			int status = (range.getStart() != 0 || range.getEnd() != 0) ? 206 : 200;
			StartStopListener startStopListener = null;
			InputStream inputStream = null;
			long cLoverride = -2; // Nonnegative values set Content-Length; -1 omits it.

			if (req.getHeader("transfermode.dlna.org") != null) {
				resp.setHeader("TransferMode.DLNA.ORG", req.getHeader("transfermode.dlna.org"));
			}
			String contentFeatures = req.getHeader("getcontentfeatures.dlna.org");
			String samsungMediaInfo = req.getHeader("getmediainfo.sec");

			// LibraryResource was found.
			if (filename.endsWith("/chapters.vtt")) {
				respond(req, resp, HlsHelper.getChaptersWebVtt(item), 200, HTTPResource.WEBVTT_TYPEMIME);
				return;
			} else if (filename.endsWith("/chapters.json")) {
				respond(req, resp, HlsHelper.getChaptersHls(item), 200, HTTPResource.WEBVTT_TYPEMIME);
				return;
			} else if (filename.startsWith("hls/")) {
				// HLS
				if (filename.endsWith(".m3u8")) {
					// HLS rendition m3u8 file
					String rendition = filename.replace("hls/", "").replace(".m3u8", "");
					if (HlsHelper.getByKey(rendition) != null) {
						String baseUrl = MediaServerRequest.getMediaURL(renderer.getUUID()).toString();
						respond(req, resp, HlsHelper.getHLSm3u8ForRendition(item, renderer, baseUrl, rendition), 200,
							HTTPResource.HLS_TYPEMIME);
					} else {
						respondNotFound(req, resp);
					}
				} else {
					// HLS stream request
					inputStream = HlsHelper.getInputStream("/" + filename, item);
					if (inputStream != null) {
						if (filename.endsWith(".ts")) {
							resp.setContentType(HTTPResource.MPEGTS_BYTESTREAM_TYPEMIME);
							startStopListener = new StartStopListener(req.getRemoteAddr(), item);
							LOGGER.trace("Sending inputstream for " + filename);
							sendResponse(req, resp, renderer, 200, inputStream, StoreResource.TRANS_SIZE, true, startStopListener);
						} else if (filename.endsWith(".vtt")) {
							resp.setContentType(HTTPResource.WEBVTT_TYPEMIME);
							LOGGER.trace("Sending inputstream for " + filename);
							sendResponse(req, resp, renderer, 200, inputStream, StoreResource.TRANS_SIZE, true, null, true);
						}
					} else {
						LOGGER.error("No inputstream for " + filename);
						sendResponse(req, resp, renderer, 404, null);
					}
				}
				return;
			} else if (filename.endsWith("_transcoded_to.m3u8")) {
				// HLS start m3u8 file
				if (contentFeatures != null) {
					// only time seek, transcoded
					resp.setHeader("ContentFeatures.DLNA.ORG",
						"DLNA.ORG_OP=10;DLNA.ORG_CI=01;DLNA.ORG_FLAGS=01700000000000000000000000000000");

					if (item.getMediaInfo() != null && item.getMediaInfo().getDurationInSeconds() > 0) {
						String durationStr = String.format(Locale.ENGLISH, "%.3f", item.getMediaInfo().getDurationInSeconds());
						resp.setHeader("TimeSeekRange.dlna.org", "npt=0-" + durationStr + "/" + durationStr);
						resp.setHeader("X-AvailableSeekRange", "npt=0-" + durationStr);
					}
				}
				if (samsungMediaInfo != null && item.getMediaInfo() != null && item.getMediaInfo().getDurationInSeconds() > 0) {
					resp.setHeader("MediaInfo.sec", "SEC_Duration=" + (long) (item.getMediaInfo().getDurationInSeconds() * 1000));
				}

				String baseUrl = MediaServerRequest.getMediaURL(renderer.getUUID()).toString();
				sendResponse(req, resp, renderer, 200, HlsHelper.getHLSm3u8(item, renderer, baseUrl), HTTPResource.HLS_TYPEMIME);
				return;
			} else if (item.getMediaInfo() != null && item.getMediaInfo().getMediaType() == MediaType.IMAGE && item.isCodeValid(item)) {
				// This is a request for an image
				SleepManager sleepManager = Services.sleepManager();
				if (sleepManager != null) {
					sleepManager.postponeSleep();
				}
				String updateId = MediaStoreIds.getObjectUpdateIdAsString(resource.getLongId());
				String etag = req.getHeader("If-None-Match");
				if (etag != null && etag.equals(updateId)) {
					respondNotModified(req, resp);
					return;
				}
				if (updateId != null) {
					resp.setHeader("etag", updateId);
				}
				DLNAImageProfile imageProfile = ImagesUtil.parseImageRequest(filename, null);
				if (imageProfile == null) {
					// Parsing failed for some reason, we'll have to pick a
					// profile
					if (item.getMediaInfo().getImageInfo() != null && item.getMediaInfo().getImageInfo().getFormat() != null) {
						imageProfile = switch (item.getMediaInfo().getImageInfo().getFormat()) {
							case GIF -> DLNAImageProfile.GIF_LRG;
							case PNG -> DLNAImageProfile.PNG_LRG;
							default -> DLNAImageProfile.JPEG_LRG;
						};
					} else {
						imageProfile = DLNAImageProfile.JPEG_LRG;
					}
				}
				resp.setContentType(imageProfile.getMimeType().toString());
				resp.setHeader("Accept-Ranges", "bytes");
				if (isHttp10(req)) {
					resp.setHeader("Expires", getFutureDate() + " GMT");
				} else {
					// We have ETag support
					resp.setHeader("Cache-Control", "no-cache");
				}
				try {
					InputStream imageInputStream;
					if (item.isTranscoded() && item.getTranscodingSettings().getEngine() instanceof ImageEngine) {
						ProcessWrapper transcodeProcess = item.getTranscodingSettings().getEngine().launchTranscode(item,
							item.getMediaInfo(), new OutputParams(CONFIGURATION));
						imageInputStream = transcodeProcess != null ? transcodeProcess.getInputStream(0) : null;
					} else {
						imageInputStream = item.getInputStream();
					}
					if (imageInputStream == null) {
						LOGGER.warn("Input stream returned for \"{}\" was null, no image will be sent to renderer", filename);
					} else {
						inputStream = DLNAImageInputStream.toImageInputStream(imageInputStream, imageProfile, false);
						if (contentFeatures != null) {
							resp.setHeader("ContentFeatures.DLNA.ORG", DlnaHelper.getDlnaImageContentFeatures(item, imageProfile, false));
						}
						if (inputStream != null && (range.getStart() > 0 || range.getEnd() > 0)) {
							if (range.getStart() > 0) {
								inputStream.skip(range.getStart());
							}
							inputStream = StoreItem.wrap(inputStream, range.getEnd(), range.getStart());
						}
					}
				} catch (IOException ie) {
					respondUnsupportedMediaType(req, resp);
					LOGGER.debug("Could not send image \"{}\": {}", item.getName(),
						ie.getMessage() != null ? ie.getMessage() : ie.getClass().getSimpleName());
					LOGGER.trace("", ie);
					return;
				}
			} else if (item.isCodeValid(item)) {
				if (item.isDirectYouTubeVideo()) {
					sendDirectYouTubeResponse(req, resp, renderer, item);
					return;
				}
				// This is a request for a regular file.

				// If range has not been initialized yet and the LibraryResource
				// has its
				// own start and end defined, initialize range with those values
				// before
				// requesting the input stream.
				TimeRange splitRange = item.getSplitRange();

				if (timeseekrange.getStart() == null && splitRange.getStart() != null) {
					timeseekrange.setStart(splitRange.getStart());
				}

				if (timeseekrange.getEnd() == null && splitRange.getEnd() != null) {
					timeseekrange.setEnd(splitRange.getEnd());
				}

				long totalsize = itemLength;
				boolean unknownTranscodedLength = item.isChunkedTranscode(renderer);
				boolean unboundedLiveStream = item.isUnboundedLiveStream();
				if (unknownTranscodedLength || unboundedLiveStream) {
					// These streams do not support byte seeking, even when a client sends a Range header.
					range = new ByteRange(0L, 0L);
					status = HttpServletResponse.SC_OK;
				}
				boolean boundedTranscodeRange = totalsize == StoreResource.TRANS_SIZE && requestedRange != null &&
					!unknownTranscodedLength && !unboundedLiveStream && range.getEnd() < totalsize - 1;
				boolean singleByteFileRange = requestedRange != null &&
					!unboundedLiveStream &&
					totalsize > 0 &&
					totalsize != StoreResource.TRANS_SIZE &&
					range.getStart().equals(range.getEnd()) &&
					!item.isTranscoded() &&
					!item.isResume();
				boolean ignoreTranscodeByteRangeRequests = renderer.ignoreTranscodeByteRangeRequests();

				// Ignore ByteRangeRequests while media is transcoded
				if (!ignoreTranscodeByteRangeRequests || totalsize != StoreResource.TRANS_SIZE ||
					(ignoreTranscodeByteRangeRequests && range.getStart() == 0 && totalsize == StoreResource.TRANS_SIZE)) {
					if (item.isTranscoded() && renderer.isTranscodeSeekByTimeExclusive() &&
						((timeseekrange.getStart() != null && timeseekrange.getStart() > 0) ||
							(timeseekrange.getEnd() != null && timeseekrange.getEnd() > 0))) {
						// ensure that we ignore any byte ranges from a renderer
						// that is seek-by-time exclusive
						range.setStart(0L);
						range.setEnd(0L);
						boundedTranscodeRange = false;
						status = HttpServletResponse.SC_OK;
					}
					try {
						boolean headRequest = HEAD.equalsIgnoreCase(req.getMethod());
						IcyMetadataSource icyMetadataSource = null;
						if ("1".equals(req.getHeader("Icy-MetaData")) && item instanceof IcyMetadataSource icySource &&
							icySource.isIcyMetadataEnabled()) {
							if (item.isTranscoded()) {
								LOGGER.debug("Not sending ICY metadata for \"{}\": the stream is transcoded by {}", item.getName(),
									item.getTranscodingSettings());
							} else {
								icyMetadataSource = icySource;
							}
						}
						if (icyMetadataSource != null) {
							// Renderer asked for SHOUTcast/Icecast in-band
							// metadata: advertise the
							// interval and interleave the metadata blocks into
							// the stream.
							int metaInt = icyMetadataSource.getIcyMetaInt();
							resp.setHeader("icy-metaint", Integer.toString(metaInt));
							inputStream = headRequest ? InputStream.nullInputStream() : icyMetadataSource.getIcyInputStream(metaInt);
						} else {
							// Preserve an explicit one-byte range, including 0-0, when opening a file.
							Range streamRange = singleByteFileRange ? range :
								Range.create(range.getStart(), range.getEnd(), timeseekrange.getStart(), timeseekrange.getEnd());
							inputStream = getMediaInputStream(item, streamRange, headRequest);
						}
					} catch (IOException ie) {
						LOGGER.error("Cannot open the source of \"{}\": {}", item.getDisplayName(), ie.getMessage());
						LOGGER.trace("", ie);
						respondBadGateway(req, resp, "Cannot read the source of \"" + item.getDisplayName() + "\": " + ie.getMessage());
						return;
					}
					if (item.isResume()) {
						// Update range to possibly adjusted resume time
						timeseekrange.setStart(item.getResume().getTimeOffset() / (double) 1000);
					}
				}

				/**
				 * LG TVs send us many "play" requests while browsing
				 * directories, in order for them to show dynamic thumbnails.
				 * That means we can skip certain things like searching for
				 * subtitles and fully played logic.
				 */
				String userAgentString = req.getHeader("User-Agent");
				boolean isVideoThumbnailRequest = renderer.isLG() && userAgentString != null && userAgentString.contains("Lavf/");

				Format format = item.getFormat();
				if (!isVideoThumbnailRequest && format != null && format.isVideo()) {
					MediaType mediaType = item.getMediaInfo() == null ? null : item.getMediaInfo().getMediaType();
					if (mediaType == MediaType.VIDEO) {
						if (item.getMediaInfo() != null && item.getMediaSubtitle() != null && item.getMediaSubtitle().isExternal() &&
							!CONFIGURATION.isDisableSubtitles() &&
							renderer.isExternalSubtitlesFormatSupported(item.getMediaSubtitle(), item)) {
							String subtitleHttpHeader = renderer.getSubtitleHttpHeader();
							if (StringUtils.isNotBlank(subtitleHttpHeader) &&
								(!item.isTranscoded() || renderer.streamSubsForTranscodedVideo())) {
								// Device allows a custom subtitle HTTP header;
								// construct it
								MediaSubtitle sub = item.getMediaSubtitle();
								String subtitleUrl = item.getSubsURL(sub);
								resp.setHeader(subtitleHttpHeader, subtitleUrl);
							} else {
								LOGGER.trace("Did not send subtitle headers because mediaRenderer.getSubtitleHttpHeader() returned {}",
									subtitleHttpHeader == null ? "null" : "\"" + subtitleHttpHeader + "\"");
							}
						} else {
							ArrayList<String> reasons = new ArrayList<>();
							if (item.getMediaInfo() == null) {
								reasons.add("item.getMedia() is null");
							}
							if (CONFIGURATION.isDisableSubtitles()) {
								reasons.add("configuration.isDisabledSubtitles() is true");
							}
							if (item.getMediaSubtitle() == null) {
								reasons.add("item.getMediaSubtitle() is null");
							} else if (!item.getMediaSubtitle().isExternal()) {
								reasons.add("the subtitles are internal/embedded");
							} else if (!renderer.isExternalSubtitlesFormatSupported(item.getMediaSubtitle(), item)) {
								reasons.add("the external subtitles format isn't supported by the renderer");
							}
							LOGGER.trace("Did not send subtitle headers because {}", StringUtil.createReadableCombinedString(reasons));
						}
					}
				}

				String name = item.getDisplayName();
				if (item.isNoName()) {
					name = item.getName() + " " + item.getDisplayName();
				}

				if (inputStream == null) {
					if (!ignoreTranscodeByteRangeRequests) {
						// No inputStream indicates that transcoding / remuxing
						// probably crashed.
						LOGGER.error("There is no inputstream to return for " + name);
						respondBadGateway(req, resp, getStreamFailureReason(item, name));
						return;
					}
				} else {
					if (!isVideoThumbnailRequest && GET.equals(req.getMethod().toUpperCase())) {
						startStopListener = new StartStopListener(req.getRemoteAddr(), item);
					}

					// Try to determine the content type of the file
					String rendererMimeType = item.getMimeType();

					if (rendererMimeType != null && !"".equals(rendererMimeType)) {
						resp.setContentType(rendererMimeType);
					}

					// Response generation:
					// We use -1 for arithmetic convenience but don't send it as
					// a value.
					// If Content-Length < 0 we omit it, for Content-Range we
					// use '*' to signify unspecified.
					boolean chunked = renderer.isChunkedTransfer();

					// Determine the total size. Note: when transcoding the
					// length is
					// not known in advance, so MediaInfo.TRANS_SIZE will be
					// returned instead.
					if (chunked && totalsize == StoreResource.TRANS_SIZE) {
						// In chunked mode we try to avoid arbitrary values.
						totalsize = -1;
					}

					long remaining = totalsize - range.getStart();
					long requested = range.getEnd() - range.getStart();

					if (unknownTranscodedLength || unboundedLiveStream) {
						cLoverride = -1;
					} else if (boundedTranscodeRange || singleByteFileRange) {
						// Bound live transcode probes and single-byte file ranges (StoreItem.wrap requires end > start).
						cLoverride = requested + 1;
						inputStream = new SizeLimitInputStream(inputStream, cLoverride);
						resp.setHeader("Content-Range", "bytes " + range.getStart() + "-" + range.getEnd() + "/" + (boundedTranscodeRange ? "*" : totalsize));
						status = 206;
					} else if (requested != 0) {
						// Determine the range (i.e. smaller of known or requested bytes)
						long bytes = remaining > -1 ? remaining : inputStream.available();

						if (requested > 0 && bytes > requested) {
							bytes = requested + 1;
						}

						// Calculate the corresponding highRange (this is
						// usually redundant).
						range.setEnd(range.getStart() + bytes - (bytes > 0 ? 1 : 0));

						LOGGER.trace((chunked ? "Using chunked response. " : "") + "Sending " + bytes + " bytes.");

						resp.setHeader("Content-Range", "bytes " + range.getStart() + "-" + (range.getEnd() > -1 ? range.getEnd() : "*") +
							"/" + (totalsize > -1 ? totalsize : "*"));

						// Content-Length refers to the current chunk size here,
						// though in chunked
						// mode if the request is open-ended and totalsize is
						// unknown we omit it.
						if (chunked && requested < 0 && totalsize < 0) {
							cLoverride = -1;
						} else {
							cLoverride = bytes;
						}
					} else {
						// Content-Length refers to the total remaining size of
						// the stream here.
						cLoverride = remaining;
					}

					// Calculate the corresponding highRange (this is usually
					// redundant).
					range.setEnd(range.getStart() + cLoverride - (cLoverride > 0 ? 1 : 0));

					if (contentFeatures != null) {
						resp.setHeader("ContentFeatures.DLNA.ORG", DlnaHelper.getDlnaContentFeatures(item, renderer));
					}

					if (samsungMediaInfo != null && item.getMediaInfo() != null && item.getMediaInfo().getDurationInSeconds() > 0) {
						resp.setHeader("MediaInfo.sec", "SEC_Duration=" + (long) (item.getMediaInfo().getDurationInSeconds() * 1000));
					}

					if (unboundedLiveStream || unknownTranscodedLength) {
						resp.setHeader("Accept-Ranges", "none");
					} else if (!item.isTranscoded() || renderer.isTranscodeSeekByByte()) {
						resp.setHeader("Accept-Ranges", "bytes");
					}
					if (unboundedLiveStream) {
						// Endless stream with no Content-Length/chunked: signal
						// read-until-close so the
						// renderer keeps one connection open instead of
						// stopping after a buffer's worth.
						resp.setHeader("Connection", "close");
					} else if (GET.equals(req.getMethod().toUpperCase())) {
						resp.setHeader("Connection", "keep-alive");
					}
				}
			}

			if (timeseekrange.isStartOffsetAvailable() && item.getMediaInfo() != null) {
				// Add timeseek information headers.
				String timeseekValue = StringUtil.formatDLNADuration(timeseekrange.getStartOrZero());
				String timetotalValue = item.getMediaInfo().getDurationString();
				String timeEndValue = timeseekrange.isEndLimitAvailable() ? StringUtil.formatDLNADuration(timeseekrange.getEnd()) :
					timetotalValue;
				resp.setHeader("TimeSeekRange.dlna.org", "npt=" + timeseekValue + "-" + timeEndValue + "/" + timetotalValue);
				resp.setHeader("X-Seek-Range", "npt=" + timeseekValue + "-" + timeEndValue + "/" + timetotalValue);
			}

			sendResponse(req, resp, renderer, status, inputStream, cLoverride, (range.getStart() != MediaInfo.ENDFILE_POS),
				startStopListener);
		} else {
			respondBadRequest(req, resp);
		}
	}

	private static String getStreamFailureReason(StoreItem item, String name) {
		String upstreamError = item instanceof WebStream webStream ? webStream.getLastStreamError() : null;
		if (upstreamError != null) {
			return "Cannot read the source of \"" + name + "\": " + upstreamError;
		}
		return "No source stream for \"" + name + "\"";
	}

	private static void sendDirectYouTubeResponse(HttpServletRequest req, HttpServletResponse resp, Renderer renderer,
		StoreItem item) throws IOException {
		if (req.getHeader("timeseekrange.dlna.org") != null) {
			resp.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
			return;
		}
		boolean head = HEAD.equalsIgnoreCase(req.getMethod());
		String range = req.getHeader("Range");
		if (range != null && !YOUTUBE_BYTE_RANGE.matcher(range).matches()) {
			range = null;
		}
		HttpResponse<InputStream> upstream;
		try {
			upstream = YoutubeParser.openDirectVideo(item.getSystemName(), head, range);
		} catch (IOException e) {
			LOGGER.warn("Cannot play YouTube video \"{}\": {}", item.getName(), e.getMessage());
			respondBadGateway(req, resp, "YouTube did not provide a playable MP4 stream");
			return;
		}
		InputStream input = upstream.body();
		int status = upstream.statusCode();
		String contentRange = upstream.headers().firstValue("Content-Range").orElse("");
		boolean handedOff = false;
		try {
			if (status == HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE) {
				if (contentRange.matches("bytes \\*/[0-9]+")) {
					resp.setHeader("Content-Range", contentRange);
				}
				resp.sendError(status);
				return;
			}
			long length = upstream.headers().firstValueAsLong("Content-Length").orElse(-1);
			if (length == 0 || length < -1 || length >= StoreResource.TRANS_SIZE) {
				respondBadGateway(req, resp, "YouTube returned an invalid content length");
				return;
			}
			if (status == HttpServletResponse.SC_PARTIAL_CONTENT) {
				long rangeLength = directYouTubeRangeLength(contentRange);
				if (range == null || rangeLength <= 0 || (length != -1 && length != rangeLength)) {
					respondBadGateway(req, resp, "YouTube returned an invalid byte range");
					return;
				}
				length = rangeLength;
				resp.setHeader("Content-Range", contentRange);
			}
			resp.setContentType(HTTPResource.MP4_TYPEMIME);
			if (status == HttpServletResponse.SC_PARTIAL_CONTENT ||
				"bytes".equalsIgnoreCase(upstream.headers().firstValue("Accept-Ranges").orElse(""))) {
				resp.setHeader("Accept-Ranges", "bytes");
			}
			sendResponse(req, resp, renderer, status, input, length, !head,
				head ? null : new StartStopListener(req.getRemoteAddr(), item));
			handedOff = true;
		} catch (NumberFormatException e) {
			respondBadGateway(req, resp, "YouTube returned an invalid content length");
		} finally {
			if (!handedOff) {
				input.close();
			}
		}
	}

	static long directYouTubeRangeLength(String contentRange) {
		Matcher matcher = YOUTUBE_CONTENT_RANGE.matcher(contentRange);
		if (!matcher.matches()) {
			return -1;
		}
		try {
			long first = Long.parseLong(matcher.group(1));
			long last = Long.parseLong(matcher.group(2));
			long total = Long.parseLong(matcher.group(3));
			return last >= first && last < total && total < StoreResource.TRANS_SIZE ? last - first + 1 : -1;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/**
	 * A HEAD request only needs the headers, so it gets an empty stream instead
	 * of opening the item's, which would start the encoder for a transcode.
	 */
	static InputStream getMediaInputStream(StoreItem item, Range range, boolean headRequest) throws IOException {
		if (headRequest) {
			return InputStream.nullInputStream();
		}
		return item.getInputStream(range);
	}

	private static ByteRange getRange(String rangeStr, long streamLength) {
		ByteRange requestedRange = getRequestedRange(rangeStr, streamLength);
		return requestedRange == null ? new ByteRange(0L, 0L) : requestedRange;
	}

	private static ByteRange getRequestedRange(String rangeStr, long streamLength) {
		List<ByteRange> ranges = parseRanges(rangeStr, streamLength);
		if (ranges.isEmpty()) {
			return null;
		}
		ByteRange range = ranges.get(0);
		if (streamLength == StoreResource.TRANS_SIZE && range.getStart() == 0 && range.getEnd() == streamLength - 1) {
			// The whole transcode was requested. Its last byte is unknown until FFmpeg finishes.
			// Use the normal full response so the sentinel never becomes its advertised length.
			return null;
		}
		return range;
	}

	private static List<ByteRange> parseRanges(String rangesStr, long streamLength) {
		List<ByteRange> ranges = new ArrayList<>();
		if (rangesStr == null || StringUtils.isEmpty(rangesStr)) {
			return ranges;
		}
		long streamEnd = streamLength - 1;
		rangesStr = rangesStr.toLowerCase().trim();
		if (!rangesStr.startsWith(HTTP_HEADER_RANGE_PREFIX)) {
			LOGGER.warn("Range '{}' does not start with '{}'", rangesStr, HTTP_HEADER_RANGE_PREFIX);
			return ranges;
		}
		for (String rangeStr : rangesStr.split(",")) {
			try {
				rangeStr = rangeStr.trim();
				if (rangeStr.startsWith(HTTP_HEADER_RANGE_PREFIX)) {
					rangeStr = rangeStr.substring(HTTP_HEADER_RANGE_PREFIX.length());
				}
				long start = -1;
				long end = -1;
				int dash = rangeStr.indexOf('-');
				if (dash < 0 || rangeStr.indexOf("-", dash + 1) >= 0) {
					LOGGER.warn("Range header '{}' is not well formed on '{}'", rangesStr, rangeStr);
					break;
				}
				if (dash > 0) {
					start = Long.parseLong(rangeStr.substring(0, dash).trim());
				}
				if (dash < (rangeStr.length() - 1)) {
					end = Long.parseLong(rangeStr.substring(dash + 1).trim());
				}
				if (start == -1) {
					if (end == 0) {
						continue;
					}
					if (end == -1) {
						LOGGER.warn("Range header '{}' is not well formed on '{}'", rangesStr, rangeStr);
						break;
					}

					start = Math.max(0, streamEnd - end + 1);
					end = streamEnd;
				} else {
					if (start > streamEnd) {
						continue;
					}
					if (end == -1 || end > streamEnd) {
						end = streamEnd;
					}
				}
				if (end < start) {
					LOGGER.warn("Range header '{}' is not well formed on '{}'", rangesStr, rangeStr);
					break;
				}
				ranges.add(new ByteRange(start, end));
			} catch (NumberFormatException x) {
				LOGGER.warn("Range header '{}' is not well formed on '{}'", rangesStr, rangeStr);
			}
		}
		return ranges;
	}

	private static TimeRange getTimeSeekRange(String timeSeekRangeStr) {
		TimeRange timeSeekRange = new TimeRange();
		if (timeSeekRangeStr != null && timeSeekRangeStr.startsWith("npt=")) {
			String[] params = timeSeekRangeStr.substring(4).split("[-/]");
			if (params.length > 1 && params[1].length() != 0) {
				timeSeekRange.setEnd(StringUtil.convertStringToTime(params[1]));
			}
			if (params.length > 0 && params[0].length() != 0) {
				timeSeekRange.setStart(StringUtil.convertStringToTime(params[0]));
			}
		}
		return timeSeekRange;
	}

	private static void sendThumbnailResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer,
		StoreResource resource, String filename) throws IOException {
		// Request to retrieve a thumbnail
		boolean genericThumbnail = !CONFIGURATION.isShowCodeThumbs() && !resource.isCodeValid(resource);
		String thumbnailETag = genericThumbnail ? MediaStoreIds.getObjectUpdateIdAsString(resource.getLongId()) :
			resource.getThumbnailETag();
		if (thumbnailETag != null) {
			resp.setHeader("ETag", thumbnailETag);
			if (thumbnailETag.equals(req.getHeader("If-None-Match"))) {
				respondNotModified(req, resp);
				return;
			}
		}

		InputStream inputStream = null;

		if (req.getHeader("transfermode.dlna.org") != null) {
			resp.setHeader("TransferMode.DLNA.ORG", req.getHeader("transfermode.dlna.org"));
		}
		String contentFeatures = req.getHeader("getcontentfeatures.dlna.org");

		// This is a request for a thumbnail file.
		DLNAImageProfile imageProfile = ImagesUtil.parseImageRequest(filename, DLNAImageProfile.JPEG_TN);
		resp.setContentType(imageProfile.getMimeType().toString());
		resp.setHeader("Accept-Ranges", "bytes");
		if (isHttp10(req)) {
			resp.setHeader("Expires", getFutureDate() + " GMT");
		} else {
			// We have ETag support
			resp.setHeader("Cache-Control", "no-cache");
		}

		DLNAThumbnailInputStream thumbInputStream;
		if (genericThumbnail) {
			thumbInputStream = resource.getGenericThumbnailInputStream(null);
		} else {
			resource.checkThumbnail();
			thumbInputStream = resource.fetchThumbnailInputStream();
		}

		BufferedImageFilterChain filterChain = null;
		if (renderer.isThumbnails() && resource.isFullyPlayedMark()) {
			filterChain = new BufferedImageFilterChain(FullyPlayed.getOverlayFilter());
		}
		filterChain = resource.addFlagFilters(filterChain);

		if (thumbInputStream != null) {
			inputStream = ThumbnailStore.getTranscodedThumbnailInputStream(thumbInputStream, imageProfile, renderer.isThumbnailPadding(),
				filterChain);
		}
		if (contentFeatures != null) {
			resp.setHeader("ContentFeatures.DLNA.ORG", DlnaHelper.getDlnaImageContentFeatures(resource, imageProfile, true));
		}
		int status = 200;
		if (inputStream != null) {
			ByteRange range = getRange(req.getHeader("Range"), inputStream.available());
			if (range.getStart() > 0 || range.getEnd() > 0) {
				if (range.getStart() > 0) {
					inputStream.skip(range.getStart());
				}
				inputStream = StoreItem.wrap(inputStream, range.getEnd(), range.getStart());
				status = 206;
			}
		}
		sendResponse(req, resp, renderer, status, inputStream);
	}

	private static void sendSubtitlesResponse(HttpServletRequest req, HttpServletResponse resp, final Renderer renderer,
		StoreResource resource) throws IOException {
		// Request to retrieve a subtitles
		TimeRange timeseekrange = getTimeSeekRange(req.getHeader("timeseekrange.dlna.org"));
		int status = 200;
		InputStream inputStream = null;

		if (req.getHeader("transfermode.dlna.org") != null) {
			resp.setHeader("TransferMode.DLNA.ORG", req.getHeader("transfermode.dlna.org"));
		}

		// Only valid if resource is item
		if (resource instanceof StoreItem item && item.isCodeValid(item) && item.getMediaInfo() != null) {
			// This is a request for a subtitles file
			resp.setContentType("text/plain");
			String updateId = MediaStoreIds.getObjectUpdateIdAsString(resource.getLongId());
			String etag = req.getHeader("If-None-Match");
			if (etag != null && etag.equals(updateId)) {
				respondNotModified(req, resp);
				return;
			}
			if (updateId != null) {
				resp.setHeader("etag", updateId);
			}
			if (isHttp10(req)) {
				resp.setHeader("Expires", getFutureDate() + " GMT");
			} else {
				resp.setHeader("Cache-Control", "no-cache");
			}
			MediaSubtitle sub = item.getMediaSubtitle();
			if (sub != null) {
				// XXX external file is null if the first subtitle track is
				// embedded
				if (sub.isExternal()) {
					if (sub.getExternalFile() == null) {
						LOGGER.error("External subtitles file \"{}\" is unavailable", sub.getName());
					} else {
						try {
							if (sub.getType() == SubtitleType.SUBRIP && renderer.isRemoveTagsFromSRTsubs()) {
								// Remove tags from .srt subtitles if the
								// renderer doesn't support them
								inputStream = SubtitleUtils.removeSubRipTags(sub.getExternalFile());
							} else {
								inputStream = new FileInputStream(sub.getExternalFile());
							}
							LOGGER.trace("Loading external subtitles file: {}", sub.getName());
							ByteRange range = getRange(req.getHeader("Range"), inputStream.available());
							if (range.getStart() != 0 || range.getEnd() != 0) {
								status = 206;
							}
						} catch (IOException ioe) {
							LOGGER.debug("Couldn't load external subtitles file: {}\nCause: {}", sub.getName(), ioe.getMessage());
							LOGGER.trace("", ioe);
						}
					}
				} else {
					LOGGER.trace("Not sending subtitles because they are embedded: {}", sub);
				}
			} else {
				LOGGER.trace("Not sending external subtitles because dlna.getMediaSubtitle() returned null");
			}
			if (timeseekrange.isStartOffsetAvailable()) {
				// Add timeseek information headers.
				String timeseekValue = StringUtil.formatDLNADuration(timeseekrange.getStartOrZero());
				String timetotalValue = item.getMediaInfo().getDurationString();
				String timeEndValue = timeseekrange.isEndLimitAvailable() ? StringUtil.formatDLNADuration(timeseekrange.getEnd()) :
					timetotalValue;
				resp.setHeader("TimeSeekRange.dlna.org", "npt=" + timeseekValue + "-" + timeEndValue + "/" + timetotalValue);
				resp.setHeader("X-Seek-Range", "npt=" + timeseekValue + "-" + timeEndValue + "/" + timetotalValue);
			}
			sendResponse(req, resp, renderer, status, inputStream);
		} else {
			respondBadRequest(req, resp);
		}
	}

	/**
	 * Returns a date somewhere in the far future.
	 *
	 * @return The {@link String} containing the date
	 */
	private static String getFutureDate() {
		SDF.setTimeZone(TimeZone.getTimeZone("GMT"));
		return SDF.format(new Date(10000000000L + System.currentTimeMillis()));
	}

	/**
	 * Builds the renderer name for logging purposes only.
	 */
	private static String getRendererNameForLogging(HttpServletRequest req, Renderer renderer) {
		String rendererName;
		if (renderer != null) {
			if (StringUtils.isNotBlank(renderer.getRendererName())) {
				if (StringUtils.isBlank(renderer.getConfName()) || renderer.getRendererName().equals(renderer.getConfName())) {
					rendererName = renderer.getRendererName();
				} else {
					rendererName = renderer.getRendererName() + " [" + renderer.getConfName() + "]";
				}
			} else if (StringUtils.isNotBlank(renderer.getConfName())) {
				rendererName = renderer.getConfName();
			} else {
				rendererName = "Unnamed";
			}
		} else {
			rendererName = "Unknown";
		}
		if (req != null) {
			rendererName += " (" + req.getRemoteAddr() + ":" + req.getRemotePort() + ")";
		}
		return rendererName;
	}

}
