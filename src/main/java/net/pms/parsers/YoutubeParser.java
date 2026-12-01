package net.pms.parsers;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.pms.external.JavaHttpClient;
import net.pms.media.MediaInfo;
import net.pms.store.ThumbnailSource;
import net.pms.store.ThumbnailStore;

public class YoutubeParser {

	private static final HttpClient MEDIA_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final Logger LOGGER = LoggerFactory.getLogger(YoutubeParser.class.getName());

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
				// TODO: Don't know which exact format to parse. We take the first one, but youtube offers so many different formats ...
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
	 * Opens an already muxed MP4. Adaptive or signature-ciphered formats need another playback path.
	 */
	public static HttpResponse<InputStream> openDirectVideo(String page, boolean head, String range) throws IOException {
		URI uri = findDirectVideoUrl(getYouTubeMetadata(page));
		if (uri == null) {
			throw new IOException("YouTube did not provide a direct MP4 stream");
		}
		HttpRequest.Builder request = HttpRequest.newBuilder(uri)
			.timeout(Duration.ofSeconds(15))
			.header("User-Agent", JavaHttpClient.BROWSER_USER_AGENT)
			.method(head ? "HEAD" : "GET", HttpRequest.BodyPublishers.noBody());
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
			try {
				URI candidate = URI.create(url);
				String host = candidate.getHost();
				if (host != null && host.toLowerCase(Locale.ROOT).endsWith(".googlevideo.com") &&
					"https".equalsIgnoreCase(candidate.getScheme()) && candidate.getUserInfo() == null &&
					(candidate.getPort() == -1 || candidate.getPort() == 443) && "/videoplayback".equals(candidate.getPath())) {
					return candidate;
				}
			} catch (IllegalArgumentException e) {
				// An invalid format URL cannot be used for direct playback.
			}
		}
		return null;
	}

	private static boolean isMp4(String mime) {
		return "video/mp4".equalsIgnoreCase(mime.split(";", 2)[0].trim());
	}

	public static JsonNode getYouTubeMetadata(String videoUrl) {
		try {
			HttpClient client = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.followRedirects(HttpClient.Redirect.NORMAL)
				.build();

			HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(videoUrl))
				.timeout(Duration.ofSeconds(15))
				.header("User-Agent", JavaHttpClient.BROWSER_USER_AGENT)
				.header("Accept-Language", "en-US,en;q=0.9")
				.GET()
				.build();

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
