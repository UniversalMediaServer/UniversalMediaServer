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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
import net.pms.store.StoreItem;
import net.pms.store.item.FeedItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FFmpegYoutubeHlsTest {

	@TempDir
	Path temp;
	private final VideoSource video = new VideoSource(URI.create("https://video.example/video"), Map.of("User-Agent", "video-agent"));
	private final VideoSource audio = new VideoSource(URI.create("https://audio.example/audio"), Map.of("User-Agent", "audio-agent"));
	private FFmpegHlsVideo engine;
	private FeedItem item;
	private Renderer renderer;
	private OutputParams params;

	@BeforeEach
	void setup() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		var config = new UmsConfiguration(false) {
			@Override
			public File getTempFolder() {
				return temp.toFile();
			}
		};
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
	void keepsResolvedInputsStableAcrossRequestsForTheSameCachedWindow() throws Exception {
		params.setTimeSeek(6);
		params.setTimeEnd(12);

		List<String> command = engine.buildCommand(item, item.getMediaInfo(), params, List.of(video, audio));
		for (VideoSource source : List.of(video, audio)) {
			int input = command.indexOf(source.uri().toString());
			assertEquals(List.of("-headers", "User-Agent: " + source.headers().get("User-Agent") + "\r\n", "-i"),
				command.subList(input - 3, input));
		}
		assertTrue(Collections.indexOfSubList(command, List.of("-map", "0:v:0", "-map", "1:a:0")) >= 0);
		assertFalse(command.contains("-ss"));
		assertFalse(command.contains("-t"));
		assertFalse(command.contains("-f"));
		params.setTimeSeek(12);
		params.setTimeEnd(14);
		assertEquals(command, engine.buildCommand(item, item.getMediaInfo(), params, List.of(video, audio)));
	}

	@Test
	void mapsBothTracksFromOneInputForTheProgressiveSourceFallback() throws Exception {
		params.setTimeEnd(6);

		List<String> command = engine.buildCommand(item, item.getMediaInfo(), params, List.of(video));
		assertTrue(Collections.indexOfSubList(command, List.of("-map", "0:v:0", "-map", "0:a:0")) >= 0);
		assertFalse(command.contains("-f"));
	}

	@Test
	void sharesAWindowFromTheRequestedSegmentAndSeeksBothResolvedInputsTogether() throws Exception {
		Path classes = Path.of(HlsTranscodeCacheTest.SegmentWriter.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		String java = ProcessHandle.current().info().command().orElseThrow();
		engine = new FFmpegHlsVideo() {
			@Override
			public String getExecutable() {
				return java;
			}

			@Override
			List<String> buildCommand(StoreItem resource, MediaInfo media, OutputParams outputParams,
				List<VideoSource> sources) throws IOException {
				List<String> command = super.buildCommand(resource, media, outputParams, sources);
				command.addAll(1, List.of("-cp", classes.toString(), HlsTranscodeCacheTest.SegmentWriter.class.getName(), temp.toString()));
				return command;
			}
		};
		item.getMediaInfo().setDuration(55.0);
		for (int segment : new int[]{5, 6, 8, 7}) {
			params.setTimeSeek(segment * 6);
			params.setTimeEnd((segment + 1) * 6);
			try (InputStream stream = engine.launchTranscode(item, item.getMediaInfo(), params, List.of(video, audio)).getInputStream(0)) {
				assertEquals(Double.toString(segment * 6.0), new String(stream.readAllBytes(), StandardCharsets.UTF_8));
			}
		}
		assertEquals(List.of("30.0"), Files.readAllLines(temp.resolve("starts")));
		List<String> command = Files.readAllLines(temp.resolve("arguments"));
		for (VideoSource source : List.of(video, audio)) {
			int input = command.indexOf(source.uri().toString());
			assertEquals(List.of("-ss", "30.0", "-i"), command.subList(input - 3, input));
			assertTrue(command.contains("User-Agent: " + source.headers().get("User-Agent")));
		}
		assertEquals("54.0", command.get(command.indexOf("-to") + 1));
		assertEquals("mpegts", command.get(command.indexOf("-segment_format") + 1));
		assertFalse(command.contains("-t"));
	}
}
