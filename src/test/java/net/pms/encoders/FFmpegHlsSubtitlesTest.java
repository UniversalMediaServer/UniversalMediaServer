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
package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.net.URI;
import java.util.List;
import java.util.Map;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.formats.v2.SubtitleType;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.media.MediaLang;
import net.pms.media.audio.MediaAudio;
import net.pms.media.subtitle.MediaSubtitle;
import net.pms.media.video.MediaVideo;
import net.pms.parsers.YoutubeParser.VideoSource;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.WebGuiRenderer;
import net.pms.store.container.FileTranscodeVirtualFolder;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FFmpegHlsSubtitlesTest {
	@org.junit.jupiter.api.BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	private RealFile item;
	private OutputParams params;
	private Renderer renderer;
	private boolean streamSubtitles = true;
	private final FFmpegHlsVideo engine =
			new FFmpegHlsVideo() {
				@Override
				public String getExecutable() {
					return "ffmpeg";
				}
			};

	@BeforeEach
	void setup() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		var config = new UmsConfiguration(false);
		config.setFFmpegFontConfig(true);
		config.setSubtitleFontHeightPercent("7.5");
		PMS.setConfiguration(config);
		renderer =
				new Renderer((String) null) {
					@Override
					public UmsConfiguration getUmsConfiguration() {
						return config;
					}

					@Override
					public boolean streamSubsForTranscodedVideo() {
						return streamSubtitles;
					}

					@Override
					public boolean isExternalSubtitlesFormatSupported(
							MediaSubtitle sub, net.pms.store.StoreItem resource) {
						return true;
					}
				};
		item = new RealFile(renderer, new File("multiple_sub_sample.mkv"));
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1280);
		video.setHeight(720);
		media.addVideoTrack(video);
		for (int i = 0; i < 2; i++) {
			var audio = new MediaAudio();
			audio.setId(i);
			media.addAudioTrack(audio);
			media.getSubtitlesTracks().add(subtitle(i));
		}
		item.setMediaInfo(media);
		item.setParent(new FileTranscodeVirtualFolder(renderer, item));
		item.setTranscodingSettings(
				new TranscodingSettings(engine, EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")));
		params = new OutputParams(config);
		params.setMediaRenderer(renderer);
		params.setHlsConfiguration(HlsHelper.getByKey("HD_AAC-LC_0"));
	}

	private static MediaSubtitle subtitle(int id) {
		var sub = new MediaSubtitle();
		sub.setId(id);
		sub.setType(SubtitleType.SUBRIP);
		sub.setLang("eng");
		return sub;
	}

	private List<String> command() throws Exception {
		return engine.buildCommand(item, item.getMediaInfo(), params);
	}

	@Test
	void burnsSelectedExternalTrackWithConfiguredStyleAndPreservesSeekTimestamps() throws Exception {
		var sub = subtitle(100);
		sub.setExternalFileOnly(new File("selected.srt"));
		item.setMediaSubtitle(sub);
		params.setTimeSeek(60);
		var command = command();
		String filter = command.get(command.indexOf("-filter_complex") + 1);
		assertTrue(filter.contains("selected.srt"), filter);
		assertTrue(filter.contains("Fontsize=21.6"), filter);
		assertTrue(filter.contains("PrimaryColour=&H"), filter);
		assertFalse(filter.contains("setpts="), filter);
		assertFalse(command.contains("0:V")); // no second, unfiltered video output
		assertTrue(command.contains("0:a:0"));
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("TYPE=SUBTITLES"));
	}

	@Test
	void resolvedInputsKeepBurnedSubtitlesAndScalingInOneVideoFilter() throws Exception {
		var sub = subtitle(100);
		sub.setExternalFileOnly(new File("selected.srt"));
		item.setMediaSubtitle(sub);
		List<VideoSource> sources = List.of(
			new VideoSource(URI.create("https://video.example/video"), Map.of()),
			new VideoSource(URI.create("https://audio.example/audio"), Map.of()));
		var command = engine.buildCommand(item, item.getMediaInfo(), params, sources);
		String filter = command.get(command.indexOf("-filter_complex") + 1);
		assertTrue(filter.contains("selected.srt"), filter);
		assertTrue(filter.contains("force_original_aspect_ratio=decrease"), filter);
		assertFalse(command.contains("-vf"));
		assertFalse(command.contains("0:v:0"));
		assertTrue(command.contains("1:a:0"));
	}

	@Test
	void burnsSecondEmbeddedTrackInsteadOfFirst() throws Exception {
		item.setMediaSubtitle(item.getMediaInfo().getSubtitlesTracks().get(1));
		var command = command();
		String filter = command.get(command.indexOf("-filter_complex") + 1);
		assertTrue(filter.contains(":si=1"), filter);
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("SUBTITLES="));
	}

	@Test
	void offSelectionDoesNotExposeEmbeddedSubtitles() throws Exception {
		item.setMediaSubtitle(subtitle(MediaLang.DUMMY_ID));
		assertFalse(command().contains("-filter_complex"));
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("TYPE=SUBTITLES"));
	}

	@Test
	void ordinaryHlsDefaultsToTheSelectedCzechTrackEvenWhenEnglishIsFlaggedDefault() throws Exception {
		item.setParent(null);
		var tracks = item.getMediaInfo().getSubtitlesTracks();
		tracks.get(0).setDefault(true);
		tracks.get(1).setLang("cze");
		renderer.getUmsConfiguration().setAudioSubLanguages("eng,cs");
		item.setMediaSubtitle(item.resolveSubtitlesStream("eng", false));
		assertSame(tracks.get(1), item.getMediaSubtitle());
		assertFalse(command().contains("-filter_complex"));
		String playlist = HlsHelper.getHLSm3u8(item, renderer, "/");
		var english = playlist.lines().filter(line -> line.contains("NONE_NONE_0.m3u8")).findFirst().orElseThrow();
		var czech = playlist.lines().filter(line -> line.contains("NONE_NONE_1.m3u8")).findFirst().orElseThrow();
		assertTrue(english.contains("DEFAULT=NO"), english);
		assertTrue(czech.contains("DEFAULT=YES"), czech);
		assertTrue(czech.contains("LANGUAGE=\"cs\""), czech);
		params.setHlsConfiguration(HlsHelper.getByKey("NONE_NONE_1"));
		assertTrue(command().contains("0:s:1"));
	}

	@Test
	void ordinaryVideoBurnsSelectedTrackWhenRendererCannotStreamSubtitles() throws Exception {
		item.setParent(null);
		streamSubtitles = false;
		item.setMediaSubtitle(item.getMediaInfo().getSubtitlesTracks().get(1));
		var command = command();
		assertTrue(command.get(command.indexOf("-filter_complex") + 1).contains(":si=1"));
		assertFalse(command.contains("0:V"));
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("TYPE=SUBTITLES"));
		params.setHlsConfiguration(HlsHelper.getByKey("NONE_AAC-LC_0"));
		assertFalse(command().contains("-filter_complex"));
	}

	@Test
	void ordinaryVideoBurnsSelectedExternalAndBitmapSubtitles() throws Exception {
		item.setParent(null);
		var sub = subtitle(100);
		sub.setExternalFileOnly(new File("film.cs.srt"));
		item.setMediaSubtitle(sub);
		var command = command();
		assertTrue(command.get(command.indexOf("-filter_complex") + 1).contains("film.cs.srt"));
		var bitmap = item.getMediaInfo().getSubtitlesTracks().get(1);
		bitmap.setType(SubtitleType.PGS);
		item.setMediaSubtitle(bitmap);
		command = command();
		assertTrue(command.get(command.indexOf("-filter_complex") + 1).contains("0:s:1]overlay"));
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("TYPE=SUBTITLES"));
	}

	@Test
	void webPlayerStreamsExternalTextWithoutBurningOrDefaultingAnEmbeddedTrack() throws Exception {
		item.setParent(null);
		var config = renderer.getUmsConfiguration();
		renderer = new WebGuiRenderer(null, 0, "Chrome", "cs") {
			@Override
			public void setUserId(int userId) {
				// This command test does not need an account or database.
			}

			@Override
			public UmsConfiguration getUmsConfiguration() {
				return config;
			}
		};
		params.setMediaRenderer(renderer);
		var sub = subtitle(0); // Sidecars can share an id with an embedded track.
		sub.setExternalFileOnly(new File("film.cs.srt"));
		item.setMediaSubtitle(sub);
		assertFalse(command().contains("-filter_complex"));
		String playlist = HlsHelper.getHLSm3u8(item, renderer, "/");
		assertTrue(playlist.contains("TYPE=SUBTITLES"));
		assertFalse(playlist.lines().filter(line -> line.startsWith("#EXT-X-MEDIA:TYPE=SUBTITLES"))
			.anyMatch(line -> line.contains("DEFAULT=YES")), playlist);
		item.setParent(new FileTranscodeVirtualFolder(renderer, item));
		assertTrue(command().contains("-filter_complex"));
	}

	@Test
	void disabledSubtitlesSuppressRenditionsAndBurnInForOrdinaryPlayback() throws Exception {
		item.setParent(null);
		item.setMediaSubtitle(item.getMediaInfo().getSubtitlesTracks().get(1));
		renderer.getUmsConfiguration().setDisableSubtitles(true);
		assertFalse(command().contains("-filter_complex"));
		assertFalse(HlsHelper.getHLSm3u8(item, renderer, "/").contains("TYPE=SUBTITLES"));
	}

	@Test
	void exposesOneCompleteVodSubtitleTrackAndSixSecondVideoSegments() {
		item.getMediaInfo().setDuration(13.25);
		String subtitles = HlsHelper.getHLSm3u8ForRendition(item, renderer, "/", "NONE_NONE_1");
		assertTrue(subtitles.contains("#EXT-X-TARGETDURATION:14\n"));
		assertTrue(subtitles.contains("/NONE_NONE_1/0.vtt"));
		assertEquals(1, subtitles.lines().filter(line -> line.startsWith("#EXTINF:")).count());
		String video = HlsHelper.getHLSm3u8ForRendition(item, renderer, "/", "HD_NONE");
		assertTrue(video.contains("#EXT-X-TARGETDURATION:6\n"));
		assertEquals(3, video.lines().filter(line -> line.startsWith("#EXTINF:")).count());
	}

	@Test
	void audioRenditionsDoNotBurnVideoSubtitles() throws Exception {
		item.setMediaSubtitle(item.getMediaInfo().getSubtitlesTracks().get(1));
		params.setHlsConfiguration(HlsHelper.getByKey("NONE_AAC-LC_0"));
		assertFalse(command().contains("-filter_complex"));
	}
}
