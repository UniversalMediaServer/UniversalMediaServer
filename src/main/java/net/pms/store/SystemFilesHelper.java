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
package net.pms.store;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.pms.dlna.DLNAThumbnail;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.image.ImageFormat;
import net.pms.util.FileUtil;

public class SystemFilesHelper {

	private static final Logger LOGGER = LoggerFactory.getLogger(SystemFilesHelper.class);

	/**
	 * An array of {@link String}s that defines the lower-case representation of
	 * the file extensions that are eligible for evaluation as file or folder
	 * thumbnails.
	 */
	public static final Set<String> THUMBNAIL_EXTENSIONS = Set.of("webp", "png", "jpeg", "jpg", "bmp", "gif");

	/**
	 * An array of {@link String}s that defines the file extensions that are
	 * never media so we should not attempt to parse.
	 */
	public static final Set<String> EXTENSIONS_DENYLIST = Set.of("!qB", "!ut", "1", "dmg", "exe");

	/**
	 * This class is not meant to be instantiated.
	 */
	private SystemFilesHelper() {
	}

	/** Uses the legacy folder.* and albumart names. */
	public static File getFolderThumbnail(File folder) {
		return getFolderThumbnail(folder, List.of());
	}

	/** Configured names first, followed by the legacy folder.* and albumart names. */
	public static File getFolderThumbnail(File folder, List<String> names) {
		List<File> candidates = getFolderThumbnails(folder, names);
		return candidates.isEmpty() ? null : candidates.getFirst();
	}

	/** All readable candidates, ordered independently of filesystem enumeration. */
	public static List<File> getFolderThumbnails(File folder, List<String> names) {
		return getFolderThumbnails(listFiles(folder), names);
	}

	/** Also used for virtual folders that combine several physical directories. */
	public static List<File> getFolderThumbnails(Collection<File> files, List<String> names) {
		return files.stream().filter(file -> file.isFile() && file.canRead())
			.filter(file -> isFolderThumbnail(file, true, names)).distinct()
			.sorted(Comparator.comparingInt((File file) -> getFolderThumbnailPriority(file.getName(), names))
				.thenComparing(file -> file.getName().toLowerCase(Locale.ROOT))
				.thenComparing(File::getName).thenComparing(File::getAbsolutePath)).toList();
	}

	private static List<File> listFiles(File folder) {
		List<File> files = new ArrayList<>();
		if (folder != null && folder.isDirectory()) {
			try (DirectoryStream<Path> entries = Files.newDirectoryStream(folder.toPath())) {
				for (Path entry : entries) {
					files.add(entry.toFile());
				}
			} catch (IOException | DirectoryIteratorException e) {
				LOGGER.debug("Could not read thumbnail directory {}: {}", folder, e.getMessage());
			}
		}
		return files;
	}

	/** A corrupt or deleted candidate must not prevent trying the next cover. */
	public static DLNAThumbnailInputStream openThumbnail(Collection<File> candidates) {
		for (File candidate : candidates) {
			try {
				DLNAThumbnailInputStream thumbnail = ThumbnailStore.getThumbnailInputStreamForFile(candidate);
				if (thumbnail != null) {
					return thumbnail;
				}
			} catch (IOException e) {
				LOGGER.debug("Could not read thumbnail {}: {}", candidate, e.getMessage());
			}
		}
		return null;
	}

	/**
	 * Names may be basenames (cover) or exact image filenames (cover.jpg).
	 * Basenames from existing v16 configurations remain supported. The first
	 * matching entry wins; legacy names are retained as fallbacks.
	 */
	public static int getFolderThumbnailPriority(String fileName, List<String> names) {
		if (fileName == null) {
			return -1;
		}
		String lower = fileName.toLowerCase(Locale.ROOT);
		int dot = lower.lastIndexOf('.');
		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i).toLowerCase(Locale.ROOT);
			boolean matches = isPotentialThumbnail(name) ? lower.equals(name) :
				dot == name.length() && lower.startsWith(name);
			if (matches) {
				return i;
			}
		}
		if (lower.startsWith("folder.")) {
			return names.size();
		}
		return lower.contains("albumart") ? names.size() + 1 : -1;
	}

	/** Finds a named image, retaining the legacy albumart fallback. */
	public static File getFolderThumbnail(File folder, String thumbFilename) {
		List<File> files = listFiles(folder).stream()
			.filter(file -> isPotentialThumbnail(file) && file.canRead())
			.filter(file -> file.getName().toLowerCase(Locale.ROOT).startsWith(
				Paths.get(thumbFilename).getFileName().toString().toLowerCase(Locale.ROOT) + ".") ||
				file.getName().toLowerCase(Locale.ROOT).contains("albumart"))
			.sorted(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(File::getName)).toList();
		return files.isEmpty() ? null : files.getFirst();
	}

	/** Finds an image with the exact basename of a resource. */
	public static File getNamedThumbnail(File folder, String thumbFilename) {
		String prefix = thumbFilename.toLowerCase(Locale.ROOT) + ".";
		return listFiles(folder).stream().filter(SystemFilesHelper::isPotentialThumbnail)
			.filter(File::canRead).filter(file -> file.getName().toLowerCase(Locale.ROOT).startsWith(prefix) &&
				file.getName().lastIndexOf('.') == prefix.length() - 1)
			.sorted(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(File::getName)).findFirst().orElse(null);
	}

	/**
	 * Stores a picture as thumbnail
	 */
	public static File storeThumbnail(File folder, String baseName, DLNAThumbnail thumbnail) throws IOException {
		if (folder == null || StringUtils.isBlank(baseName) || thumbnail == null) {
			return null;
		}
		String extension = thumbnailExtension(thumbnail.getFormat());
		if (extension == null) {
			LOGGER.debug("not storing a cover in {} : {} is no thumbnail format", folder, thumbnail.getFormat());
			return null;
		}
		File cover = new File(folder, baseName + "." + extension);
		Files.write(cover.toPath(), thumbnail.getBytes(false));
		File[] siblings = folder.listFiles();
		if (siblings != null) {
			for (File sibling : siblings) {
				if (sibling.isFile() && isThumbnailOf(sibling.getName(), baseName) &&
						!Files.isSameFile(sibling.toPath(), cover.toPath())) {
					if (!sibling.delete()) {
						LOGGER.warn("cannot remove the previous cover {}", sibling);
					}
				}
			}
		}
		LOGGER.debug("stored a cover as {}", cover);
		return cover;
	}

	/**
	 * Whether the file is a thumbnail spelling of baseName
	 */
	private static boolean isThumbnailOf(String fileName, String baseName) {
		String prefix = baseName + ".";
		if (!fileName.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) {
			return false;
		}
		String extension = fileName.substring(prefix.length());
		return THUMBNAIL_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT));
	}

	/**
	 * The extension a picture of this format may be stored under, or null when no name we could give
	 * it would be recognised as a thumbnail.
	 */
	private static String thumbnailExtension(ImageFormat format) {
		if (format == null) {
			return null;
		}
		return switch (format) {
			case JPEG -> "jpg";
			case PNG -> "png";
			case GIF -> "gif";
			case BMP -> "bmp";
			case WEBP -> "webp";
			default -> null;
		};
	}

	/**
	 * Returns whether or not the specified {@link File} is considered a "folder
	 * thumbnail" by naming convention.
	 *
	 * @param file the {@link File} to evaluate.
	 * @param evaluateExtension if {@code true} the file extension will also be
	 *            evaluated in addition to the file name, if {@code false} only
	 *            the file name will be evaluated.
	 * @return {@code true} if {@code file} name matches the naming convention
	 *         for folder thumbnails, {@code false} otherwise.
	 */
	public static boolean isFolderThumbnail(File file, boolean evaluateExtension) {
		return isFolderThumbnail(file, evaluateExtension, List.of());
	}

	/**
	 * Tests whether a file uses a name reserved for folder cover art.
	 */
	public static boolean isFolderThumbnail(File file, boolean evaluateExtension, List<String> additionalNames) {
		if (file == null || !file.isFile()) {
			return false;
		}

		String fileName = file.getName();
		if (StringUtils.isBlank(fileName)) {
			return false;
		}
		if (evaluateExtension) {
			return isPotentialThumbnail(fileName) && getFolderThumbnailPriority(fileName, additionalNames) >= 0;
		}
		// Used before writing playlist art: another extension of this basename
		// could overwrite or delete an image reserved for the folder.
		String basename = FileUtil.getFileNameWithoutExtension(fileName);
		return THUMBNAIL_EXTENSIONS.stream().anyMatch(extension ->
			getFolderThumbnailPriority(basename + "." + extension, additionalNames) >= 0);
	}

	/**
	 * Returns the potential thumbnail resources for the specified audio or
	 * video file as a {@link Set} of {@link File}s.
	 *
	 * @param audioVideoFile the {@link File} for which to enumerate potential
	 *            thumbnail files.
	 * @param existingOnly if {@code true}, files will only be added to the
	 *            returned {@link Set} if they {@link File#exists()}.
	 * @return The {@link Set} of {@link File}s.
	 */
	public static Set<File> getPotentialFileThumbnails(File audioVideoFile, boolean existingOnly) {
		File file;
		Set<File> potentialMatches = new LinkedHashSet<>();
		if (existingOnly) {
			listFiles(audioVideoFile.getAbsoluteFile().getParentFile()).stream()
				.filter(SystemFilesHelper::isPotentialThumbnail).filter(File::canRead)
				.filter(candidate -> isFileThumbnail(candidate, audioVideoFile))
				.sorted(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
					.thenComparing(File::getName)).forEach(potentialMatches::add);
			return potentialMatches;
		}
		for (String extension : THUMBNAIL_EXTENSIONS.stream().sorted().toList()) {
			file = FileUtil.replaceExtension(audioVideoFile, extension, false, true);
			if (!existingOnly || file.exists()) {
				potentialMatches.add(file);
			}
			file = new File(audioVideoFile.toString() + ".cover." + extension);
			if (!existingOnly || file.exists()) {
				potentialMatches.add(file);
			}
		}
		return potentialMatches;
	}

	private static boolean isFileThumbnail(File image, File media) {
		String imageName = image.getName().toLowerCase(Locale.ROOT);
		String mediaName = media.getName().toLowerCase(Locale.ROOT);
		String base = FileUtil.getFileNameWithoutExtension(mediaName);
		String imageBase = FileUtil.getFileNameWithoutExtension(imageName);
		return imageBase.equals(base) || imageBase.equals(mediaName + ".cover");
	}

	/**
	 * Returns whether or not the specified {@link File} has an extension that
	 * makes it a possible thumbnail file that should be considered a thumbnail
	 * resource belonging to another file or folder.
	 *
	 * @param file the {@link File} to evaluate.
	 * @return {@code true} if {@code file} has one of the predefined
	 *         {@link VirtualFile#THUMBNAIL_EXTENSIONS} extensions,
	 *         {@code false} otherwise.
	 */
	public static boolean isPotentialThumbnail(File file) {
		return file != null && file.isFile() && isPotentialThumbnail(file.getName());
	}

	/**
	 * Returns whether or not {@code fileName} has an extension that makes it a
	 * possible thumbnail file that should be considered a thumbnail resource
	 * belonging to another file or folder.
	 *
	 * @param fileName the file name to evaluate.
	 * @return {@code true} if {@code fileName} has one of the predefined
	 *         {@link VirtualFile#THUMBNAIL_EXTENSIONS} extensions,
	 *         {@code false} otherwise.
	 */
	public static boolean isPotentialThumbnail(String fileName) {
		String extension = FileUtil.getExtension(fileName);
		return extension != null && THUMBNAIL_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT));
	}

	/**
	 * Returns whether {@code fileName} has an extension that is not on our list
	 * of extensions that can't be media files.
	 *
	 * @param fileName the file name to evaluate.
	 * @return {@code true} if {@code fileName} has not the one of the
	 *         predefined {@link VirtualFile#EXTENSIONS_DENYLIST} extensions,
	 *         {@code false} otherwise.
	 */
	public static boolean isPotentialMediaFile(String fileName) {
		String ext = FileUtil.getExtension(fileName);
		if (ext == null) {
			return false;
		}
		return !EXTENSIONS_DENYLIST.contains(ext);
	}

}
