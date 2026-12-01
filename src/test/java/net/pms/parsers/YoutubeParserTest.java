package net.pms.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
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
}
