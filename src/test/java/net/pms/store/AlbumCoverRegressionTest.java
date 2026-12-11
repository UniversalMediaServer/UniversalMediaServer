package net.pms.store;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AlbumCoverRegressionTest {
	@TempDir
	Path directory;

	@Test
	void configuredOrderCanPrecedeFolder() throws Exception {
		Files.createFile(directory.resolve("folder.jpg"));
		File cover = Files.createFile(directory.resolve("cover.jpg")).toFile();
		assertEquals(cover, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover", "folder")));
	}

	@Test
	void exactFilenamesSelectAnExtension() throws Exception {
		Files.createFile(directory.resolve("cover.jpg"));
		File preferred = Files.createFile(directory.resolve("COVER.PNG")).toFile();
		assertEquals(preferred, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover.png", "cover.jpg")));
	}

	@Test
	void uppercaseExtensionsAreRecognizedAsMetadata() throws Exception {
		File cover = Files.createFile(directory.resolve("CoVeR.JPG")).toFile();
		assertTrue(SystemFilesHelper.isFolderThumbnail(cover, true, List.of("cover")));
	}

	@Test
	void legacyDefaultIsCaseInsensitiveAndIgnoresDirectories() throws Exception {
		Files.createDirectory(directory.resolve("folder.jpg"));
		File cover = Files.createFile(directory.resolve("FOLDER.PNG")).toFile();
		assertEquals(cover, SystemFilesHelper.getFolderThumbnail(directory.toFile()));
	}

	@Test
	void equalRanksHaveStableFilenameOrder() throws Exception {
		Files.createFile(directory.resolve("folder.png"));
		File first = Files.createFile(directory.resolve("folder.jpg")).toFile();
		assertEquals(first, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("front")));
	}

	@Test
	void priorityDoesNotDependOnLocaleOrInputCase() {
		Locale previous = Locale.getDefault();
		try {
			Locale.setDefault(Locale.forLanguageTag("tr-TR"));
			assertEquals(0, SystemFilesHelper.getFolderThumbnailPriority("FRONT.JPG", List.of("FRONT")));
		} finally {
			Locale.setDefault(previous);
		}
	}

	@Test
	void allSupportedExtensionsUseTheSameRecognitionRules() throws Exception {
		for (String extension : List.of("jpg", "jpeg", "png", "gif", "bmp", "webp")) {
			File cover = Files.createFile(directory.resolve("Cover." + extension.toUpperCase(Locale.ROOT))).toFile();
			assertTrue(SystemFilesHelper.isPotentialThumbnail(cover));
			assertTrue(SystemFilesHelper.isFolderThumbnail(cover, true, List.of("cover")));
			assertEquals(cover, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover")));
			Files.delete(cover.toPath());
		}
	}

	@Test
	void exactNamesDoNotReserveOtherExtensionsOrPrefixes() throws Exception {
		for (String name : List.of("cover.png", "cover.jpg.bak", "cover.extra.jpg", "hardcover.jpg", "cover.flac")) {
			File file = Files.createFile(directory.resolve(name)).toFile();
			assertFalse(SystemFilesHelper.isFolderThumbnail(file, true, List.of("cover.jpg")), name);
		}
		assertNull(SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover.jpg")));
	}

	@Test
	void legacyNamesRemainFallbacksWhenNoConfiguredImageExists() throws Exception {
		File album = Files.createFile(directory.resolve("AlbumArtSmall.PNG")).toFile();
		File folder = Files.createFile(directory.resolve("folder.preview.JPEG")).toFile();
		assertEquals(folder, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover")));
		Files.delete(folder.toPath());
		assertEquals(album, SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover")));
		assertNull(SystemFilesHelper.getFolderThumbnail((File) null, List.of()));
	}

	@Test
	void pathBreaksEqualNameTiesAcrossPhysicalDirectories() throws Exception {
		Path a = Files.createDirectory(directory.resolve("a"));
		Path b = Files.createDirectory(directory.resolve("b"));
		File first = Files.createFile(a.resolve("cover.jpg")).toFile();
		File second = Files.createFile(b.resolve("cover.jpg")).toFile();
		assertEquals(List.of(first, second), SystemFilesHelper.getFolderThumbnails(List.of(second, first), List.of("cover")));
	}

	@Test
	void symlinkCandidatesWorkAndBrokenLinksAreIgnored() throws Exception {
		org.junit.jupiter.api.Assumptions.assumeTrue(directory.getFileSystem().supportedFileAttributeViews().contains("posix"));
		Path actual = Files.writeString(directory.resolve("image.bin"), "image");
		Path link = directory.resolve("Cover.JPG");
		Files.createSymbolicLink(link, actual.getFileName());
		assertEquals(link.toFile(), SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover")));
		Files.delete(actual);
		assertNull(SystemFilesHelper.getFolderThumbnail(directory.toFile(), List.of("cover")));
	}

}
