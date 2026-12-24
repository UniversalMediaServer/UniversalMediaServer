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
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.media.video.MediaVideo;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * FFmpeg keeps 10-bit video only when the Supported line of the format it
 * transcodes to accepts it, so a renderer can take 10-bit HEVC but 8-bit
 * H.264.
 */
class FFmpegVideoBitDepthTest {

	private static final String H264_8_BIT = "f:mpegts v:h264 vbd:8 m:video/vnd.dlna.mpeg-tts";
	private static final String H264_ANY_BIT = "f:mpegts v:h264 m:video/vnd.dlna.mpeg-tts";
	private static final String H265_ANY_BIT = "f:mpegts v:h265 m:video/vnd.dlna.mpeg-tts";

	private static UmsConfiguration umsConfiguration;

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		umsConfiguration = new UmsConfiguration(false);
		PMS.setConfiguration(umsConfiguration);
	}

	@Test
	void tenBitVideoIsTranscodedToEightBitH264WhenVbdSaysSo() throws Exception {
		assertEightBit(options(10, "MPEGTS-H264-AC3", H264_8_BIT, H265_ANY_BIT));
	}

	@Test
	void tenBitVideoStaysTenBitInH265() throws Exception {
		assertFalse(options(10, "MPEGTS-H265-AC3", H264_8_BIT, H265_ANY_BIT).contains("-pix_fmt"));
	}

	@Test
	void tenBitVideoStaysTenBitInH264WithoutVbd() throws Exception {
		assertFalse(options(10, "MPEGTS-H264-AC3", H264_ANY_BIT, H265_ANY_BIT).contains("-pix_fmt"));
	}

	@Test
	void eightBitVideoIsTranscodedToEightBitH264() throws Exception {
		assertEightBit(options(8, "MPEGTS-H264-AC3", H264_8_BIT, H265_ANY_BIT));
	}

	@Test
	void tenBitH264IsNotRemuxedWhenVbdSaysEightBit() throws Exception {
		var media = media(10);
		media.getDefaultVideoTrack().setCodec("h264");
		assertFalse(renderer(H264_8_BIT).isVideoStreamTypeSupportedInTranscodingContainer(media, EncodingFormat.VIDEO.get("MPEGTS-H264-AC3"), null));
		assertTrue(renderer(H264_ANY_BIT).isVideoStreamTypeSupportedInTranscodingContainer(media, EncodingFormat.VIDEO.get("MPEGTS-H264-AC3"), null));
	}

	private static void assertEightBit(List<String> options) {
		int index = options.indexOf("-pix_fmt");
		assertTrue(index >= 0 && index + 1 < options.size(), "-pix_fmt is missing from " + options);
		assertEquals("yuv420p", options.get(index + 1));
	}

	private static Renderer renderer(String... supportLines) throws Exception {
		var formatConfiguration = new FormatConfiguration(List.of(supportLines));
		return new Renderer((String) null) {
			@Override
			public UmsConfiguration getUmsConfiguration() {
				return umsConfiguration;
			}

			@Override
			public String getSupportedVideoBitDepths() {
				return "8,10,12";
			}

			@Override
			public FormatConfiguration getFormatConfiguration() {
				return formatConfiguration;
			}
		};
	}

	private static MediaInfo media(int bitDepth) {
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1920);
		video.setHeight(1080);
		video.setBitDepth(bitDepth);
		media.addVideoTrack(video);
		return media;
	}

	private static List<String> options(int bitDepth, String encodingFormat, String... supportLines) throws Exception {
		var renderer = renderer(supportLines);
		var engine = new FFMpegVideo() {
			@Override
			public String getExecutable() {
				return "ffmpeg";
			}
		};
		var media = media(bitDepth);
		var item = new RealFile(renderer, new File("video.mkv"));
		item.setMediaInfo(media);
		item.setTranscodingSettings(new TranscodingSettings(engine, EncodingFormat.VIDEO.get(encodingFormat)));
		var params = new OutputParams(umsConfiguration);
		params.setMediaRenderer(renderer);
		return engine.getVideoTranscodeOptions(item, media, params, false);
	}

}
