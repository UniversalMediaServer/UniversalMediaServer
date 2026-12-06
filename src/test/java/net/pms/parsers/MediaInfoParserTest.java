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
package net.pms.parsers;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import net.pms.TestHelper;
import net.pms.configuration.FormatConfiguration;
import net.pms.database.MediaDatabase;
import net.pms.formats.Format;
import net.pms.formats.FormatFactory;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.video.MediaVideo;
import net.pms.parsers.mediainfo.StreamKind;
import net.pms.parsers.mediainfo.MediaInfoHelper;
import net.pms.store.ThumbnailSource;
import net.pms.util.InputFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.images.ArtworkFactory;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;

public class MediaInfoParserTest {

	@BeforeAll
	public static void setUPClass() {
		ParserTest.setUpClass();
	}

	private static MediaInfo getTestFileMediaInfo(String testFile) {
		File file = ParserTest.getTestFile(testFile);
		Format format = FormatFactory.getAssociatedFormat(file.getAbsolutePath());
		MediaInfo mediaInfo = new MediaInfo();

		MediaInfoParser.parse(mediaInfo, file, format.getType());
		return mediaInfo;
	}

	@Test
	public void testGetFormatProfile() throws Exception {
		assertEquals(MediaInfoParser.getFormatProfile("Main 10@L5@Main")[0], "main 10");
		assertEquals(MediaInfoParser.getFormatProfile("Main@L2.0")[0], "main");
		assertEquals(MediaInfoParser.getFormatProfile("High@L3.0")[0], "high");
		assertEquals(MediaInfoParser.getFormatProfile("high@l4.0")[0], "high");
		assertEquals(MediaInfoParser.getFormatProfile("hIgH@L4.1")[0], "high");
		assertEquals(MediaInfoParser.getFormatProfile("LOW@L4.1")[0], "low");
	}

	@Test
	public void testGetFormatProfileInvalidInput() throws Exception {
		assertNull(MediaInfoParser.getFormatProfile("@L5@Main")[0]);
		assertNull(MediaInfoParser.getFormatProfile("@L2.0")[0]);
		assertNull(MediaInfoParser.getFormatProfile("@l2.0")[0]);
		assertNull(MediaInfoParser.getFormatProfile("@2.0")[0]);
	}

	@Test
	public void testGetFormatLevel() throws Exception {
		assertEquals(MediaInfoParser.getFormatProfile("Main 10@L5@Main")[1], "5");
		assertEquals(MediaInfoParser.getFormatProfile("L10@5@L2.0")[1], "5");
		assertEquals(MediaInfoParser.getFormatProfile("Main@L2.0")[1], "2.0");
		assertEquals(MediaInfoParser.getFormatProfile("High@L3.0")[1], "3.0");
		assertEquals(MediaInfoParser.getFormatProfile("hIgH@L4.1")[1], "4.1");
		assertNull(MediaInfoParser.getFormatProfile("5.1")[1]);
		assertNull(MediaInfoParser.getFormatProfile("level5")[1]);
	}

	@Test
	public void testGetFormatTier() throws Exception {
		assertEquals(MediaInfoParser.getFormatProfile("Main 10@L5@Main")[2], "main");
		assertEquals(MediaInfoParser.getFormatProfile("10@5@maIn")[2], "main");
		assertNull(MediaInfoParser.getFormatProfile("High@L3.0")[2]);
		assertNull(MediaInfoParser.getFormatProfile("High@3.0")[2]);
	}

	@Test
	public void testGetSpecificID() throws Exception {
		assertEquals(MediaInfoParser.getSpecificID("256"), 256);
		assertEquals(MediaInfoParser.getSpecificID("189 (0xBD)-32 (0x80)"), 32);
		assertEquals(MediaInfoParser.getSpecificID("189 (0xBD)"), 189);
		assertEquals(MediaInfoParser.getSpecificID("189 (0xBD)-"), 189);
		assertEquals(MediaInfoParser.getSpecificID("1-CC1"), 331);
	}

	@Test
	public void testGetFrameRateModeValue() throws Exception {
		assertEquals(MediaInfoParser.getFrameRateModeValue("VBR"), "VBR");
		assertEquals(MediaInfoParser.getFrameRateModeValue("CBR/VBR"), "CBR");
	}

	@Test
	public void testSetFormat() throws Exception {

		MediaInfo media = new MediaInfo();
		MediaVideo video = new MediaVideo();
		MediaAudio audio = new MediaAudio();
		MediaInfoParser.setFormat(StreamKind.GENERAL, media, video, audio, "XVID", null);
		assertEquals(FormatConfiguration.DIVX, media.getContainer());
		MediaInfoParser.setFormat(StreamKind.VIDEO, media, video, audio, "XVID", null);
		assertEquals(FormatConfiguration.DIVX, video.getCodec());
		media.setContainer("");
		MediaInfoParser.setFormat(StreamKind.GENERAL, media, video, audio, "mp42 (mp42/isom)", null);
		assertEquals(FormatConfiguration.MP4, media.getContainer());
		video.setCodec("");
		MediaInfoParser.setFormat(StreamKind.VIDEO, media, video, audio, "DIVX", null);
		assertEquals(FormatConfiguration.DIVX, video.getCodec());
		// TODO this can continue with other container, video and audio formats
	}

	@Test
	public void testEmbeddedArtworkDoesNotTriggerStandaloneImageParsing(@TempDir Path tempDir) throws Exception {
		File mp3 = Files.copy(ParserTest.getTestFile("audio-mp3-infos.mp3").toPath(), tempDir.resolve("cover.mp3")).toFile();
		var audioFile = AudioFileIO.read(mp3);
		var artwork = ArtworkFactory.createArtworkFromFile(ParserTest.getTestFile("image-jpeg.jpg"));
		audioFile.getTagOrCreateAndSetDefault().setField(artwork);
		audioFile.commit();

		Logger logger = (Logger) LoggerFactory.getLogger(MediaInfoParser.class);
		Level previousLevel = logger.getLevel();
		ListAppender<ILoggingEvent> events = new ListAppender<>();
		events.start();
		logger.addAppender(events);
		logger.setLevel(Level.DEBUG);
		try {
			MediaInfo media = new MediaInfo();
			MediaInfoParser.parse(media, mp3, Format.AUDIO);

			assertTrue(media.isAudio());
			assertEquals(1, media.getImageCount());
			assertEquals(ThumbnailSource.EMBEDDED, media.getThumbnailSource());
			assertFalse(events.list.stream().anyMatch(event -> event.getFormattedMessage().contains("Error parsing image")));
		} finally {
			logger.detachAppender(events);
			logger.setLevel(previousLevel);
			events.stop();
		}
	}

	@Test
	public void testInvalidCoverDataPreservesMetadata() {
		for (String filename : new String[] {"audio-mp3-infos.mp3", "audio-flac24.flac", "video-h264-aac.mp4"}) {
			File file = ParserTest.getTestFile(filename);
			int type = FormatFactory.getAssociatedFormat(file.getAbsolutePath()).getType();
			MediaInfo expected = getTestFileMediaInfo(filename);
			assertTrue(expected.isMediaParsed());
			for (String cover : new String[] {"!invalid!", "A", "AAAA=", " / "}) {
				MediaInfoHelper helper = new MediaInfoHelper(false) {
					@Override
					public String get(StreamKind kind, int stream, String field) {
						return kind == StreamKind.GENERAL && "Cover_Data".equals(field) ? cover : super.get(kind, stream, field);
					}
				};
				assertTrue(helper.isValid(), String.valueOf(helper.getLoadingError()));
				helper.option("Language", "en");
				helper.option("ReadByHuman", "0");
				helper.option("File_HighestFormat", "0");
				MediaInfo media = new MediaInfo();
				MediaInfoParser.parse(media, file, type, () -> helper);
				assertTrue(media.isMediaParsed(), filename + ": " + cover);
				assertEquals(expected.toString(), media.toString());
				assertNull(media.getThumbnailId());
				assertFalse(media.isParsing());
				assertFalse(helper.isValid(), "Native handle must be closed");
			}
		}
	}

	@Test
	public void testStandaloneImagesWithUnknownType(@TempDir Path tempDir) throws Exception {
		for (String filename : new String[] {"image-jpeg.jpg", "image-png.png"}) {
			File file = Files.copy(ParserTest.getTestFile(filename).toPath(), tempDir.resolve(filename + ".unknown")).toFile();
			MediaInfo expected = new MediaInfo();
			MetadataExtractorParser.parse(file, expected);
			for (int type : new int[] {Format.IMAGE, Format.UNKNOWN, Format.UNSET}) {
				MediaInfo media = new MediaInfo();
				MediaInfoParser.parse(media, file, type);
				assertTrue(media.isMediaParsed());
				assertTrue(media.isImage());
				assertNotNull(media.getImageInfo());
				assertEquals(expected.toString(), media.toString());
				assertEquals(MetadataExtractorParser.PARSER_NAME, media.getMediaParser());
				InputFile input = new InputFile();
				input.setFile(file);
				var thumbnail = Parser.getThumbnail(media, input, null, Format.IMAGE, null);
				assertNotNull(thumbnail);
				assertEquals(256, thumbnail.getWidth());
				assertEquals(256, thumbnail.getHeight());
			}
		}
	}

	@Test
	public void testMp3AndFlacCoversPreserveAudioMetadata(@TempDir Path tempDir) throws Exception {
		MediaDatabase.init();
		for (String filename : new String[] {"audio-mp3-infos.mp3", "audio-flac24.flac"}) {
			File file = Files.copy(ParserTest.getTestFile(filename).toPath(), tempDir.resolve(filename)).toFile();
			var audioFile = AudioFileIO.read(file);
			audioFile.getTagOrCreateAndSetDefault().setField(ArtworkFactory.createArtworkFromFile(ParserTest.getTestFile("image-jpeg.jpg")));
			audioFile.commit();
			MediaInfo baseline = new MediaInfo();
			MediaInfoParser.parse(baseline, file, Format.AUDIO);
			assertTrue(baseline.isMediaParsed());
			assertTrue(baseline.isAudio());
			assertEquals(1, baseline.getImageCount());
			assertNotNull(baseline.getThumbnail());
			for (int type : new int[] {Format.AUDIO, Format.UNKNOWN, Format.UNSET}) {
				MediaInfo media = new MediaInfo();
				MediaInfoParser.parse(media, file, type);
				assertTrue(media.isMediaParsed());
				assertTrue(media.isAudio());
				assertNull(media.getImageInfo(), "Embedded artwork must not be parsed as a standalone image");
				assertEquals(baseline.toString(), media.toString());
				assertEquals(MediaInfoParser.PARSER_NAME, media.getMediaParser());
				assertEquals(ThumbnailSource.EMBEDDED, media.getThumbnailSource());
				assertNotNull(media.getThumbnail());
				assertEquals(256, media.getThumbnail().getWidth());
				assertEquals(256, media.getThumbnail().getHeight());
			}
		}
	}

	@Test
	public void testContainerProperties() throws Exception {
		// Check if the MediaInfo library is properly installed and initialized
		// especially on Linux which needs users to be involved.
		assertTrue(
				MediaInfoParser.isValid(),
				"\r\nYou do not appear to have MediaInfo installed on your machine, please install it before running this test\r\n" +
				 "\r\n" + MediaInfoParser.LOADING_ERROR + "\r\n"
		);

		//video
		assertEquals(
			"Container: MP4, Size: 1325017, Overall Bitrate: 676979, Duration: 0:00:15.658, Video Tracks: 1 [Video Id: 0, Codec: h264, Format Profile: progressive high, Format Level: 3, Stream Order: 0, Duration: 0:00:15.640, Resolution: 640 x 360, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.601, Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Codec: AAC-LC, Stream Order: 1, Bitrate: 125547, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/mp4",
			getTestFileMediaInfo("video-h264-aac.mp4").toString()
		);
		assertEquals(
			"Container: MKV, Size: 2097841, Overall Bitrate: 1575843, Duration: 0:00:10.650, Video Tracks: 1 [Video Id: 0, Default, Codec: mp4, Format Profile: simple, Format Level: 1, Stream Order: 0, Duration: 0:00:10.650, Resolution: 1280 x 720, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate Mode: VFR (VFR)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: AAC-LC, Stream Order: 1, Bitrate: 0, Channels: 6, Sample Frequency: 48000 Hz, Video Delay: 5], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-mpeg4-aac.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 5291494, Overall Bitrate: 2619551, Duration: 0:00:16.160, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main, Format Level: 4, Format Tier: main, Stream Order: 0, Duration: 0:00:16.160, Resolution: 1920 x 960, Display Aspect Ratio: 2.00:1, Frame Rate: 25.0, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.709], Audio Tracks: 1 [Audio Id: 0, Default, Title: Stereo, Language Code: eng, Codec: AAC-LC, Stream Order: 1, Bitrate: 0, Channels: 2, Sample Frequency: 48000 Hz, Video Delay: -21], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265-aac.mkv").toString()
		);
		assertEquals(
			"Container: OGG, Size: 1734919, Overall Bitrate: 454643, Duration: 0:00:30.528, Video Tracks: 1 [Video Id: 0, Codec: theora, Duration: 0:00:30.533, Resolution: 480 x 270, Display Aspect Ratio: 16:9, Frame Rate: 30.0], Audio Tracks: 1 [Audio Id: 0, Codec: Vorbis, Optional Id: 2227160962, Bitrate: 112000, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/ogg",
			getTestFileMediaInfo("video-theora-vorbis.ogg").toString()
		);
		assertEquals(
			"Container: MP4, Size: 3538130, Overall Bitrate: 542149, Duration: 0:00:52.209, Video Tracks: 1 [Video Id: 0, Codec: h264, Format Profile: high, Format Level: 3, Stream Order: 0, Duration: 0:00:52.209, Resolution: 720 x 480, Display Aspect Ratio: 2.35:1, Pixel Aspect Ratio: 1.563, Scan Type: Progressive, Frame Rate: 24.0, Frame Rate Mode: CFR (CFR), Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Default, Codec: AAC-LC, Stream Order: 1, Bitrate: 128290, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/mp4",
			getTestFileMediaInfo("video-h264-aac.m4v").toString()
		);
		assertEquals(
			"Container: 3G2, Size: 1792091, Overall Bitrate: 275410, Duration: 0:00:52.056, Video Tracks: 1 [Video Id: 0, Codec: mp4, Format Profile: simple, Format Level: 1, Stream Order: 0, Duration: 0:00:52.056, Resolution: 360 x 240, Display Aspect Ratio: 3:2, Scan Type: Progressive, Frame Rate: 18.0, Frame Rate Mode: CFR (CFR)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: AAC-LC, Stream Order: 1, Bitrate: 59721, Channels: 2, Sample Frequency: 22050 Hz], Mime Type: video/3gpp2",
			getTestFileMediaInfo("video-mp4-aac.3g2").toString()
		);
		assertEquals(
			"Container: AVI, Size: 3893340, Overall Bitrate: 598711, Duration: 0:00:52.023, Video Tracks: 1 [Video Id: 0, Title: Sintel Trailer, Codec: mp4, Stream Order: 0, Duration: 0:00:51.542, Resolution: 360 x 240, Display Aspect Ratio: 3:2, Frame Rate: 24.0], Audio Tracks: 1 [Audio Id: 0, Codec: ADPCM, Bitrate: 128000, Bits per Sample: 4, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-mp4-adpcm.avi").toString()
		);
		assertEquals(
			"Container: MOV, Size: 2658492, Overall Bitrate: 408339, Duration: 0:00:52.084, Video Tracks: 1 [Video Id: 0, Language Code: eng, Title: Sintel Trailer, Codec: mp4, Format Profile: simple, Format Level: 1, Stream Order: 0, Duration: 0:00:52.084, Resolution: 360 x 240, Display Aspect Ratio: 3:2, Scan Type: Progressive, Frame Rate: 24.0, Frame Rate Mode: CFR (CFR)], Audio Tracks: 1 [Audio Id: 0, Default, Language Code: eng, Codec: AAC-LC, Stream Order: 1, Bitrate: 125805, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/quicktime",
			getTestFileMediaInfo("video-mp4-aac.mov").toString()
		);
		assertEquals(
			"Container: WMV, Size: 3002945, Overall Bitrate: 460107, Duration: 0:00:52.213, Video Tracks: 1 [Video Id: 0, Codec: wmv, Stream Order: 0, Duration: 0:00:52.208, Resolution: 360 x 240, Display Aspect Ratio: 2.35:1, Pixel Aspect Ratio: 1.563, Frame Rate: 24.0], Audio Tracks: 1 [Audio Id: 0, Codec: WMA, Stream Order: 1, Bitrate: 128000, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/x-ms-wmv",
			getTestFileMediaInfo("video-wmv-wma.wmv").toString()
		);
		assertEquals(
			"Container: WEBM, Size: 901185, Overall Bitrate: 236044, Duration: 0:00:30.543, Video Tracks: 1 [Video Id: 0, Default, Codec: vp8, Stream Order: 0, Duration: 0:00:30.033, Resolution: 480 x 270, Display Aspect Ratio: 16:9, Frame Rate: 30.0, Frame Rate Mode: CFR (CFR)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: Vorbis, Stream Order: 1, Bitrate: 112000, Channels: 2, Sample Frequency: 48000 Hz, Video Delay: -3], Mime Type: video/webm",
			getTestFileMediaInfo("video-vp8-vorbis.webm").toString()
		);
		assertEquals(
			"Container: FLV, Size: 2097492, Overall Bitrate: 1529899, Duration: 0:00:10.968, Video Tracks: 1 [Video Id: 0, Codec: sor, Duration: 0:00:10.960, Resolution: 1280 x 720, Display Aspect Ratio: 16:9], Audio Tracks: 1 [Audio Id: 0, Codec: AAC-LC, Bitrate: 375000, Channels: 2, Sample Frequency: 48000 Hz, Video Delay: 3], Mime Type: video/x-flv",
			getTestFileMediaInfo("video-sor-aac.flv").toString()
		);
		assertEquals(
			"Container: AVI, Size: 742478, Overall Bitrate: 194029, Duration: 0:00:30.613, Video Tracks: 1 [Video Id: 0, Codec: h264, Format Profile: high, Format Level: 2.1, Stream Order: 0, Duration: 0:00:30.033, Resolution: 480 x 270, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 30.0, Frame Rate Mode: VFR (VFR), Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Codec: AAC-LC, Stream Order: 1, Bitrate: 139632, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-h264-aac.avi").toString()
		);
		assertEquals(
			"Container: MP4, Size: 245747, Overall Bitrate: 130716, Duration: 0:00:15.040, Video Tracks: 1 [Video Id: 0, Title: vid, Codec: av1, Format Profile: main, Format Level: 3.0, Stream Order: 1, Duration: 0:00:15.000, Resolution: 960 x 540, Display Aspect Ratio: 16:9, Frame Rate: 25.0, Frame Rate Mode: CFR (CFR)], Audio Tracks: 1 [Audio Id: 0, Title: snd, Language Code: snd, Codec: AAC-LC, Stream Order: 0, Bitrate: 8887, Channel: 1, Sample Frequency: 32000 Hz], Mime Type: video/mp4",
			getTestFileMediaInfo("video-av1-aac.mp4").toString()
		);
		assertEquals(
			"Container: MP4, Size: 690235, Overall Bitrate: 952377, Duration: 0:00:05.798, Video Tracks: 1 [Video Id: 0, Title: ivf@GPAC0.7.2-DEV-rev654-gb6f7409ce-github_master, Codec: av1, Format Profile: main, Format Level: 2.0, Stream Order: 0, Duration: 0:00:05.798, Resolution: 480 x 270, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR)], Mime Type: video/mp4",
			getTestFileMediaInfo("video-av1.mp4").toString()
		);
		assertEquals(
			"Container: MKV, Size: 6291087, Overall Bitrate: 22468168, Duration: 0:00:02.240, Video Tracks: 1 [Video Id: 0, Default, Codec: vc1, Format Profile: advanced, Format Level: 3, Stream Order: 0, Duration: 0:00:02.240, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Scan Type: Interlaced, Scan Order: Top Field First, Frame Rate: 25.0, Frame Rate Mode: CFR (CFR)], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-vc1.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 8710128, Overall Bitrate: 7767364, Duration: 0:00:08.971, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h264, Format Profile: high, Format Level: 4.1, Stream Order: 0, Duration: 0:00:08.967, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Default, Language Code: eng, Codec: DTS-HD, Stream Order: 1, Bitrate: 0, Bits per Sample: 24, Channels: 8, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h264-dtshd.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 9513954, Overall Bitrate: 8484186, Duration: 0:00:08.971, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h264, Format Profile: high, Format Level: 4.1, Stream Order: 0, Duration: 0:00:08.967, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Default, Language Code: eng, Codec: DTS-HD, Stream Order: 1, Bitrate: 0, Bits per Sample: 24, Channels: 8, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h264-dtshd_x.mkv").toString()
		);
		assertEquals(
			"Container: MP4, Size: 1099408, Overall Bitrate: 188638, Duration: 0:00:46.625, Video Tracks: 1 [Video Id: 0, Codec: h264, Format Profile: main, Format Level: 3.1, Stream Order: 0, Duration: 0:00:46.625, Resolution: 800 x 600, Display Aspect Ratio: 4:3, Scan Type: Progressive, Frame Rate: 8.0, Frame Rate Mode: CFR (CFR), Reference Frame Count: 4], Audio Tracks: 1 [Audio Id: 0, Codec: HE-AAC, Stream Order: 1, Bitrate: 159992, Channels: 6, Sample Frequency: 44100 Hz], Mime Type: video/mp4",
			getTestFileMediaInfo("video-h264-heaac.mp4").toString()
		);
		assertEquals(
			"Container: MKV, Size: 6270615, Overall Bitrate: 8339970, Duration: 0:00:06.015, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h264, Format Profile: main, Format Level: 5.1, Stream Order: 0, Duration: 0:00:06.006, Resolution: 1280 x 544, Display Aspect Ratio: 2.35:1, Scan Type: Progressive, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Reference Frame Count: 1], Audio Tracks: 1 [Audio Id: 0, Default, Language Code: fre, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 1536000, Channels: 6, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h264-eac3.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 8925360, Overall Bitrate: 11868830, Duration: 0:00:06.016, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: main, Stream Order: 0, Duration: 0:00:06.006, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Frame Rate: 59.94, Frame Rate Mode: CFR (CFR), Matrix Coefficients: IPT-PQ-C2, Bit Depth: 10, HDR Format: Dolby Vision (dolbyvision)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 640000, Channels: 6, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_dolbyvision_p05.05-eac3_atmos.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 7799945, Overall Bitrate: 10372267, Duration: 0:00:06.016, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: main, Stream Order: 0, Duration: 0:00:06.006, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Frame Rate: 59.94, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: Dolby Vision / SMPTE ST 2086 (dolbyvision), HDR Format Compatibility: HDR10 / HDR10 (hdr10)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 640000, Channels: 6, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_dolbyvision_p08.05-eac3_atmos.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 2270734, Overall Bitrate: 6083681, Duration: 0:00:02.986, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: main, Stream Order: 0, Duration: 0:00:02.853, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 58.535, Frame Rate Mode: VFR (VFR), Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: SMPTE ST 2086, HDR Format Compatibility: HDR10 (hdr10)], Audio Tracks: 1 [Audio Id: 0, Default, Codec: AAC-LC, Stream Order: 1, Bitrate: 117969, Channels: 2, Sample Frequency: 48000 Hz, Video Delay: -67], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_hdr10-aac.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 8652028, Overall Bitrate: 61416348, File Title from Metadata: A Beautiful Planet (2016), Duration: 0:00:01.127, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: high, Stream Order: 0, Duration: 0:00:01.001, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: SMPTE ST 2094 App 4, HDR Format Compatibility: HDR10+ Profile A (hdr10+)], Audio Tracks: 1 [Audio Id: 0, Default, Title: DTS:X, Language Code: eng, Codec: DTS-HD, Stream Order: 1, Bitrate: 8543871, Bits per Sample: 24, Channels: 8, Sample Frequency: 48000 Hz, Video Delay: 134], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_hdr10+-dtshd_x_imax.mkv").toString()
		);
		assertEquals(
			"Container: MPEGTS, Size: 32636236, Overall Bitrate: 31110533, Duration: 0:00:08.392, Video Tracks: 1 [Video Id: 0, Codec: h265, Format Profile: main 10, Format Level: 5, Format Tier: main, Duration: 0:00:08.425, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Bit Depth: 10, HDR Format: Dolby Vision (dolbyvision), HDR Format Compatibility: SDR], Mime Type: video/vnd.dlna.mpeg-tts",
			getTestFileMediaInfo("video-h265_dolbyvision_p04.06.ts").toString()
		);
		assertEquals(
			"Container: MPEGTS, Size: 29792360, Overall Bitrate: 40020476, Duration: 0:00:05.955, Video Tracks: 1 [Video Id: 0, Codec: h265, Format Profile: main 10, Format Level: 6.1, Format Tier: main, Duration: 0:00:06.006, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Bit Depth: 10, HDR Format: Dolby Vision (dolbyvision)], Mime Type: video/vnd.dlna.mpeg-tts",
			getTestFileMediaInfo("video-h265_dolbyvision_p05.06.ts").toString()
		);
		assertEquals(
			"Container: MPEGTS, Size: 12851116, Overall Bitrate: 20212872, Duration: 0:00:05.086, Video Tracks: 1 [Video Id: 0, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: main, Duration: 0:00:05.116, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 60.0, Bit Depth: 10, HDR Format: Dolby Vision (dolbyvision)], Mime Type: video/vnd.dlna.mpeg-tts",
			getTestFileMediaInfo("video-h265_dolbyvision_p05.09.ts").toString()
		);
		assertEquals(
			"Container: MPEGTS, Size: 2448136, Overall Bitrate: 3926871, Duration: 0:00:04.987, Video Tracks: 1 [Video Id: 0, Language Code: eng, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: high, Duration: 0:00:05.005, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: Dolby Vision / SMPTE ST 2086 (dolbyvision), HDR Format Compatibility: Blu-ray / HDR10 (hdr10)], Mime Type: video/vnd.dlna.mpeg-tts",
			getTestFileMediaInfo("video-h265_dolbyvision_p07.06.ts").toString()
		);
		assertEquals(
			"Container: MPEGTS, Size: 16063660, Overall Bitrate: 28310726, Duration: 0:00:04.539, Video Tracks: 1 [Video Id: 0, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: high, Duration: 0:00:04.504, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: Dolby Vision (dolbyvision), HDR Format Compatibility: HLG (hlg)], Mime Type: video/vnd.dlna.mpeg-tts",
			getTestFileMediaInfo("video-h265_dolbyvision_p08.12.ts").toString()
		);
		assertEquals(
			"Container: MKV, Size: 19120996, Overall Bitrate: 14663340, Duration: 0:00:10.432, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main 10, Format Level: 5.1, Format Tier: main, Stream Order: 0, Duration: 0:00:10.427, Resolution: 3840 x 1608, Display Aspect Ratio: 2.39:1, Frame Rate: 23.976, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: Dolby Vision / SMPTE ST 2094 App 4 (dolbyvision), HDR Format Compatibility: HDR10 / HDR10+ Profile B (hdr10)], Audio Tracks: 1 [Audio Id: 0, Default, Title: DDP 7.1, Language Code: eng, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 1536000, Channels: 8, Sample Frequency: 48000 Hz], Image Width: 3840, Image Height: 1608, Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_dolbyvision_p08.06-eac3_dolby_surround_ex.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 11413502, Overall Bitrate: 6110012, Duration: 0:00:14.944, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main 10, Format Level: 5, Format Tier: main, Stream Order: 0, Duration: 0:00:14.920, Resolution: 3840 x 2160, Display Aspect Ratio: 16:9, Frame Rate: 25.0, Frame Rate Mode: CFR (CFR), Matrix Coefficients: BT.2020 non-constant, Bit Depth: 10, HDR Format: Dolby Vision / SMPTE ST 2086 (dolbyvision), HDR Format Compatibility: HDR10 / HDR10 (hdr10)], Audio Tracks: 1 [Audio Id: 0, Language Code: eng, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 768000, Channels: 6, Sample Frequency: 48000 Hz], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265_dolbyvision_p08.07-eac3_atmos.mkv").toString()
		);
		assertEquals(
			"Container: MKV, Size: 11242060, Overall Bitrate: 2296172, Duration: 0:00:39.168, Video Tracks: 1 [Video Id: 0, Default, Codec: h265, Format Profile: main 10, Format Level: 4, Format Tier: main, Stream Order: 0, Duration: 0:00:39.164, Resolution: 1920 x 1080, Display Aspect Ratio: 16:9, Frame Rate: 23.976, Frame Rate Mode: VFR (VFR), Bit Depth: 10], Audio Tracks: 1 [Audio Id: 0, Language Code: eng, Codec: Enhanced AC-3, Stream Order: 1, Bitrate: 640000, Channels: 6, Sample Frequency: 48000 Hz], Subtitle Tracks: 1 [Id: 0, Embedded, Default, lang: eng, type: PGS], Mime Type: video/x-matroska",
			getTestFileMediaInfo("video-h265-eac3-hdmv_pgs.mkv").toString()
		);
		assertEquals(
			"Container: MP4, Size: 23449234, Overall Bitrate: 2608913, Duration: 0:01:11.905, Video Tracks: 1 [Video Id: 0, Default, Language Code: eng, Codec: h264, Format Profile: main, Format Level: 4, Stream Order: 1, Duration: 0:01:11.905, Resolution: 1280 x 720, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 29.97, Frame Rate Mode: CFR (CFR), Reference Frame Count: 2], Audio Tracks: 1 [Audio Id: 0, Default, Codec: ac4, Stream Order: 0, Bitrate: 128000, Channels: 6, Sample Frequency: 48000 Hz], Mime Type: video/mp4",
			getTestFileMediaInfo("video-h264-6ch-ac4.mp4").toString()
		);

		assertEquals(
			"Container: AVI, Size: 572158, Overall Bitrate: 455767, Duration: 0:00:10.043, Video Tracks: 1 [Video Id: 0, Codec: mp4, Format Profile: advanced simple, Format Level: 1, Stream Order: 0, Duration: 0:00:10.043, Resolution: 480 x 272, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 29.97], Audio Tracks: 1 [Audio Id: 0, Codec: MP3, Stream Order: 1, Bitrate: 128000, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_advancedsimple_l1_qpel-mp3.avi").toString()
		);
		assertEquals(
			"Container: AVI, Size: 1282694, Overall Bitrate: 793255, Duration: 0:00:12.936, Video Tracks: 1 [Video Id: 0, Codec: divx, Format Profile: advanced simple, Format Level: 5, Stream Order: 0, Duration: 0:00:12.920, Resolution: 720 x 400, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 25.0], Audio Tracks: 1 [Audio Id: 0, Title: video-mpeg4-aac, Codec: MP3, Stream Order: 1, Bitrate: 128000, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_advancedsimple_l5_bvop2-mp3.avi").toString()
		);
		assertEquals(
			"Container: AVI, Size: 3319346, Overall Bitrate: 2205546, Duration: 0:00:12.040, Video Tracks: 1 [Video Id: 0, Codec: divx, Stream Order: 0, Duration: 0:00:12.040, Resolution: 704 x 304, Display Aspect Ratio: 2.35:1, Scan Type: Progressive, Frame Rate: 25.0], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_matrixmpeg.avi").toString()
		);
		assertEquals(
			"Container: AVI, Size: 1921894, Overall Bitrate: 486032, Duration: 0:00:31.634, Video Tracks: 1 [Video Id: 0, Codec: divx, Format Profile: advanced simple, Format Level: 1, Stream Order: 0, Duration: 0:00:31.532, Resolution: 720 x 480, Display Aspect Ratio: 16:9, Pixel Aspect Ratio: 1.185, Scan Type: Progressive, Frame Rate: 29.97], Audio Tracks: 1 [Audio Id: 0, Codec: MP3, Stream Order: 1, Bitrate: 128000, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_simple_l1_bvop3-mp3.avi").toString()
		);
		assertEquals(
			"Container: AVI, Size: 6089516, Overall Bitrate: 3607533, Duration: 0:00:13.504, Video Tracks: 1 [Video Id: 0, Codec: divx, Format Profile: simple, Format Level: 3, Stream Order: 0, Duration: 0:00:13.013, Resolution: 640 x 368, Display Aspect Ratio: 16:9, Scan Type: Progressive, Frame Rate: 23.976, Muxing Mode: Packed bitstream], Audio Tracks: 1 [Audio Id: 0, Codec: AC3, Stream Order: 1, Bitrate: 192000, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_simple_l3_bvop4_packedbitstream-ac3.avi").toString()
		);
		assertEquals(
			"Container: AVI, Size: 728924, Overall Bitrate: 580816, Duration: 0:00:10.040, Video Tracks: 1 [Video Id: 0, Codec: divx, Format Profile: advanced simple, Format Level: 3, Stream Order: 0, Duration: 0:00:10.040, Resolution: 512 x 384, Display Aspect Ratio: 4:3, Scan Type: Progressive, Frame Rate: 25.0], Audio Tracks: 1 [Audio Id: 0, Codec: MP3, Stream Order: 1, Bitrate: 128000, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: video/avi",
			getTestFileMediaInfo("video-xvid_simple_l3_bvop1_gmc2-mp3.avi").toString()
		);

		//audio
		assertEquals(
			"Container: WAV, Size: 1073218, Overall Bitrate: 256062, Duration: 0:00:33.530, Audio Tracks: 1 [Audio Id: 0, Codec: LPCM, Bitrate: 256000, Channels: 2, Sample Frequency: 8000 Hz], Artist: Kevin MacLeod, Album: YouTube Audio Library, Track Name: Impact Moderato, Genre: Cinematic, Mime Type: audio/wav",
			getTestFileMediaInfo("audio-lpcm.wav").toString()
		);
		assertEquals(
			"Container: OGA, Size: 1089524, Overall Bitrate: 117233, Duration: 0:01:14.349, Audio Tracks: 1 [Audio Id: 0, Codec: Vorbis, Optional Id: 24942, Bitrate: 120000, Channels: 2, Sample Frequency: 32000 Hz], Artist: Kevin MacLeod, Album: YouTube Audio Library, Track Name: Impact Moderato, Genre: Cinematic, Mime Type: audio/ogg",
			getTestFileMediaInfo("audio-vorbis.oga").toString()
		);
		assertEquals(
			"Container: MP3, Size: 764176, Overall Bitrate: 224000, Duration: 0:00:27.252, Audio Tracks: 1 [Audio Id: 0, Codec: MP3, Bitrate: 224000, Channels: 2, Sample Frequency: 32000 Hz], Artist: Kevin MacLeod, Album: YouTube Audio Library, Track Name: Impact Moderato, Genre: Cinematic, Mime Type: audio/mpeg",
			getTestFileMediaInfo("audio-mp3.mp3").toString()
		);
		assertEquals(
			"Container: MP3, Size: 107290, Overall Bitrate: 205366, Duration: 0:00:03.996, Audio Tracks: 1 [Audio Id: 0, Codec: MP3, Bitrate: 205366, Channels: 2, Sample Frequency: 44100 Hz], Artist: Test Performer1/Performer2, Composer: Test Composer1/Composer2, Conductor: Test Conductor, Album: Test Album, Album Artist: Test AlbumPerformer, Track Name: Test Title, Year: 2023, Track: 12, Genre: Rock & Roll, Mime Type: audio/mpeg",
			getTestFileMediaInfo("audio-mp3-infos.mp3").toString()
		);
		assertEquals(
			"Container: FLAC, Size: 3208022, Overall Bitrate: 1231959, Duration: 0:00:20.832, Audio Tracks: 1 [Audio Id: 0, Codec: FLAC, Bitrate: 1231916, Bits per Sample: 24, Channels: 2, Sample Frequency: 48000 Hz], Mime Type: audio/x-flac",
			getTestFileMediaInfo("audio-flac24.flac").toString()
		);
		assertEquals(
			"Container: RA, Size: 2973067, Overall Bitrate: 192000, Duration: 0:02:02.113, Audio Tracks: 1 [Audio Id: 0, Codec: AC3, Bitrate: 192000, Channels: 2, Sample Frequency: 44100 Hz], Mime Type: audio/vnd.rn-realaudio",
			getTestFileMediaInfo("audio-realmedia.ra").toString()
		);

		//should fallback to MetadataExtractorParser for image
		assertEquals(
			MetadataExtractorParser.PARSER_NAME,
			getTestFileMediaInfo("image-gif.gif").getMediaParser()
		);

	}

}
