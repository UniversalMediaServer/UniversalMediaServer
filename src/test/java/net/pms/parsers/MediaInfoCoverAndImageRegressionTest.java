/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 */
package net.pms.parsers;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import net.pms.PMS;
import net.pms.database.MediaDatabase;
import net.pms.formats.Format;
import net.pms.media.MediaInfo;
import net.pms.parsers.mediainfo.MediaInfoHelper;
import net.pms.parsers.mediainfo.StreamKind;
import net.pms.renderers.Renderer;
import net.pms.store.ThumbnailSource;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import static org.junit.jupiter.api.Assertions.*;

class MediaInfoCoverAndImageRegressionTest {

	@BeforeAll
	static void configure() {
		ParserTest.setUpClass();
		MediaDatabase.init();
	}

	private static String cover(String filename) throws Exception {
		return Base64.getEncoder().encodeToString(Files.readAllBytes(ParserTest.getTestFile(filename).toPath()));
	}

	private static MediaInfo parseWithCover(String filename, int type, String cover, boolean imageStream) {
		MediaInfoHelper helper = new MediaInfoHelper(false) {
			@Override
			public String get(StreamKind kind, int stream, String field) {
				return kind == StreamKind.GENERAL && "Cover_Data".equals(field) ? cover : super.get(kind, stream, field);
			}

			@Override
			public Long getLong(StreamKind kind, int stream, String field) {
				if (imageStream && kind == StreamKind.IMAGE && "StreamCount".equals(field)) {
					return 1L;
				}
				return super.getLong(kind, stream, field);
			}
		};
		assertTrue(helper.isValid(), String.valueOf(helper.getLoadingError()));
		helper.option("Internet", "No");
		helper.option("Complete", "1");
		helper.option("Language", "en");
		helper.option("File_TestContinuousFileNames", "0");
		helper.option("ReadByHuman", "0");
		helper.option("Cover_Data", "base64");
		helper.option("File_HighestFormat", "0");
		MediaInfo media = new MediaInfo();
		MediaInfoParser.parse(media, ParserTest.getTestFile(filename), type, () -> helper);
		assertTrue(media.isMediaParsed());
		assertFalse(media.isParsing());
		assertFalse(helper.isValid(), "Native handle must be closed");
		return media;
	}

	@Test
	void multipleCoversUseOnlyFirstEntry() throws Exception {
		String jpeg = cover("image-jpeg.jpg");
		String png = cover("image-png.png");
		for (String[] entries : new String[][] {{jpeg, png}, {png, jpeg}}) {
			MediaInfo expected = parseWithCover("audio-mp3-infos.mp3", Format.AUDIO, entries[0], false);
			MediaInfo actual = parseWithCover("audio-mp3-infos.mp3", Format.AUDIO, entries[0] + " / " + entries[1], false);
			assertNotNull(expected.getThumbnail());
			assertNotNull(actual.getThumbnail());
			assertEquals(ThumbnailSource.EMBEDDED, actual.getThumbnailSource());
			assertArrayEquals(expected.getThumbnail().getBytes(false), actual.getThumbnail().getBytes(false));
			assertEquals(expected.toString(), actual.toString());
		}
	}

	@Test
	void invalidOrEmptyFirstCoverDoesNotFallBackToSecond() throws Exception {
		String valid = cover("image-jpeg.jpg");
		MediaInfo expected = parseWithCover("audio-mp3-infos.mp3", Format.AUDIO, "", false);
		for (String first : new String[] {"!invalid!", "", "  "}) {
			MediaInfo actual = parseWithCover("audio-mp3-infos.mp3", Format.AUDIO, first + " / " + valid, false);
			assertNull(actual.getThumbnailId());
			assertEquals(expected.toString(), actual.toString());
		}
	}

	@Test
	void videoWithoutAudioAndWithCoverDoesNotUseImageParser() throws Exception {
		String jpeg = cover("image-jpeg.jpg");
		// Keep the real native video stream; inject only the embedded-image fields.
		MediaInfo expected = parseWithCover("video-av1.mp4", Format.VIDEO, jpeg, true);
		assertEquals(0, expected.getAudioTrackCount());
		assertTrue(expected.getVideoTrackCount() > 0);
		Logger logger = (Logger) LoggerFactory.getLogger(MediaInfoParser.class);
		Level previous = logger.getLevel();
		ListAppender<ILoggingEvent> events = new ListAppender<>();
		events.start();
		logger.addAppender(events);
		logger.setLevel(Level.DEBUG);
		try {
			for (int type : new int[] {Format.UNKNOWN, Format.UNSET}) {
				MediaInfo actual = parseWithCover("video-av1.mp4", type, jpeg, true);
				assertEquals(1, actual.getImageCount());
				assertTrue(actual.isVideo());
				assertNull(actual.getImageInfo());
				assertEquals(MediaInfoParser.PARSER_NAME, actual.getMediaParser());
				assertNotNull(actual.getThumbnail());
				assertEquals(expected.toString(), actual.toString());
				assertFalse(events.list.stream().anyMatch(event -> event.getFormattedMessage().contains("Error parsing image")));
			}
		} finally {
			logger.detachAppender(events);
			logger.setLevel(previous);
			events.stop();
		}
	}

	@Test
	void unknownJpegExtensionGeneratesThumbnailThroughRealFile(@TempDir Path tempDir) throws Exception {
		assertUnknownExtensionThumbnail("image-jpeg.jpg", tempDir);
	}

	@Test
	void unknownPngExtensionGeneratesThumbnailThroughRealFile(@TempDir Path tempDir) throws Exception {
		assertUnknownExtensionThumbnail("image-png.png", tempDir);
	}

	@Test
	void unknownThumbnailTypeDoesNotTreatEmbeddedImagesAsStandalone() {
		var input = new net.pms.util.InputFile();
		input.setFile(ParserTest.getTestFile("image-jpeg.jpg"));
		MediaInfo audio = new MediaInfo();
		audio.setImageCount(1);
		audio.addAudioTrack(new net.pms.media.audio.MediaAudio());
		MediaInfo video = new MediaInfo();
		video.setImageCount(1);
		video.addVideoTrack(new net.pms.media.video.MediaVideo());
		for (int type : new int[] {Format.UNKNOWN, Format.UNSET}) {
			// Use a valid image file so an incorrect image dispatch would produce a thumbnail.
			assertNull(Parser.getThumbnail(audio, input, null, type, null));
			assertNull(Parser.getThumbnail(video, input, null, type, null));
			assertNull(Parser.getThumbnail(new MediaInfo(), input, null, type, null));
			assertNull(Parser.getThumbnail(null, input, null, type, null));
		}
	}

	private static void assertUnknownExtensionThumbnail(String filename, Path tempDir) throws Exception {
		File file = Files.copy(ParserTest.getTestFile(filename).toPath(), tempDir.resolve(filename + ".unknown")).toFile();
		PMS.getConfiguration().setThumbnailGenerationEnabled(true);
		Renderer renderer = new Renderer((String) null) {
			@Override
			public boolean isThumbnails() {
				return true;
			}
		};
		RealFile knownItem = new RealFile(renderer, ParserTest.getTestFile(filename));
		knownItem.resolveFormat();
		MediaInfo knownMedia = new MediaInfo();
		MediaInfoParser.parse(knownMedia, knownItem.getFile(), knownItem.getType());
		knownItem.setMediaInfo(knownMedia);
		knownItem.checkThumbnail();
		assertNotNull(knownMedia.getThumbnail(), "Control: the same image with its known extension gets a thumbnail");
		RealFile item = new RealFile(renderer, file);
		item.resolveFormat();
		assertEquals(Format.UNKNOWN, item.getType());
		MediaInfo media = new MediaInfo();
		MediaInfoParser.parse(media, file, item.getType());
		assertTrue(media.isImage());
		assertNotNull(media.getImageInfo());
		item.setMediaInfo(media);
		item.resolveFormat();
		// Exercise the production thumbnail caller, without supplying Format.IMAGE.
		item.checkThumbnail();
		assertNotNull(media.getThumbnail(), "A detected image must get a thumbnail even with an unknown extension");
		assertEquals(256, media.getThumbnail().getWidth());
		assertEquals(256, media.getThumbnail().getHeight());
	}
}
