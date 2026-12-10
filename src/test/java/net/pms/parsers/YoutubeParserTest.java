package net.pms.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class YoutubeParserTest {

	private final ObjectMapper mapper = new ObjectMapper();

	@Test
	void choosesOnlyACombinedMp4FromTheVideoCdn() throws Exception {
		var metadata = mapper.readTree("""
			{"streamingData": {
			  "formats": [
			    {"mimeType": "video/mp4", "signatureCipher": "example"},
			    {"mimeType": "video/mp4", "url": "https://googlevideo.com.example/videoplayback"},
			    {"mimeType": "video/mp4", "url": "https://sample.googlevideo.com/videoplayback?example=1"}
			  ],
			  "adaptiveFormats": [{"mimeType": "video/mp4", "url": "https://sample.googlevideo.com/videoplayback?adaptive=1"}]
			}}
			""");
		assertEquals(URI.create("https://sample.googlevideo.com/videoplayback?example=1"), YoutubeParser.findDirectVideoUrl(metadata));
	}

	@Test
	void adaptiveOnlyMetadataDoesNotResolveToAVideo() throws Exception {
		var metadata = mapper.readTree("""
			{"streamingData": {"adaptiveFormats": [
			  {"mimeType": "video/mp4", "url": "https://sample.googlevideo.com/videoplayback"}
			]}}
			""");
		assertNull(YoutubeParser.findDirectVideoUrl(metadata));
	}

	@Test
	void acceptsMediaAndRejectsHtmlEvenForSuccessfulUpstreamResponses() {
		assertTrue(YoutubeParser.isDirectVideoResponse(200, "video/mp4", false));
		assertTrue(YoutubeParser.isDirectVideoResponse(206, "video/mp4; codecs=avc1", true));
		assertFalse(YoutubeParser.isDirectVideoResponse(200, "text/html; charset=UTF-8", false));
		assertFalse(YoutubeParser.isDirectVideoResponse(206, "text/html", true));
		assertFalse(YoutubeParser.isDirectVideoResponse(206, "video/mp4", false));
	}

	@Test
	void readsTheResolvedMp4WithItsRequestHeaders() throws Exception {
		var metadata = mapper.readTree("""
			{"url":"https://sample.googlevideo.com/videoplayback?itag=18",
			 "http_headers":{"User-Agent":"yt-dlp test","Range":"bytes=200-","Accept":"*/*"},
			 "formats":[{"url":"https://sample.googlevideo.com/videoplayback?itag=140"}]}
			""");
		var sources = YoutubeParser.parseResolvedSources(metadata);
		assertEquals(1, sources.size());
		assertEquals("itag=18", sources.getFirst().uri().getQuery());
		assertEquals(Map.of("User-Agent", "yt-dlp test", "Accept", "*/*"), sources.getFirst().headers());
	}

	@Test
	void keepsTheVideoAndAudioInputsInOrderAndRejectsAnInvalidCdnUrl() throws Exception {
		var metadata = mapper.readTree("""
			{"requested_formats":[
			  {"url":"https://video.googlevideo.com/videoplayback"},
			  {"url":"https://audio.googlevideo.com/videoplayback"}
			]}
			""");
		var sources = YoutubeParser.parseResolvedSources(metadata);
		assertEquals("video.googlevideo.com", sources.get(0).uri().getHost());
		assertEquals("audio.googlevideo.com", sources.get(1).uri().getHost());
		var invalid = mapper.readTree("""
			{"url":"https://sample.googlevideo.com.example/videoplayback"}
			""");
		assertThrows(IOException.class, () -> YoutubeParser.parseResolvedSources(invalid));
	}

	@Test
	void waitsForBothSelectedTracks() throws Exception {
		var metadata = mapper.readTree("""
			{"requested_formats":[{"available_at":1004},{"available_at":1007}],
			 "formats":[{"available_at":1100}]}
			""");
		var now = Instant.ofEpochSecond(1002, 500_000_000);
		assertEquals(Duration.ofMillis(4500), YoutubeParser.getAvailabilityDelay(metadata, now));
	}

	@Test
	void waitsOnlyForACombinedStreamWithFutureAvailability() throws Exception {
		var metadata = mapper.readTree("{\"available_at\":1004}");
		assertEquals(Duration.ofSeconds(2), YoutubeParser.getAvailabilityDelay(metadata, Instant.ofEpochSecond(1002)));
		assertEquals(Duration.ZERO, YoutubeParser.getAvailabilityDelay(metadata, Instant.ofEpochSecond(1004)));
		assertEquals(Duration.ZERO, YoutubeParser.getAvailabilityDelay(mapper.createObjectNode(), Instant.ofEpochSecond(1002)));
	}

	@Test
	void rejectsAvailabilityTooFarInTheFuture() throws Exception {
		var metadata = mapper.readTree("{\"available_at\":1100}");
		assertThrows(IOException.class, () -> YoutubeParser.getAvailabilityDelay(metadata, Instant.ofEpochSecond(1002)));
	}
}
