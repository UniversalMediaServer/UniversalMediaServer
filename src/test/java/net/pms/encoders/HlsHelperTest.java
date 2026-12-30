package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.video.MediaVideo;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HlsHelperTest {
	private UmsConfiguration config;
	private Renderer renderer;
	private RealFile item;
	private final FFmpegHlsVideo engine = new FFmpegHlsVideo() {
		@Override
		public String getExecutable() {
			return "ffmpeg";
		}
	};

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@BeforeEach
	void setup() throws Exception {
		config = new UmsConfiguration(false);
		renderer =
				new Renderer((String) null) {
					@Override
					public UmsConfiguration getUmsConfiguration() {
						return config;
					}
				};
		item = new RealFile(renderer, new File("sample.mkv"));
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1280);
		video.setHeight(720);
		media.addVideoTrack(video);
		item.setMediaInfo(media);
		item.setTranscodingSettings(
				new TranscodingSettings(engine, EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")));
	}

	private void addAudio(int id, String language, boolean defaultTrack) {
		var audio = new MediaAudio();
		audio.setId(id);
		audio.setLang(language);
		audio.setCodec(FormatConfiguration.AAC_LC);
		audio.setDefault(defaultTrack);
		item.getMediaInfo().addAudioTrack(audio);
	}

	private String playlist() {
		return HlsHelper.getHLSm3u8(item, renderer, "/");
	}

	@Test
	void audioRenditionChannelsAttributeIsQuoted() {
		addAudio(0, "eng", false);

		String playlist = playlist();
		assertTrue(playlist.contains("#EXT-X-MEDIA:TYPE=AUDIO"), playlist);
		assertTrue(playlist.contains(",CHANNELS=\"2\","), playlist);
	}

	@Test
	void singlePreferredAudioTrackIsMuxedWithoutSeparatePlaylist() throws Exception {
		assertSingleAudioTrackIsMuxed("eng");
	}

	@Test
	void singleNonPreferredAudioTrackIsMuxedWithoutSeparatePlaylist() throws Exception {
		assertSingleAudioTrackIsMuxed("cze");
	}

	@Test
	void singleAudioTrackIsMuxedWhenNoLanguagePreferenceIsSet() throws Exception {
		assertSingleAudioTrackIsMuxed("");
	}

	private void assertSingleAudioTrackIsMuxed(String preferredLanguage) throws Exception {
		config.setAudioLanguages(preferredLanguage);
		addAudio(0, "eng", false);

		String playlist = playlist();
		var audio = playlist.lines().filter(line -> line.startsWith("#EXT-X-MEDIA:TYPE=AUDIO")).toList();
		assertEquals(1, audio.size(), playlist);
		assertTrue(audio.getFirst().contains("DEFAULT=YES"), playlist);
		assertFalse(audio.getFirst().contains("URI="), playlist);
		assertFalse(playlist.contains("/hls/NONE_"), playlist);
		assertTrue(playlist.contains("/hls/COPY_AAC-LC_0.m3u8"), playlist);

		var params = new OutputParams(config);
		params.setMediaRenderer(renderer);
		params.setHlsConfiguration(HlsHelper.getByKey("COPY_AAC-LC_0"));
		var command = engine.buildCommand(item, item.getMediaInfo(), params);
		assertTrue(command.contains("-c:v"), command.toString());
		assertTrue(command.contains("-c:a"), command.toString());
		assertFalse(command.contains("-vn"), command.toString());
		assertFalse(command.contains("-an"), command.toString());
	}

	@Test
	void preferredAudioIsMuxedAndOnlyAlternativesHaveSeparatePlaylists() {
		config.setAudioLanguages("cze");
		addAudio(0, "eng", true);
		addAudio(1, "cze", false);
		addAudio(2, "ger", false);

		String playlist = playlist();
		assertMuxedDefaultWithAlternatives(playlist, 1, 0, 2);
	}

	@Test
	void fallsBackToContainerDefaultWhenPreferredLanguageIsAbsent() {
		config.setAudioLanguages("jpn");
		addAudio(0, "eng", false);
		addAudio(1, "cze", true);
		addAudio(2, "ger", false);

		String playlist = playlist();
		assertMuxedDefaultWithAlternatives(playlist, 1, 0, 2);
	}

	private static void assertMuxedDefaultWithAlternatives(String playlist, int defaultTrack, int firstAlternative, int secondAlternative) {
		var audio = playlist.lines().filter(line -> line.startsWith("#EXT-X-MEDIA:TYPE=AUDIO")).toList();
		assertEquals(3, audio.size(), playlist);
		var defaults = audio.stream().filter(line -> line.contains("DEFAULT=YES")).toList();
		assertEquals(1, defaults.size(), playlist);
		assertFalse(defaults.getFirst().contains("URI="), playlist);
		assertEquals(2, audio.stream().filter(line -> line.contains("URI=")).count(), playlist);
		assertTrue(playlist.contains("/hls/COPY_AAC-LC_" + defaultTrack + ".m3u8"), playlist);
		assertFalse(playlist.contains("/hls/NONE_AAC-LC_" + defaultTrack + ".m3u8"), playlist);
		assertTrue(playlist.contains("/hls/NONE_AAC-LC_" + firstAlternative + ".m3u8"), playlist);
		assertTrue(playlist.contains("/hls/NONE_AAC-LC_" + secondAlternative + ".m3u8"), playlist);
	}
}
