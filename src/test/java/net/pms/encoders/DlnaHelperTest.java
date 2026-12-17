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
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.io.File;
import java.util.stream.Stream;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.media.video.MediaVideo;
import net.pms.network.HTTPResource;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.DlnaHelper;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class DlnaHelperTest {

	private static UmsConfiguration previousConfiguration;
	private static Renderer renderer;

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		previousConfiguration = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		renderer = new Renderer((String) null) {
			@Override
			public boolean isDLNAOrgPNUsed() {
				return true;
			}
		};
	}

	@AfterAll
	static void restoreConfiguration() {
		PMS.setConfiguration(previousConfiguration);
	}

	@TestFactory
	Stream<DynamicTest> mpegTsProfilesDistinguishStreamingFromTranscoding() {
		return Stream.of(
			dynamicTest("Streamed H.264", () -> assertMpegTsProfile("h264", 1920, 1080, false, "AVC_TS_NA")),
			dynamicTest("Transcoded H.264", () -> assertMpegTsProfile("h264", 1920, 1080, true, "AVC_TS_NA_ISO")),
			dynamicTest("Streamed MPEG-2 SD", () -> assertMpegTsProfile("mpeg2", 720, 576, false, "MPEG_TS_SD_NA")),
			dynamicTest("Streamed MPEG-2 HD", () -> assertMpegTsProfile("mpeg2", 1920, 1080, false, "MPEG_TS_HD_NA")),
			dynamicTest("Transcoded MPEG-2 SD", () -> assertMpegTsProfile("mpeg2", 720, 576, true, "MPEG_TS_SD_NA_ISO")),
			dynamicTest("Transcoded MPEG-2 HD", () -> assertMpegTsProfile("mpeg2", 1920, 1080, true, "MPEG_TS_HD_NA_ISO"))
		);
	}

	private static void assertMpegTsProfile(String codec, int width, int height, boolean transcoded, String profile) {
		MediaInfo media = new MediaInfo();
		media.setContainer(FormatConfiguration.MPEGTS);
		MediaVideo video = new MediaVideo();
		video.setCodec(codec);
		video.setWidth(width);
		video.setHeight(height);
		media.addVideoTrack(video);
		RealFile item = item(media);
		if (transcoded) {
			transcode(item, video.isH264() ? "MPEGTS-H264-AC3" : "MPEGTS-MPEG2-AC3");
		}
		assertProfile(item, profile);
	}

	@Test
	void mpeg2ProfileWithoutVideoMetadataDoesNotDereferenceAMissingTrack() {
		RealFile item = item(new MediaInfo());
		transcode(item, "MPEGTS-MPEG2-AC3");
		assertProfile(item, "MPEG_TS_SD_NA_ISO");
	}

	private static RealFile item(MediaInfo media) {
		RealFile item = new RealFile(renderer, new File("film.ts")) {
			@Override
			public String getRendererMimeType() {
				return HTTPResource.MPEG_TYPEMIME;
			}
		};
		item.setMediaInfo(media);
		return item;
	}

	private static void transcode(RealFile item, String format) {
		item.setTranscodingSettings(new TranscodingSettings(new FFMpegVideo(), EncodingFormat.VIDEO.get(format)));
	}

	private static void assertProfile(RealFile item, String profile) {
		String features = DlnaHelper.getDlnaContentFeatures(item, renderer);
		assertEquals("DLNA.ORG_PN=" + profile, features.split(";")[0]);
	}
}
