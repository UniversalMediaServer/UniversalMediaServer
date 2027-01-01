package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.formats.v2.SubtitleType;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.subtitle.MediaSubtitle;
import net.pms.media.video.MediaVideo;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HlsHelperTest {
	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@Test
	void audioRenditionChannelsAttributeIsQuoted() throws Exception {
		String playlist = playlist();
		assertTrue(playlist.contains("#EXT-X-MEDIA:TYPE=AUDIO"), playlist);
		assertTrue(playlist.contains(",CHANNELS=\"2\","), playlist);
	}

	@Test
	void subtitlesSharingATitleAreNamedWithTheirLanguage() throws Exception {
		assertEquals(
				List.of("SUB1: English", "SUB1: Portuguese", "SUB2: German", "SUB2: Russian", "SUB3"),
				subtitleNames(
						subtitle(0, "SUB1", "eng", false),
						subtitle(1, "SUB1", "por", false),
						subtitle(2, "SUB2", "ger", false),
						subtitle(3, "SUB2", "rus", false),
						subtitle(4, "SUB3", "fre", false)));
	}

	@Test
	void subtitlesSharingTitleAndLanguageAreNumbered() throws Exception {
		assertEquals(
				List.of("SUB1", "SUB1 [2]", "SUB1 [1]", "SUB1 [1] [1]", "French", "French [1]"),
				subtitleNames(
						subtitle(0, "SUB1", "eng", false),
						subtitle(1, "SUB1 [2]", "eng", false),
						subtitle(2, "SUB1", "eng", false),
						subtitle(3, "SUB1 [1]", "eng", false),
						subtitle(4, null, "fre", false),
						subtitle(5, null, "fre", false)));
	}

	@Test
	void forcedSubtitlesSharingATitleHaveUniqueNames() throws Exception {
		assertEquals(
				List.of("SUB1: English", "SUB1: English (forced)", "SUB1: Portuguese (forced)", "SUB2 (forced)", "SUB2 (forced) [1]"),
				subtitleNames(
						subtitle(0, "SUB1", "eng", false),
						subtitle(1, "SUB1", "eng", true),
						subtitle(2, "SUB1", "por", true),
						subtitle(3, "SUB2 (forced)", "eng", true),
						subtitle(4, "SUB2", "eng", true)));
	}

	@Test
	void subtitleLanguageFallsBackToItsCode() throws Exception {
		assertEquals(
				List.of("SUB1: Undetermined", "SUB1: xx-unknown"),
				subtitleNames(
						subtitle(0, "SUB1", null, false),
						subtitle(1, "SUB1", "xx-unknown", false)));
	}

	private static MediaSubtitle subtitle(int id, String title, String lang, boolean forced) {
		var subtitle = new MediaSubtitle();
		subtitle.setId(id);
		subtitle.setType(SubtitleType.ASS);
		subtitle.setTitle(title);
		subtitle.setLang(lang);
		subtitle.setForced(forced);
		return subtitle;
	}

	private static List<String> subtitleNames(MediaSubtitle... subtitles) throws Exception {
		return playlist(subtitles)
				.lines()
				.filter(line -> line.startsWith("#EXT-X-MEDIA:TYPE=SUBTITLES"))
				.map(line -> StringUtils.substringBetween(line, ",NAME=\"", "\""))
				.toList();
	}

	private static String playlist(MediaSubtitle... subtitles) throws Exception {
		var config = new UmsConfiguration(false);
		var renderer =
				new Renderer((String) null) {
					@Override
					public UmsConfiguration getUmsConfiguration() {
						return config;
					}
				};
		var item = new RealFile(renderer, new File("sample.mkv"));
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1280);
		video.setHeight(720);
		media.addVideoTrack(video);
		var audio = new MediaAudio();
		audio.setId(0);
		media.addAudioTrack(audio);
		media.getSubtitlesTracks().addAll(List.of(subtitles));
		item.setMediaInfo(media);
		item.setTranscodingSettings(
				new TranscodingSettings(new FFmpegHlsVideo(), EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")));

		return HlsHelper.getHLSm3u8(item, renderer, "/");
	}
}
