package net.pms.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.pms.encoders.EngineFactory;
import net.pms.encoders.YoutubeDl;
import net.pms.external.JavaHttpClient;
import net.pms.io.SimpleProcessWrapper;
import net.pms.media.MediaInfo;
import net.pms.store.ThumbnailSource;
import net.pms.store.ThumbnailStore;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YoutubeParser {

	private static final HttpClient MEDIA_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final Logger LOGGER = LoggerFactory.getLogger(YoutubeParser.class.getName());
	private static final Cache<String, VideoSource> DIRECT_SOURCES = CacheBuilder.newBuilder().maximumSize(128)
		.expireAfterWrite(Duration.ofMinutes(5)).build();
	private static final Cache<String, List<VideoSource>> HLS_SOURCES = CacheBuilder.newBuilder().maximumSize(128)
		.expireAfterWrite(Duration.ofMinutes(5)).build();
	private static final String DIRECT_FORMAT = "b[ext=mp4][vcodec^=avc1][acodec^=mp4a][protocol=https]";
	private static final String TRANSCODE_FORMAT = "bv[height<=1080][protocol=https]+ba[protocol=https]/b[protocol=https]";
	private static final List<String> MEDIA_HEADERS = List.of("User-Agent", "Accept", "Accept-Language", "Referer", "Origin");
	private static final Duration MAX_AVAILABILITY_WAIT = Duration.ofSeconds(15);

	public record VideoSource(URI uri, Map<String, String> headers) {
	}

	public YoutubeParser() {
	}

	public static void parseUrl(MediaInfo mediaInfo, String url) {
		JsonNode youTubeMetadata = getYouTubeMetadata(url);
		if (youTubeMetadata != null) {
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("YouTube metadata found for URL: {} \n{}", url, youTubeMetadata.toPrettyString());
			}
			parseFormats(youTubeMetadata, mediaInfo, url);
		} else {
			LOGGER.trace("No YouTube metadata found for URL: {}", url);
			return;
		}
	}

	private static void parseFormats(JsonNode root, MediaInfo mediaInfo, String url) {
		JsonNode formatsNode = root.path("streamingData").path("adaptiveFormats");

		if (formatsNode.isArray()) {
			for (JsonNode format : formatsNode) {
				String mimeType = format.path("mimeType").asText();
				int bitrate = format.path("bitrate").asInt();
				double duration = format.path("approxDurationMs").asLong() / 1000.0; // convert ms to seconds
				long contentLength = format.path("contentLength").asLong();
				mediaInfo.setBitRate(bitrate);
				mediaInfo.setMimeType(mimeType);
				mediaInfo.setDuration(duration);
				mediaInfo.setSize(contentLength);
				// TODO: Don't know which exact format to parse. We take the first one, but youtube offers many different formats ...
				break;
			}
		}

		JsonNode videoNode = root.path("videoDetails");
		String title = videoNode.path("title").asText();
		mediaInfo.setTitle(title);

		int lastwidth = 0;
		String bestThumbUrl = null;
		JsonNode thumb = videoNode.path("thumbnail").path("thumbnails");
		for (JsonNode thumbnail : thumb) {
			int width = thumbnail.path("width").asInt();
			if (width > lastwidth) {
				lastwidth = width;
				bestThumbUrl = thumbnail.path("url").asText();
			}
			if (width >= 600) {
				break;
			}
		}
		if (StringUtils.isNotBlank(bestThumbUrl)) {
			ThumbnailStore.enqueueThumbnailUpdate(bestThumbUrl, url, ThumbnailSource.WEBSTREAM);
		}
	}

	/**
	 * Opens a muxed MP4 and reuses the same source for subsequent byte ranges.
	 */
	public static HttpResponse<InputStream> openDirectVideo(String page, boolean head, String range) throws IOException {
		VideoSource cached = DIRECT_SOURCES.getIfPresent(page);
		if (cached != null) {
			try {
				return openMp4(cached, head, range);
			} catch (IOException e) {
				if (Thread.currentThread().isInterrupted()) {
					throw e;
				}
				DIRECT_SOURCES.asMap().remove(page, cached);
				LOGGER.debug("Cached YouTube stream failed: {}", e.getMessage());
			}
		}

		URI uri = findDirectVideoUrl(getYouTubeMetadata(page));
		if (uri != null) {
			VideoSource source = new VideoSource(uri, Map.of("User-Agent", JavaHttpClient.BROWSER_USER_AGENT));
			try {
				return openAndCacheMp4(page, source, head, range);
			} catch (IOException e) {
				if (Thread.currentThread().isInterrupted()) {
					throw e;
				}
				LOGGER.debug("YouTube page stream failed: {}", e.getMessage());
			}
		}
		// The HTML can omit progressive formats or contain URLs that require a JavaScript challenge.
		var engine = EngineFactory.getEngine(YoutubeDl.ID, false, true);
		if (engine == null) {
			throw new IOException("YouTube did not provide a playable MP4 and yt-dlp is unavailable");
		}
		VideoSource source = resolveSources(engine.getExecutable(), page, DIRECT_FORMAT).getFirst();
		return openAndCacheMp4(page, source, head, range);
	}

	private static HttpResponse<InputStream> openAndCacheMp4(String page, VideoSource source, boolean head, String range)
		throws IOException {
		HttpResponse<InputStream> response = openMp4(source, head, range);
		DIRECT_SOURCES.put(page, source);
		return response;
	}

	private static HttpResponse<InputStream> openMp4(VideoSource source, boolean head, String range) throws IOException {
		HttpRequest.Builder request = HttpRequest.newBuilder(source.uri()).timeout(Duration.ofSeconds(15)).method(head ? "HEAD" : "GET",
			HttpRequest.BodyPublishers.noBody());
		source.headers().forEach(request::header);
		if (range != null) {
			request.header("Range", range);
		}
		try {
			HttpResponse<InputStream> response = MEDIA_CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
			int status = response.statusCode();
			String mime = response.headers().firstValue("Content-Type").orElse("");
			if (isDirectVideoResponse(status, mime, range != null)) {
				return response;
			}
			response.body().close();
			throw new IOException("YouTube did not return MP4 media (HTTP " + status + ")");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("YouTube media request was interrupted", e);
		}
	}

	public static List<VideoSource> resolveTranscodeSources(String executable, String page) throws IOException {
		return resolveSources(executable, page, TRANSCODE_FORMAT);
	}

	public static List<VideoSource> resolveHlsSources(String executable, String page) throws IOException {
		try {
			// Consecutive segments can use the same video and audio URLs after the availability wait.
			return HLS_SOURCES.get(page, () -> List.copyOf(resolveTranscodeSources(executable, page)));
		} catch (ExecutionException e) {
			if (e.getCause() instanceof IOException ioException) {
				throw ioException;
			}
			throw new IOException("Could not resolve YouTube HLS sources", e.getCause());
		}
	}

	private static List<VideoSource> resolveSources(String executable, String page, String format) throws IOException {
		if (executable == null) {
			throw new IOException("yt-dlp is unavailable");
		}
		try {
			var result = SimpleProcessWrapper.runProcessListOutput(20000, 1000, executable, "--ignore-config", "--no-playlist",
				"--socket-timeout", "6", "--retries", "0", "--extractor-retries", "0", "--js-runtimes", "node", "--format", format,
				"--dump-single-json", "--", page);
			if (result.getError() != null || result.getExitCode() != 0 || result.getOutput() == null) {
				if (LOGGER.isDebugEnabled() && result.getOutput() != null) {
					for (String line : result.getOutput()) {
						if (line.startsWith("WARNING:") || line.startsWith("ERROR:")) {
							LOGGER.debug("yt-dlp: {}", line);
						}
					}
				}
				throw new IOException("yt-dlp could not resolve the YouTube stream (exit code " + result.getExitCode() + ")",
					result.getError());
			}
			for (String line : result.getOutput()) {
				if (line.startsWith("{")) {
					JsonNode metadata = MAPPER.readTree(line);
					List<VideoSource> sources = parseResolvedSources(metadata);
					// yt-dlp honors available_at when downloading, but dumping JSON returns before then.
					Duration delay = getAvailabilityDelay(metadata, Instant.now());
					if (!delay.isZero()) {
						LOGGER.debug("Waiting {} ms for YouTube media availability", delay.toMillis());
						Thread.sleep(delay);
					}
					return sources;
				}
			}
			throw new IOException("yt-dlp did not return YouTube stream metadata");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("YouTube stream resolution was interrupted", e);
		}
	}

	static Duration getAvailabilityDelay(JsonNode metadata, Instant now) throws IOException {
		JsonNode formats = metadata.path("requested_formats");
		long availableAt = 0;
		if (formats.isArray()) {
			for (JsonNode format : formats) {
				availableAt = Math.max(availableAt, format.path("available_at").asLong());
			}
		} else {
			availableAt = metadata.path("available_at").asLong();
		}
		if (availableAt <= now.getEpochSecond()) {
			return Duration.ZERO;
		}
		if (availableAt > now.plus(MAX_AVAILABILITY_WAIT).getEpochSecond()) {
			throw new IOException("YouTube media is not available within " + MAX_AVAILABILITY_WAIT.toSeconds() + " seconds");
		}
		return Duration.between(now, Instant.ofEpochSecond(availableAt));
	}

	static List<VideoSource> parseResolvedSources(JsonNode metadata) throws IOException {
		JsonNode formats = metadata.path("requested_formats");
		if (!formats.isArray()) {
			return List.of(parseResolvedSource(metadata));
		}
		if (formats.size() != 2) {
			throw new IOException("yt-dlp did not return a video and audio pair");
		}
		List<VideoSource> sources = new ArrayList<>(2);
		for (JsonNode format : formats) {
			sources.add(parseResolvedSource(format));
		}
		return sources;
	}

	private static VideoSource parseResolvedSource(JsonNode format) throws IOException {
		URI uri = parseMediaUrl(format.path("url").asText());
		if (uri == null) {
			throw new IOException("yt-dlp did not return a YouTube media URL");
		}
		Map<String, String> headers = new LinkedHashMap<>();
		for (String name : MEDIA_HEADERS) {
			String value = format.path("http_headers").path(name).asText();
			if (!value.isBlank() && value.chars().allMatch(c -> c == '\t' || c >= 32 && c <= 126)) {
				headers.put(name, value);
			}
		}
		return new VideoSource(uri, Map.copyOf(headers));
	}

	static boolean isDirectVideoResponse(int status, String mime, boolean rangeRequested) {
		return (status == 200 || status == 206 && rangeRequested) && isMp4(mime) || status == 416 && rangeRequested;
	}

	static URI findDirectVideoUrl(JsonNode metadata) {
		if (metadata == null) {
			return null;
		}
		for (JsonNode format : metadata.path("streamingData").path("formats")) {
			String url = format.path("url").asText("");
			if (url.isEmpty() || !isMp4(format.path("mimeType").asText())) {
				continue;
			}
			URI uri = parseMediaUrl(url);
			if (uri != null) {
				return uri;
			}
		}
		return null;
	}

	private static URI parseMediaUrl(String url) {
		try {
			URI uri = URI.create(url);
			String host = uri.getHost();
			if (host != null && host.toLowerCase(Locale.ROOT).endsWith(".googlevideo.com") && "https".equalsIgnoreCase(uri.getScheme()) &&
				uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443) && "/videoplayback".equals(uri.getPath())) {
				return uri;
			}
		} catch (IllegalArgumentException e) {
			// Invalid media URL.
		}
		return null;
	}

	private static boolean isMp4(String mime) {
		return "video/mp4".equalsIgnoreCase(mime.split(";", 2)[0].trim());
	}

	public static JsonNode getYouTubeMetadata(String videoUrl) {
		try {
			HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL)
				.build();

			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(videoUrl)).timeout(Duration.ofSeconds(15))
				.header("User-Agent", JavaHttpClient.BROWSER_USER_AGENT).header("Accept-Language", "en-US,en;q=0.9").GET().build();

			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				return null;
			}
			String html = response.body();

			Pattern pattern = Pattern.compile("ytInitialPlayerResponse\\s*=\\s*(\\{.+?\\});");
			Matcher matcher = pattern.matcher(html);

			if (matcher.find()) {
				String jsonString = matcher.group(1);
				return MAPPER.readTree(jsonString);
			} else {
				LOGGER.debug("couldn't find 'ytInitialPlayerResponse' inside the YouTube video page HTML for URL: {}", videoUrl);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			LOGGER.debug("Error while fetching YouTube metadata for URL: {}", videoUrl, e);
		}
		return null;
	}
}
