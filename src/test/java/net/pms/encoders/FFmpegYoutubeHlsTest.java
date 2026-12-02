package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.formats.Format;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.parsers.YoutubeParser.VideoSource;
import net.pms.renderers.Renderer;
import net.pms.store.item.FeedItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FFmpegYoutubeHlsTest {

	private final VideoSource video = new VideoSource(URI.create("https://video.example/video"), Map.of("User-Agent", "video-agent"));
	private final VideoSource audio = new VideoSource(URI.create("https://audio.example/audio"), Map.of("User-Agent", "audio-agent"));
	private FFmpegHlsVideo engine;
	private FeedItem item;
	private Renderer renderer;
	private OutputParams params;

	@BeforeEach
	void setup() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		var config = new UmsConfiguration(false);
		PMS.setConfiguration(config);
		engine = new FFmpegHlsVideo() {
			@Override
			public String getExecutable() {
				return "ffmpeg";
			}
		};
		renderer = new Renderer((String) null) {
			@Override
			public UmsConfiguration getUmsConfiguration() {
				return config;
			}
		};
		var media = new MediaInfo();
		media.setDuration(14.0);
		item = new FeedItem(renderer, "Example", "https://www.youtube.com/watch?v=PXbVn-f_wuM", null, media, Format.VIDEO);
		assertTrue(item.isValid());
		params = new OutputParams(config);
		params.setMediaRenderer(renderer);
		params.setHlsConfiguration(HlsHelper.getByKey("FHD_AAC-LC_0"));
	}

	@Test
	void youtubeMasterPlaylistDescribesAMuxedRenditionEvenWithoutSourceDimensions() {
		String playlist = HlsHelper.getHLSm3u8(item, renderer, "/");
		assertTrue(playlist.contains("RESOLUTION=1920x1080,CODECS=\"avc1.64002A,mp4a.40.2\""), playlist);
		assertFalse(playlist.contains("AUDIO="), playlist);
		assertTrue(playlist.endsWith("/hls/FHD_AAC-LC_0.m3u8\n"), playlist);
	}

	@Test
	void limitsBothResolvedInputsToTheRequestedSegmentAndMuxesThemAsTransportStream() throws Exception {
		params.setTimeSeek(6);
		params.setTimeEnd(12);

		List<String> command = engine.buildCommand(item, item.getMediaInfo(), params, List.of(video, audio));
		for (VideoSource source : List.of(video, audio)) {
			int input = command.indexOf(source.uri().toString());
			assertEquals(List.of("-headers", "User-Agent: " + source.headers().get("User-Agent") + "\r\n",
				"-ss", "6.0", "-t", "6.0", "-i"), command.subList(input - 7, input));
		}
		assertTrue(Collections.indexOfSubList(command, List.of("-map", "0:v:0", "-map", "1:a:0")) >= 0);
		assertEquals("mpegts", command.get(command.indexOf("-f") + 1));
	}

	@Test
	void mapsBothTracksFromOneInputForTheProgressiveSourceFallback() throws Exception {
		params.setTimeEnd(6);

		List<String> command = engine.buildCommand(item, item.getMediaInfo(), params, List.of(video));
		assertTrue(Collections.indexOfSubList(command, List.of("-map", "0:v:0", "-map", "0:a:0")) >= 0);
		assertEquals("mpegts", command.get(command.indexOf("-f") + 1));
	}
}
