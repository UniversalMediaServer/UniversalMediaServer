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

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.pms.dlna.DLNAThumbnail;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.image.ImageFormat;
import net.pms.image.ImageIOTools;
import net.pms.util.FileUtil;

public class SystemFilesHelper {

	private static final Logger LOGGER = LoggerFactory.getLogger(SystemFilesHelper.class);
	private static final String FOLDER_COVER_ASSIGNMENT = ".ums-folder-cover";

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

	/**
	 * Uses the legacy folder.* and albumart names.
	 */
	public static File getFolderThumbnail(File folder) {
		return getFolderThumbnail(folder, List.of());
	}

	/**
	 * Configured names first, followed by legacy names.
	 */
	public static File getFolderThumbnail(File folder, List<String> names) {
		List<File> candidates = getFolderThumbnails(folder, names);
		return candidates.isEmpty() ? null : candidates.getFirst();
	}

	/**
	 * All readable candidates, ordered independently of filesystem enumeration.
	 */
	public static List<File> getFolderThumbnails(File folder, List<String> names) {
		return getFolderThumbnails(listFiles(folder), names);
	}

	/**
	 * Also used for virtual folders that combine several physical directories.
	 */
	public static List<File> getFolderThumbnails(Collection<File> files, List<String> names) {
		Map<File, String> assignedNames = new HashMap<>();
		for (File file : files) {
			if (FOLDER_COVER_ASSIGNMENT.equals(file.getName())) {
				File parent = file.getAbsoluteFile().getParentFile();
				assignedNames.computeIfAbsent(parent, SystemFilesHelper::getAssignedFolderCover);
			}
		}
		return files.stream().filter(file -> isPotentialThumbnail(file.getName()))
			.filter(file -> getFolderThumbnailPriority(file.getName(), names) >= 0 || isAssignedFolderCover(file, assignedNames))
			.filter(file -> file.isFile() && file.canRead()).distinct()
			.sorted(Comparator.comparing((File file) -> !isAssignedFolderCover(file, assignedNames))
				.thenComparing(folderCoverOrder(names))).toList();
	}

	private static Comparator<File> folderCoverOrder(List<String> names) {
		return Comparator.comparingInt((File file) -> getFolderThumbnailPriority(file.getName(), names))
			.thenComparing(file -> file.getName().toLowerCase(Locale.ROOT))
			.thenComparing(File::getName).thenComparing(File::getAbsolutePath);
	}

	private static boolean isAssignedFolderCover(File file, Map<File, String> assignedNames) {
		return !assignedNames.isEmpty() && file.getName().equals(assignedNames.get(file.getAbsoluteFile().getParentFile()));
	}

	private static String getAssignedFolderCover(File folder) {
		if (folder == null) {
			return null;
		}
		Path assignment = new File(folder, FOLDER_COVER_ASSIGNMENT).toPath();
		try {
			if (Files.isRegularFile(assignment, LinkOption.NOFOLLOW_LINKS) && Files.size(assignment) <= 1024) {
				String name = Files.readString(assignment);
				if (name.indexOf('/') < 0 && name.indexOf('\\') < 0 && isPotentialThumbnail(name)) {
					return name;
				}
			}
		} catch (IOException e) {
			LOGGER.debug("Could not read the assigned cover in {}: {}", folder, e.getMessage());
		}
		return null;
	}

	static List<File> listFiles(File folder) {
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

	/**
	 * A corrupt or deleted candidate must not prevent trying the next cover.
	 */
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
	 * The first matching configured entry wins, followed by legacy names.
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

	/**
	 * Finds a named image, retaining the legacy albumart fallback.
	 */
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

	/**
	 * Finds resource artwork with the exact basename, excluding folder artwork.
	 */
	public static List<File> getNamedThumbnails(File folder, String thumbFilename, List<String> folderThumbnailNames) {
		String assigned = getAssignedFolderCover(folder);
		return listFiles(folder).stream().filter(file -> isThumbnailOf(file.getName(), thumbFilename))
			.filter(file -> getFolderThumbnailPriority(file.getName(), folderThumbnailNames) < 0 && !file.getName().equals(assigned))
			.filter(file -> file.isFile() && file.canRead())
			.sorted(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(File::getName)).toList();
	}

	/**
	 * Saves the uploaded artwork as-is and replaces the previously displayed image.
	 */
	public static synchronized File storeFolderThumbnail(File folder, byte[] artwork, List<String> names) throws IOException {
		if (folder == null || artwork == null) {
			return null;
		}
		String extension = thumbnailExtension(ImageIOTools.read(new ByteArrayInputStream(artwork)).imageFormat);
		if (extension == null) {
			throw new IOException("Unsupported folder artwork format");
		}
		List<File> covers = getFolderThumbnails(folder, names);
		if (covers.isEmpty()) {
			File cover = new File(folder, "folder." + extension);
			Files.write(cover.toPath(), artwork, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
			ThumbnailStore.invalidateFileThumbnail(cover);
			return cover;
		}

		File cover = covers.getFirst();
		for (File candidate : covers) {
			try (DLNAThumbnailInputStream existing = openThumbnail(List.of(candidate))) {
				if (existing != null) {
					cover = candidate;
					break;
				}
			}
		}
		Path previous = cover.toPath().toAbsolutePath();
		if (!Files.isWritable(previous)) {
			throw new IOException("Folder artwork is not writable: " + cover.getName());
		}
		String oldExtension = FileUtil.getExtension(cover.getName()).toLowerCase(Locale.ROOT);
		if (extension.equals(oldExtension) || ("jpg".equals(extension) && "jpeg".equals(oldExtension))) {
			writeArtworkFile(previous, previous, artwork, true);
			ThumbnailStore.invalidateFileThumbnail(cover);
			return cover;
		}
		File newCover = new File(folder, FileUtil.getFileNameWithoutExtension(cover.getName()) + "." + extension);
		String previousAssignment = getAssignedFolderCover(folder);
		boolean needsAssignment = previousAssignment != null || getFolderThumbnailPriority(newCover.getName(), names) < 0;
		Comparator<File> coverOrder = folderCoverOrder(names);
		for (File other : covers) {
			if (!other.equals(cover) && coverOrder.compare(other, newCover) < 0) {
				needsAssignment = true;
				break;
			}
		}
		Path assignment = new File(folder, FOLDER_COVER_ASSIGNMENT).toPath();
		if (needsAssignment && previousAssignment == null && Files.exists(assignment, LinkOption.NOFOLLOW_LINKS)) {
			throw new IOException("Invalid folder artwork assignment in " + folder.getName());
		}

		Path destination = newCover.toPath().toAbsolutePath();
		writeArtworkFile(destination, previous, artwork, false);
		boolean assignmentWritten = false;
		try {
			if (needsAssignment) {
				writeArtworkFile(assignment.toAbsolutePath(), null,
					newCover.getName().getBytes(StandardCharsets.UTF_8), previousAssignment != null);
				assignmentWritten = true;
			}
			Files.delete(previous);
		} catch (IOException e) {
			try {
				if (assignmentWritten) {
					if (previousAssignment == null) {
						Files.deleteIfExists(assignment);
					} else {
						writeArtworkFile(assignment.toAbsolutePath(), null, previousAssignment.getBytes(StandardCharsets.UTF_8), true);
					}
				}
			} catch (IOException rollback) {
				e.addSuppressed(rollback);
			}
			try {
				Files.deleteIfExists(destination);
			} catch (IOException rollback) {
				e.addSuppressed(rollback);
			}
			throw e;
		}
		ThumbnailStore.invalidateFileThumbnail(cover);
		ThumbnailStore.invalidateFileThumbnail(newCover);
		return newCover;
	}

	private static void writeArtworkFile(Path destination, Path previous, byte[] bytes, boolean replace) throws IOException {
		Path replacement = Files.createTempFile(destination.getParent(), ".ums-artwork-", ".tmp");
		try {
			Files.write(replacement, bytes);
			if (previous != null) {
				PosixFileAttributeView attributes = Files.getFileAttributeView(previous, PosixFileAttributeView.class);
				if (attributes != null) {
					Files.setPosixFilePermissions(replacement, attributes.readAttributes().permissions());
				}
			}
			if (replace) {
				try {
					Files.move(replacement, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
				} catch (AtomicMoveNotSupportedException e) {
					Files.move(replacement, destination, StandardCopyOption.REPLACE_EXISTING);
				}
			} else {
				Files.move(replacement, destination);
			}
		} finally {
			Files.deleteIfExists(replacement);
		}
	}

	/**
	 * Stores a thumbnail with the same basename as its resource.
	 */
	public static synchronized File storeThumbnail(File folder, String baseName, DLNAThumbnail thumbnail) throws IOException {
		if (folder == null || StringUtils.isBlank(baseName) || thumbnail == null) {
			return null;
		}
		String extension = thumbnailExtension(thumbnail.getFormat());
		if (extension == null) {
			LOGGER.debug("not storing a cover in {} : {} is no thumbnail format", folder, thumbnail.getFormat());
			return null;
		}
		File cover = new File(folder, baseName + "." + extension);
		List<File> siblings = listFiles(folder);
		if (cover.exists()) {
			boolean knownDestination = false;
			for (File sibling : siblings) {
				if (sibling.getName().equalsIgnoreCase(cover.getName()) && Files.isSameFile(sibling.toPath(), cover.toPath())) {
					if (!isThumbnailOf(sibling.getName(), baseName)) {
						LOGGER.debug("Not overwriting {} for cover basename {}", sibling, baseName);
						return null;
					}
					knownDestination = true;
				}
			}
			if (!knownDestination) {
				return null;
			}
		}
		Files.write(cover.toPath(), thumbnail.getBytes(false));
		ThumbnailStore.invalidateFileThumbnail(cover);
		for (File sibling : siblings) {
			if (isThumbnailOf(sibling.getName(), baseName) && sibling.isFile() &&
				!Files.isSameFile(sibling.toPath(), cover.toPath())) {
				if (!sibling.delete()) {
					LOGGER.warn("cannot remove the previous cover {}", sibling);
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
		int dot = fileName.lastIndexOf('.');
		if (dot != baseName.length() || !fileName.startsWith(baseName)) {
			return false;
		}
		String extension = fileName.substring(dot + 1);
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
			return isFolderArtworkFile(file, additionalNames);
		}
		// Used before writing playlist art: another extension of this basename
		// could overwrite or delete an image reserved for the folder.
		String basename = FileUtil.getFileNameWithoutExtension(fileName);
		if (THUMBNAIL_EXTENSIONS.stream().anyMatch(extension ->
			getFolderThumbnailPriority(basename + "." + extension, additionalNames) >= 0)) {
			return true;
		}
		String assigned = getAssignedFolderCover(file.getAbsoluteFile().getParentFile());
		return assigned != null && basename.equalsIgnoreCase(FileUtil.getFileNameWithoutExtension(assigned));
	}

	/**
	 * Checks cover metadata for a file already known to be regular.
	 */
	public static boolean isFolderArtworkFile(File file, List<String> names) {
		String name = file.getName();
		return FOLDER_COVER_ASSIGNMENT.equals(name) || (isPotentialThumbnail(name) &&
			(getFolderThumbnailPriority(name, names) >= 0 ||
				name.equals(getAssignedFolderCover(file.getAbsoluteFile().getParentFile()))));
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
		if (existingOnly) {
			return new LinkedHashSet<>(getExistingFileThumbnails(audioVideoFile, listFiles(audioVideoFile.getAbsoluteFile().getParentFile())));
		}
		Set<File> potentialMatches = new LinkedHashSet<>();
		for (String extension : THUMBNAIL_EXTENSIONS.stream().sorted().toList()) {
			potentialMatches.add(FileUtil.replaceExtension(audioVideoFile, extension, false, true));
			potentialMatches.add(new File(audioVideoFile.toString() + ".cover." + extension));
		}
		return potentialMatches;
	}

	static List<File> getExistingFileThumbnails(File media, Collection<File> siblings) {
		String mediaName = media.getName().toLowerCase(Locale.ROOT);
		String mediaBase = FileUtil.getFileNameWithoutExtension(mediaName);
		String coverBase = mediaName + ".cover";
		return siblings.stream().filter(candidate -> {
			String imageBase = FileUtil.getFileNameWithoutExtension(candidate.getName().toLowerCase(Locale.ROOT));
			return imageBase.equals(mediaBase) || imageBase.equals(coverBase);
		})
			.filter(SystemFilesHelper::isPotentialThumbnail).filter(File::canRead)
			.sorted(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(File::getName)).toList();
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
		if (FOLDER_COVER_ASSIGNMENT.equals(fileName)) {
			return true;
		}
		String ext = FileUtil.getExtension(fileName);
		if (ext == null) {
			return false;
		}
		return !EXTENSIONS_DENYLIST.contains(ext);
	}

}
