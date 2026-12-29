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
import java.util.ArrayList;
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.video.MediaVideo;
import net.pms.renderers.OutputOverride;
import net.pms.renderers.Renderer;
import net.pms.store.StoreResource;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * A video filter must not lead to a second, unfiltered video stream when the
 * audio track is selected with -map.
 */
class FFmpegMultipleAudioFilterTest {

	private static UmsConfiguration umsConfiguration;

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		umsConfiguration = new UmsConfiguration(false);
		PMS.setConfiguration(umsConfiguration);
	}

	@Test
	void filterWithMultipleAudioTracksMapsOnlyTheFilteredVideo() throws Exception {
		List<String> command = command(true, 2);
		assertTrue(command.contains("-filter_complex"));
		assertFalse(command.contains("0:V"), "0:V would add a second, unfiltered video stream");
		assertMapped(command, "0:a:1");
	}

	@Test
	void noFilterWithMultipleAudioTracksStillMapsTheVideo() throws Exception {
		List<String> command = command(false, 2);
		assertFalse(command.contains("-filter_complex"));
		assertMapped(command, "0:V");
		assertMapped(command, "0:a:1");
	}

	@Test
	void filterWithOneAudioTrackMapsNothing() throws Exception {
		List<String> command = command(true, 1);
		assertTrue(command.contains("-filter_complex"));
		assertFalse(command.contains("-map"));
	}

	private static void assertMapped(List<String> command, String stream) {
		int index = command.indexOf(stream);
		assertTrue(index > 0 && "-map".equals(command.get(index - 1)), stream + " must be mapped in " + command);
	}

	private static List<String> command(boolean withFilter, int audioTracks) throws Exception {
		var renderer = new CapturingRenderer(withFilter ? "scale=1280:720" : null);
		var engine = new FFMpegVideo() {
			@Override
			public String getExecutable() {
				return "ffmpeg";
			}
		};
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1920);
		video.setHeight(1080);
		media.addVideoTrack(video);
		for (int i = 0; i < audioTracks; i++) {
			var audio = new MediaAudio();
			audio.setId(i);
			media.addAudioTrack(audio);
		}
		var item = new RealFile(renderer, new File("multiple_audio.mkv"));
		item.setMediaInfo(media);
		item.setTranscodingSettings(new TranscodingSettings(engine, EncodingFormat.VIDEO.get("MPEGTS-H264-AC3")));
		var params = new OutputParams(umsConfiguration);
		params.setMediaRenderer(renderer);
		params.setAid(media.getAudioTracks().get(audioTracks - 1));

		var captured = assertThrows(CommandCaptured.class, () -> engine.launchTranscode(item, media, params));
		return captured.command;
	}

	private static class CommandCaptured extends RuntimeException {
		private final transient List<String> command;

		CommandCaptured(List<String> command) {
			this.command = command;
		}
	}

	/**
	 * Captures the command once inputs, filters and stream mapping are set,
	 * before any pipe or process is created.
	 */
	private static class CapturingRenderer extends Renderer implements OutputOverride {
		private final String videoFilter;

		CapturingRenderer(String videoFilter) throws Exception {
			super((String) null);
			this.videoFilter = videoFilter;
		}

		@Override
		public UmsConfiguration getUmsConfiguration() {
			return umsConfiguration;
		}

		@Override
		public String getFFmpegVideoFilterOverride() {
			return videoFilter;
		}

		@Override
		public boolean getOutputOptions(List<String> cmdList, StoreResource resource, Engine engine, OutputParams params) {
			throw new CommandCaptured(new ArrayList<>(cmdList));
		}

		@Override
		public boolean addSubtitles() {
			return false;
		}
	}
}
