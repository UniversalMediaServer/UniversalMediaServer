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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;

/** Album artwork without discovering children or parsing audio during an image request. */
public final class AlbumThumbnailProvider {
	@FunctionalInterface
	public interface CachedArtwork {
		DLNAThumbnailInputStream get() throws IOException;
	}

	private AlbumThumbnailProvider() {
	}

	public static DLNAThumbnailInputStream getThumbnail(List<File> albumFiles, Renderer renderer) throws IOException {
		return getThumbnail(albumFiles, renderer, null);
	}

	public static DLNAThumbnailInputStream getThumbnail(List<File> albumFiles, Renderer renderer, CachedArtwork cachedAlbumArt) throws IOException {
		List<File> files = albumFiles.stream().filter(File::isFile).filter(File::canRead)
			.filter(renderer::hasShareAccess).sorted(Comparator.comparing(File::getAbsolutePath)).toList();
		if (files.isEmpty()) {
			return null;
		}
		List<MediaInfo> mediaInfos = new ArrayList<>();
		Set<File> folders = new LinkedHashSet<>();
		for (File file : files) {
			MediaInfo media = MediaInfoStore.getMediaInfo(file.getAbsolutePath());
			if (media != null) {
				if (media.getThumbnailSource() == ThumbnailSource.EMBEDDED && media.getThumbnail() != null) {
					return media.getThumbnailInputStream();
				}
				mediaInfos.add(media);
			}
			folders.add(file.getAbsoluteFile().getParentFile());
		}
		// Preserve the existing preference for cached audio artwork (including online/user art).
		for (MediaInfo media : mediaInfos) {
			if (media.getThumbnail() != null) {
				return media.getThumbnailInputStream();
			}
		}
		// The album archive can contain embedded art and does not record its source.
		if (cachedAlbumArt != null) {
			DLNAThumbnailInputStream cached = cachedAlbumArt.get();
			if (cached != null) {
				return cached;
			}
		}
		List<File> sidecars = new ArrayList<>();
		Map<File, List<File>> directoryEntries = new HashMap<>();
		String alternate = renderer.getUmsConfiguration().getAlternateThumbFolder();
		File alternateFolder = alternate == null || alternate.isBlank() ? null : new File(alternate).getAbsoluteFile();
		for (File file : files) {
			File folder = file.getAbsoluteFile().getParentFile();
			sidecars.addAll(SystemFilesHelper.getExistingFileThumbnails(file, directoryEntries.computeIfAbsent(folder, SystemFilesHelper::listFiles)));
			if (alternateFolder != null && !alternateFolder.equals(folder)) {
				sidecars.addAll(SystemFilesHelper.getExistingFileThumbnails(file, directoryEntries.computeIfAbsent(alternateFolder, SystemFilesHelper::listFiles)));
			}
		}
		DLNAThumbnailInputStream sidecar = SystemFilesHelper.openThumbnail(sidecars);
		if (sidecar != null) {
			return sidecar;
		}
		List<String> names = renderer.getUmsConfiguration().getFolderThumbnailNames();
		List<File> candidates = new ArrayList<>();
		for (File folder : folders) {
			candidates.addAll(directoryEntries.get(folder));
		}
		return SystemFilesHelper.openThumbnail(SystemFilesHelper.getFolderThumbnails(candidates, names));
	}
}
