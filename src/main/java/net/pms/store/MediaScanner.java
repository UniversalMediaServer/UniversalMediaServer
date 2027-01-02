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

import com.google.errorprone.annotations.concurrent.GuardedBy;
import jakarta.annotation.Nonnull;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.pms.Messages;
import net.pms.PMS;
import net.pms.configuration.sharedcontent.FolderContent;
import net.pms.configuration.sharedcontent.SharedContent;
import net.pms.configuration.sharedcontent.SharedContentConfiguration;
import net.pms.configuration.sharedcontent.SharedContentListener;
import net.pms.configuration.sharedcontent.VirtualFolderContent;
import net.pms.database.MediaDatabase;
import net.pms.database.MediaTableFiles;
import net.pms.formats.Format;
import net.pms.formats.FormatFactory;
import net.pms.gui.GuiManager;
import net.pms.platform.PlatformUtils;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.renderers.devices.MediaScannerDevice;
import net.pms.store.container.DVDISOFile;
import net.pms.store.container.MediaLibrary;
import net.pms.store.container.MediaLibraryFolder;
import net.pms.store.container.PlaylistFolder;
import net.pms.store.container.RealFolder;
import net.pms.store.item.RealFile;
import net.pms.util.FileUtil;
import net.pms.util.FileWatcher;
import net.pms.util.InputFile;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MediaScanner implements SharedContentListener {

	private static final Logger LOGGER = LoggerFactory.getLogger(MediaScanner.class);
	private static final String ENTRY_CREATE = StandardWatchEventKinds.ENTRY_CREATE.name();
	private static final String ENTRY_DELETE = StandardWatchEventKinds.ENTRY_DELETE.name();
	private static final String ENTRY_MODIFY = StandardWatchEventKinds.ENTRY_MODIFY.name();
	private static final Object DEFAULT_FOLDERS_LOCK = new Object();
	private static final ReentrantLock SCANNER_LOCK = new ReentrantLock();
	private static final List<FileWatcher.Watch> MEDIA_FILEWATCHERS = new ArrayList<>();
	private static final List<String> SHARED_FOLDERS = new ArrayList<>();
	private static final Renderer RENDERER = MediaScannerDevice.getRenderer();
	private static final MediaScanner INSTANCE = new MediaScanner();
	private static final List<String> FILES_PARSING = Collections.synchronizedList(new ArrayList<>());

	/**
	 * File events used to spawn one thread per file! Keep a small pool.
	 */
	private static final ExecutorService FILE_EVENT_EXECUTOR = Executors.newFixedThreadPool(
			Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors())),
			runnable -> {
				Thread thread = new Thread(runnable, "MediaScanner File Parser");
				thread.setPriority(Thread.MIN_PRIORITY);
				return thread;
			});

	/**
	 * Partial scans all wait for SCANNER_LOCK anyway, so running them one after another avoids a pile of parked threads.
	 */
	private static final ExecutorService PARTIAL_SCAN_EXECUTOR = Executors.newSingleThreadExecutor(
			runnable -> {
				Thread thread = new Thread(runnable, "scanFileOrFolder");
				thread.setPriority(Thread.MIN_PRIORITY);
				return thread;
			});

	/**
	 * media file watchers executor for walking the whole shared folder tree.
	 */
	private static final ExecutorService FILEWATCHER_EXECUTOR = Executors.newSingleThreadExecutor(
			runnable -> {
				Thread thread = new Thread(runnable, "MediaScanner FileWatcher Registrar");
				thread.setPriority(Thread.MIN_PRIORITY);
				thread.setDaemon(true);
				return thread;
			});

	/**
	 * Upper bound for the wait on a file that is still being written.
	 */
	private static final int MAX_FILE_SETTLE_WAITS = 120;

	/**
	 * A file that has not been touched for this long is not being written anymore.
	 */
	private static final long FILE_SETTLED_AGE_MS = 10000;

	@GuardedBy("DEFAULT_FOLDERS_LOCK")
	private static List<String> defaultFolders = null;
	private static Thread scannerThread;
	private static boolean running;
	private Set<Path> scanFolders;

	private MediaScanner() {
	}

	@Override
	public synchronized void updateSharedContent() {
		FILEWATCHER_EXECUTOR.execute(MediaScanner::setMediaFileWatchers);
		setSharedFolders();
		Set<Path> currentFolders = getScanFolders(SharedContentConfiguration.getSharedContentArray());
		// The first notification initializes the listener; startup scanning is handled by PMS.
		if (scanFolders != null) {
			Set<Path> addedFolders = new LinkedHashSet<>(currentFolders);
			addedFolders.removeIf(folder -> scanFolders.stream().anyMatch(folder::startsWith));
			if (!addedFolders.isEmpty()) {
				PARTIAL_SCAN_EXECUTOR.execute(() -> scanSharedFolders(addedFolders));
			}
		}
		scanFolders = currentFolders;
	}

	/**
	 * Collects enabled local folders without doing filesystem I/O on the caller's thread.
	 */
	static Set<Path> getScanFolders(List<SharedContent> contents) {
		Set<Path> folders = new LinkedHashSet<>();
		for (SharedContent content : contents) {
			if (!content.isActive()) {
				continue;
			}
			if (content instanceof FolderContent folder && folder.getFile() != null) {
				folders.add(folder.getFile().toPath().toAbsolutePath().normalize());
			} else if (content instanceof VirtualFolderContent virtualFolder &&
					virtualFolder.isAddToMediaLibrary() && virtualFolder.getChilds() != null) {
				folders.addAll(getScanFolders(virtualFolder.getChilds()));
			}
		}
		return folders;
	}

	/**
	 * Uses the recursive scanner for new shares, waiting for any existing scan instead
	 * of dropping the request. Never cleans up or rescans the rest of the library.
	 */
	private static void scanSharedFolders(Set<Path> folders) {
		SCANNER_LOCK.lock();
		try {
			if (RENDERER == null) {
				return;
			}
			Set<Path> currentFolders = getScanFolders(SharedContentConfiguration.getSharedContentArray());
			// Recheck queued shares before collapsing overlapping roots: a parent
			// may have been removed while one of its children is still shared.
			folders.retainAll(currentFolders);
			List<Path> roots = new ArrayList<>(folders);
			folders.removeIf(folder -> roots.stream().anyMatch(parent -> !folder.equals(parent) && folder.startsWith(parent)));
			reset();
			for (Path folder : folders) {
				if (folder.toFile().isDirectory()) {
					StoreResource resource = RENDERER.getMediaStore().createResourceFromFile(folder.toFile(), true);
					if (resource != null) {
						RENDERER.getMediaStore().addChild(resource);
					}
				}
			}
			setRunning(true);
			scan(RENDERER.getMediaStore());
			MediaStore.awaitPendingResources();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			LOGGER.error("Unable to scan newly shared folders: {}", e.getMessage());
			LOGGER.trace("", e);
		} finally {
			setRunning(false);
			if (RENDERER != null) {
				reset();
			}
			GuiManager.setStatusLine(null);
			SCANNER_LOCK.unlock();
		}
	}

	public static void init() {
		SharedContentConfiguration.addListener(INSTANCE);
	}

	private static void startScan(boolean monitoredOnly) {
		if (running) {
			throw new IllegalStateException("Can't scan when scan in progress");
		}
		setRunning(true);
		reset();
		GuiManager.setMediaScanStatus(true);

		setSharedContent(monitoredOnly);

		LOGGER.debug("Starting media scanner");
		if (running) {
			Connection connection = null;
			try {
				connection = MediaDatabase.getConnectionIfAvailable();
				if (connection != null) {
					scan(RENDERER.getMediaStore());
					try {
						MediaStore.awaitPendingResources();
					} catch (InterruptedException ex) {
						running = false;
						Thread.currentThread().interrupt();
					}
					// Running might have been set false during scan.
					// The cleanup and the playlist read ahead cover the whole
					// database, so they are skipped when folders were left out
					// of the scan and run again on the next full scan.
					if (running && !monitoredOnly) {
						MediaTableFiles.cleanup(connection);
						resolvePlaylists(connection);
					}
				}
			} finally {
				MediaDatabase.close(connection);
			}
			setRunning(false);
		}
		reset();
		GuiManager.setMediaScanStatus(false);
		GuiManager.setStatusLine(null);
	}

	/**
	 * Reads every playlist when the walk is done and resolves them.
	 */
	private static void resolvePlaylists(Connection connection) {
		List<String> playlists = MediaTableFiles.getFilenamesByFormatType(connection, Format.PLAYLIST);
		if (playlists.isEmpty()) {
			return;
		}
		long started = System.currentTimeMillis();
		int resolved = 0;
		for (String filename : playlists) {
			if (!running) {
				break;
			}
			File file = new File(filename);
			if (!file.isFile()) {
				continue;
			}
			try {
				StoreContainer playlist = PlaylistManager.getPlaylist(RENDERER, file.getName(), filename, 0);
				if (playlist == null) {
					continue;
				}
				playlist.setParent(RENDERER.getMediaStore());
				playlist.syncResolve();
				// the tree of a scan is thrown away, only what it wrote into the database counts
				playlist.getChildren().clear();
				resolved++;
			} catch (Exception e) {
				LOGGER.debug("Could not read the playlist \"{}\" ahead of time : {}", filename, e.getMessage());
				LOGGER.trace("", e);
			}
		}
		LOGGER.info("Read {} playlists ahead in {} seconds", resolved, (System.currentTimeMillis() - started) / 1000);
	}

	private static void scan(StoreContainer resource) {
		if (running) {
			for (StoreResource child : resource.getChildren()) {
				try {
					// wait until the MediaStore workers release before starting
					MediaStore.waitWorkers();
				} catch (InterruptedException ex) {
					running = false;
					Thread.currentThread().interrupt();
				}
				if (running && child instanceof StoreContainer storeContainer && storeContainer.allowScan()) {

					// Display and log which folder is being scanned
					if (storeContainer instanceof RealFolder) {
						String childName = child.getName();
						LOGGER.debug("Scanning folder: " + childName);
						GuiManager.setStatusLine(Messages.getString("ScanningFolder") + " " + childName);
					}

					if (storeContainer.isDiscovered()) {
						storeContainer.refreshChildren();
					} else {
						// ugly hack
						if (storeContainer instanceof DVDISOFile || storeContainer instanceof PlaylistFolder) {
							storeContainer.syncResolve();
						}

						storeContainer.discoverChildren();
						storeContainer.setDiscovered(true);
					}

					int count = storeContainer.getChildren().size();
					if (count != 0) {
						scan(storeContainer);
						storeContainer.getChildren().clear();
					}
				} else if (!running) {
					break;
				}
			}
		} else {
			GuiManager.setStatusLine(null);
		}
	}

	private static void reset() {
		RENDERER.getMediaStore().getChildren().clear();
		RENDERER.getMediaStore().setDiscovered(false);
	}

	private static void setSharedContent(boolean monitoredOnly) {
		if (RENDERER.getMediaStore().isDiscovered()) {
			return;
		}
		for (FolderContent folder : getFoldersToScan(SharedContentConfiguration.getSharedContentArray(), monitoredOnly)) {
			StoreResource realSystemFileResource = RENDERER.getMediaStore().createResourceFromFile(folder.getFile(), true);
			if (realSystemFileResource != null) {
				RENDERER.getMediaStore().addChild(realSystemFileResource);
			} else {
				LOGGER.trace("createResourceFromFile has failed for {}", folder.getFile());
			}
		}
	}

	/**
	 * Collects the active top level shared folders that a full scan covers.
	 *
	 * @param contents the shared content to look through
	 * @param monitoredOnly whether folders that are not monitored are left out
	 * @return the folders to scan
	 */
	static List<FolderContent> getFoldersToScan(List<SharedContent> contents, boolean monitoredOnly) {
		List<FolderContent> folders = new ArrayList<>();
		for (SharedContent content : contents) {
			if (content instanceof FolderContent folder && folder.getFile() != null && folder.isActive() &&
					(!monitoredOnly || folder.isMonitored())) {
				folders.add(folder);
			}
		}
		return folders;
	}

	public static boolean isMediaScanRunning() {
		return scannerThread != null && scannerThread.isAlive();
	}

	public static void startMediaScan() {
		startMediaScan(false);
	}

	/**
	 * Starts a scan of the shared folders.
	 *
	 * @param monitoredOnly whether the scan is limited to the monitored folders
	 */
	public static void startMediaScan(boolean monitoredOnly) {
		if (isMediaScanRunning()) {
			LOGGER.info("Cannot start media scanner: A scan is already in progress");
		} else if (PMS.isRunningTests()) {
			LOGGER.debug("Skipping media scanner because UMS is being run by a test");
		} else {
			Runnable scan = () -> {
				try {
					if (RENDERER != null) {
						LOGGER.info("Media scan started");
						long start = System.currentTimeMillis();
						try {
							SCANNER_LOCK.lock();
							startScan(monitoredOnly);
						} finally {
							SCANNER_LOCK.unlock();
						}
						LOGGER.info("Media scan completed in {} seconds", ((System.currentTimeMillis() - start) / 1000));
						LOGGER.info("Database analyze started");
						start = System.currentTimeMillis();
						MediaDatabase.analyzeDb();
						LOGGER.info("Database analyze completed in {} seconds", ((System.currentTimeMillis() - start) / 1000));
						MediaStoreIds.incrementSystemUpdateId();
						StoreResourceRatings.clearCache();
						warmUpLibraryFolders();
					}
				} catch (Exception e) {
					LOGGER.error("Unhandled exception during media scan: {}", e.getMessage());
					LOGGER.trace("", e);
				}
			};
			scannerThread = new Thread(scan, "Media Scanner");
			scannerThread.setPriority(Thread.MIN_PRIORITY);
			scannerThread.start();
			GuiManager.setMediaScanStatus(true);
		}
	}

	/**
	 * Runs on the scanner thread, which is already a background thread at minimum priority.
	 */
	private static void warmUpLibraryFolders() {
		Renderer renderer = ControlPoint.getRenderer();
		if (renderer == null) {
			return;
		}
		MediaLibrary mediaLibrary = renderer.getMediaStore().getMediaLibrary();
		if (mediaLibrary == null) {
			return;
		}
		for (MediaLibraryFolder folder : new MediaLibraryFolder[] {mediaLibrary.getAlbumFolder(), mediaLibrary.getArtistFolder()}) {
			if (folder == null) {
				continue;
			}
			try {
				long started = System.currentTimeMillis();
				folder.discoverChildren();
				LOGGER.info("Prepared library folder \"{}\" with {} entries in {} ms",
						folder.getName(), folder.getChildren().size(), System.currentTimeMillis() - started);
			} catch (Exception e) {
				LOGGER.debug("Could not prepare library folder \"{}\": {}", folder.getName(), e.getMessage());
				LOGGER.trace("", e);
			}
		}
	}

	public static void stopMediaScan() {
		if (isMediaScanRunning()) {
			setRunning(false);
			GuiManager.setMediaScanStatus(false);
		}
	}

	public static void backgroundScanFileOrFolder(String filename) {
		if (!isMediaScanRunning()) {
			Runnable scan = () -> {
				if (RENDERER != null) {
					scanFileOrFolder(filename);
				}
			};
			PARTIAL_SCAN_EXECUTOR.execute(scan);
		}
	}

	/**
	 * Starts partial rescan.
	 *
	 * @param filename This is the partial root of the scan. If a file is given,
	 * the parent folder will be scanned.
	 */
	private static void scanFileOrFolder(String filename) {
		try {
			SCANNER_LOCK.lock();
			reset();
			internalScanFileOrFolder(filename);
			reset();
		} finally {
			SCANNER_LOCK.unlock();
		}
	}

	/**
	 * Starts partial rescan.
	 *
	 * @param filename This is the partial root of the scan. If a file is given,
	 * the parent folder will be scanned.
	 */
	private static void internalScanFileOrFolder(String filename) {
		if (isInSharedFolders(filename) || isInDefaultFolders(filename)) {
			LOGGER.debug("Scanning file or folder : " + filename);

			File file = new File(filename);
			if (!file.exists()) {
				LOGGER.debug("Not scanning file or folder that no longer exists: " + filename);
				return;
			}
			if (file.isFile()) {
				file = file.getParentFile();
				LOGGER.debug("Scanning folder \"{}\" for file \"{}\"", file.getAbsolutePath(), filename);
			} else {
				LOGGER.debug("Scanning folder \"{}\"", file.getAbsolutePath());
			}

			File parentFile = file.getParentFile();
			if (parentFile != null) {
				String parent = parentFile.getAbsolutePath();
				if (isInSharedFolders(parent) && !parent.equals(filename)) {
					internalScanFileOrFolder(parent);
					List<StoreResource> systemFileResources = RENDERER.getMediaStore().findSystemFileResources(file);
					if (!systemFileResources.isEmpty()) {
						for (StoreResource storeResource : systemFileResources) {
							if (storeResource instanceof StoreContainer storeContainer) {
								storeContainer.discoverChildren();
								storeContainer.setDiscovered(true);
							}
						}
					} else {
						LOGGER.debug("Given folder was not found in store : " + file.getAbsolutePath());
					}
				} else {
					LOGGER.debug("Not in shared folders or parent is current file : " + filename);
				}
			}
		} else {
			LOGGER.warn("Given file or folder doesn't share same base path as this server : " + filename);
		}
	}

	private static void setRunning(boolean value) {
		running = value;
	}

	private static synchronized boolean isInSharedFolders(String filename) {
		return hasSameBasePath(SHARED_FOLDERS, filename);
	}

	private static boolean isInDefaultFolders(String filename) {
		return hasSameBasePath(getDefaultFolders(), filename);
	}

	private static boolean hasSameBasePath(List<String> dirs, String filename) {
		for (String path : dirs) {
			if (filename.startsWith(path)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Enumerates and sets the default shared folders if none is configured.
	 *
	 * Note: This is a getter and a setter in one.
	 *
	 * @return The default shared folders.
	 */
	@Nonnull
	private static List<String> getDefaultFolders() {
		synchronized (DEFAULT_FOLDERS_LOCK) {
			if (defaultFolders == null) {
				// Lazy initialization
				List<String> result = new ArrayList<>();
				for (Path path : PlatformUtils.INSTANCE.getDefaultFolders()) {
					result.add(path.toString());
				}
				defaultFolders = Collections.unmodifiableList(result);
			}
			return defaultFolders;
		}
	}

	private static void updateFileEntry(String filename) {
		File file = new File(filename);
		Runnable r = () -> {
			// Advise renderers about added file.
			File f = new File(filename);
			InputFile input = new InputFile();
			input.setFile(file);
			StoreResource sr = RENDERER.getMediaStore().createResourceFromFile(f);
			if (sr instanceof RealFile rf) {
				rf.resolveFormat();
				if (MediaInfoStore.updateMediaInfoFromFile(filename, f, rf.getFormat(), rf.getType(), null, input) != null) {
					MediaStoreIds.incrementSystemUpdateId();
				}
			}
		};
		FILE_EVENT_EXECUTOR.execute(r);
	}

	private synchronized static final Pattern getFileExtensionAllowlistPattern() {
		try {
			if (fileExtensionAllowListPattern == null) {
				String supportedExtensionsRegex = "";
				for (Format format : FormatFactory.getSupportedFormats()) {
					String[] supportedExtensions = format.getSupportedExtensions();
					if (supportedExtensions != null && supportedExtensions.length > 0) {
						for (String supportedExtension : supportedExtensions) {
							if (StringUtils.isNotEmpty(supportedExtensionsRegex)) {
								supportedExtensionsRegex += "|";
							}
							supportedExtensionsRegex += ".*\\." + supportedExtension + "$";
						}
					}
				}

				fileExtensionAllowListPattern = Pattern.compile(supportedExtensionsRegex);
			}

			return fileExtensionAllowListPattern;
		} catch (Exception e) {
			LOGGER.error("An error occurred while building the extension allowlist: {}", e.getMessage());
			LOGGER.trace("Error: {}", e);
			return Pattern.compile(".*");
		}
	}

	/** Do not access this directly, use getFileExtensionAllowlistPattern */
	protected static Pattern fileExtensionAllowListPattern = null;

	/**
	 * Parses a file and adds it to the database along the way.
	 *
	 * @param file the file to parse
	 */
	private static void parseFileEntry(File file, boolean advise, boolean isCrawlingParentDirectory) {
		String filename = file.getAbsolutePath();
		String fileExtension = "." + FilenameUtils.getExtension(file.getName());

		Matcher matcher = getFileExtensionAllowlistPattern().matcher(fileExtension);
		if (!matcher.find()) {
			LOGGER.trace("Ignoring {} because its extension is not supported", filename);
			return;
		} else {
			LOGGER.trace("Proceeding for {} because its extension is supported", filename);
		}

		if (RENDERER.getUmsConfiguration().getIgnoredFileExtensions().contains(fileExtension.toLowerCase())) {
			LOGGER.debug("Ignoring {} because its extension is ignored by user", filename);
			return;
		}

		synchronized (FILES_PARSING) {
			if (FILES_PARSING.contains(filename)) {
				//parsing of this file is already in progress
				return;
			} else {
				FILES_PARSING.add(filename);
			}
		}
		Runnable r = () -> {
			try {
				if (advise) {
					LOGGER.debug("File {} was created on the hard drive", filename);
				}
				// Watching a file settle costs at least the 500 ms per file and on a. Only watch what can still be in flight.
				if (System.currentTimeMillis() - file.lastModified() < FILE_SETTLED_AGE_MS || FileUtil.isLocked(file)) {
					long currentSize = file.length();
					//wait 500 ms
					Thread.sleep(500);
					//Check if size changed (copying, downloading)
					int waits = 0;
					while (file.exists() && (currentSize != file.length() || FileUtil.isLocked(file))) {
						//loop until file size is not changing anymore and file is unlocked.
						if (waits++ >= MAX_FILE_SETTLE_WAITS) {
							LOGGER.debug("Giving up waiting for file {} to be fully written", filename);
							synchronized (FILES_PARSING) {
								FILES_PARSING.remove(filename);
							}
							return;
						}
						LOGGER.trace("Waiting until file {} is fully written", filename);
						currentSize = file.length();
						Thread.sleep(500);
					}
				} else {
					LOGGER.trace("File {} was last modified a while ago, not waiting for it to settle", filename);
				}
				//here the file should be fully written, deleted or moved.
				synchronized (FILES_PARSING) {
					FILES_PARSING.remove(filename);
				}

				if (file.exists()) {
					LOGGER.debug("Analyzing file {}", filename);

					if (!SystemFilesHelper.isPotentialMediaFile(file.getAbsolutePath())) {
						LOGGER.trace("Not parsing file that can't be media");
						return;
					}

					if (!file.exists()) {
						LOGGER.trace("Not parsing file that no longer exists");
						return;
					}

					if (FileUtil.isLocked(file)) {
						LOGGER.debug("File will not be parsed because it is open in another process");
						return;
					}

					if (!isInSharedFolders(file.getAbsolutePath())) {
						LOGGER.debug("File will not be parsed because it is not in a shared folder");
						return;
					}

					StoreResource rf = RENDERER.getMediaStore().createResourceFromFile(file);
					if (rf != null) {
						if (rf instanceof StoreItem storeItem) {
							storeItem.resolveFormat();
						}
						rf.syncResolve();
						if (rf.isValid()) {
							LOGGER.info("New file {} was detected and added to the media store", file.getName());
							MediaStoreIds.incrementSystemUpdateId();

							/*
							 * Something about this process causes Java to hold onto the
							 * file, which prevents things happening to it on the filesystem
							 * until the garbage collector runs.
							 * Some sources say it is a symptom of the nio namespace itself
							 * and the fix is to use older syntax, and others say other things,
							 * but until we have a real fix for it we ask Java to collect the
							 * garbage. It might not do it, but usually it does, which is better
							 * than what we had before.
							 */
							if (FileUtil.isLocked(file)) {
								System.gc();
							}

							ConnectedRenderers.audioMetadataChanged(file);

							if (advise || isCrawlingParentDirectory) {
								for (Renderer connectedRenderer : ConnectedRenderers.getRenderersWithMediaStore()) {
									MediaStore rendererStore = connectedRenderer.getMediaStoreIfInitialized();
									if (rendererStore != null) {
										rendererStore.fileAdded(file);
									}
								}
							}
						}
					} else {
						LOGGER.trace("File {} was not recognized as valid media so was not added to the media store", file.getName());
					}
				} else {
					LOGGER.debug("File {} does not exist anymore", filename);
				}
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
		};
		FILE_EVENT_EXECUTOR.execute(r);
	}

	private static void addFolderEntry(File directory) {
		LOGGER.trace("Folder {} was created on the hard drive", directory);
		if (RENDERER.getUmsConfiguration().getIgnoredFolderNames().contains(directory.getName())) {
			LOGGER.debug("Ignoring {} because it is in the ignored folders list", directory.getName());
			return;
		}

		File[] files = directory.listFiles();
		if (files != null) {
			LOGGER.trace("Crawling {}", directory.getName());
			for (File file : files) {
				if (file.isFile()) {
					LOGGER.trace("File {} found in {}", file.getName(), directory.getName());
					parseFileEntry(file, false, true);
				} else if (file.isDirectory()) {
					addFolderEntry(file);
				}
			}
		} else {
			LOGGER.trace("Folder {} is empty", directory.getName());
		}
	}

	/**
	 * Updates cover
	 */
	private static void coverChanged(File cover) {
		File folder = cover.getParentFile();
		if (folder == null) {
			return;
		}
		List<Long> ids = MediaStoreIds.getMediaStoreIdsForName(folder.getAbsolutePath(), RealFolder.class);
		if (ids.isEmpty()) {
			return;
		}
		LOGGER.debug("Cover {} changed, refreshing folder {}", cover.getName(), folder.getAbsolutePath());
		MediaStoreIds.incrementUpdateIds(ids);
	}

	private static void removeFolderEntry(String filename) {
		LOGGER.trace("Folder {} was deleted or moved on the hard drive, removing all files within it from the database", filename);
		//folder may be empty
		File folder = new File(filename);
		Set<Long> refreshedIds = new LinkedHashSet<>();
		for (Renderer connectedRenderer : ConnectedRenderers.getRenderersWithMediaStore()) {
			MediaStore rendererStore = connectedRenderer.getMediaStoreIfInitialized();
			if (rendererStore != null) {
				refreshedIds.addAll(rendererStore.fileRemoved(folder));
			}
		}
		MediaStoreIds.incrementUpdateIds(refreshedIds);
		if (MediaInfoStore.removeMediaEntriesInFolder(filename)) {
			MediaStoreIds.incrementSystemUpdateId();
		}
	}

	private static void removeFileEntry(String filename) {
		LOGGER.info("File {} was deleted or moved on the hard drive, removing it from the database", filename);
		if (MediaInfoStore.removeMediaEntry(filename)) {
			File file = new File(filename);
			Set<Long> refreshedIds = new LinkedHashSet<>();
			for (Renderer connectedRenderer : ConnectedRenderers.getRenderersWithMediaStore()) {
				MediaStore rendererStore = connectedRenderer.getMediaStoreIfInitialized();
				if (rendererStore != null) {
					refreshedIds.addAll(rendererStore.fileRemoved(file));
				}
			}
			MediaStoreIds.incrementUpdateIds(refreshedIds);
			MediaStoreIds.incrementSystemUpdateId();
		}
	}

	/**
	 * Adds and removes files from the database when they are created, modified
	 * or deleted on the hard drive.
	 */
	private static final FileWatcher.Listener MEDIA_RESCANNER = (String filename, String event, FileWatcher.Watch watch, boolean isDir) -> {
		if ((ENTRY_DELETE.equals(event) || ENTRY_CREATE.equals(event) || ENTRY_MODIFY.equals(event))) {
			/**
			 * If a new directory is created with files, the listener may not
			 * give us information about those new files, as it wasn't listening
			 * when they were created, so make sure we parse them.
			 */
			File f = new File(filename);
			if (isDir) {
				if (ENTRY_CREATE.equals(event)) {
					addFolderEntry(f);
				} else if (ENTRY_DELETE.equals(event)) {
					removeFolderEntry(filename);
				}
			} else {
				if (SystemFilesHelper.isPotentialThumbnail(f.getName())) {
					coverChanged(f);
				}
				if (ENTRY_CREATE.equals(event)) {
					parseFileEntry(f, true, false);
				} else if (ENTRY_DELETE.equals(event)) {
					removeFileEntry(filename);
				} else if (ENTRY_MODIFY.equals(event)) {
					parseFileEntry(f, false, false);
					ConnectedRenderers.invalidateRendererCache(f);
				} else {
					LOGGER.warn("unknown event : {}", event);
				}
			}
		}
	};

	private static void setSharedFolders() {
		SHARED_FOLDERS.clear();
		for (File file : SharedContentConfiguration.getSharedFolders()) {
			if (file.exists()) {
				SHARED_FOLDERS.add(file.getAbsolutePath());
			}
		}
	}

	private static void setMediaFileWatchers() {
		for (FileWatcher.Watch watcher : MEDIA_FILEWATCHERS) {
			FileWatcher.remove(watcher);
		}
		MEDIA_FILEWATCHERS.clear();
		List<String> ignoredFolderNames = RENDERER.getUmsConfiguration().getIgnoredFolderNames();
		for (File file : SharedContentConfiguration.getMonitoredFolders()) {
			if (file.exists()) {
				if (!file.isDirectory()) {
					LOGGER.trace("Skip adding a FileWatcher for non-folder \"{}\"", file);
				} else if (ignoredFolderNames.contains(file.getName())) {
					LOGGER.debug("Skip adding a FileWatcher for \"{}\" because it is in the ignored folders list", file.getName());
				} else {
					LOGGER.trace("Creating FileWatcher for " + file.toString());
					try {
						FileWatcher.Watch watcher = new FileWatcher.Watch(file.toString() + File.separator + "**", MEDIA_RESCANNER);
						watcher.setIgnoredFolderNames(ignoredFolderNames);
						MEDIA_FILEWATCHERS.add(watcher);
						FileWatcher.add(watcher);
					} catch (Exception e) {
						LOGGER.warn("File watcher access denied for directory {}", file.toString());
					}
				}
			} else {
				LOGGER.trace("Skip adding a FileWatcher for non-existent \"{}\"", file);
			}
		}
	}

}
