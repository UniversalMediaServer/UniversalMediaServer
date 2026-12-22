/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package net.pms.database;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.network.mediaserver.jupnp.support.umsservice.impl.FilesStatusBackupManager;
import net.pms.network.mediaserver.jupnp.support.umsservice.impl.RatingBackupManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MediaDatabaseRecovery {

	private static final Logger LOGGER = LoggerFactory.getLogger(MediaDatabaseRecovery.class);
	private static final String DATABASE_FILE = MediaDatabase.DATABASE_NAME + ".mv.db";
	private static final String RECOVERY_DIRECTORY = "media-recovery";
	private static final String PENDING_PREFIX = "pending-";
	private static final AtomicBoolean BACKUPS_STARTED = new AtomicBoolean();

	private MediaDatabaseRecovery() {
	}

	/**
	 * Preserves the damaged database and the backups available at the time of failure.
	 */
	static Path quarantine(Path databaseDirectory, Path backupDirectory) throws IOException {
		Path database = databaseDirectory.resolve(DATABASE_FILE);
		if (!Files.isRegularFile(database, LinkOption.NOFOLLOW_LINKS)) {
			throw new IOException("Cannot locate the damaged media database at " + database);
		}
		Path root = Files.createDirectories(databaseDirectory.resolve(RECOVERY_DIRECTORY));
		Path pending = Files.createTempDirectory(root, PENDING_PREFIX + System.currentTimeMillis() + "-");
		copyBackup(backupDirectory, pending, FilesStatusBackupManager.BACKUP_FILE_NAME);
		copyBackup(backupDirectory, pending, RatingBackupManager.BACKUP_FILE_NAME);

		Path index = databaseDirectory.resolve(MediaDatabase.DATABASE_NAME);
		Path savedIndex = pending.resolve(index.getFileName());
		boolean moveIndex = Files.exists(index, LinkOption.NOFOLLOW_LINKS);
		if (moveIndex) {
			move(index, savedIndex);
		}
		try {
			// A pending directory only becomes eligible for restore once the database file is in it.
			move(database, pending.resolve(DATABASE_FILE));
		} catch (IOException failure) {
			if (moveIndex) {
				try {
					move(savedIndex, index);
				} catch (IOException rollback) {
					failure.addSuppressed(rollback);
				}
			}
			throw failure;
		}
		return pending;
	}

	private static void copyBackup(Path sourceDirectory, Path destinationDirectory, String filename) throws IOException {
		Path source = sourceDirectory.resolve(filename);
		if (!Files.notExists(source)) {
			Files.copy(source, destinationDirectory.resolve(filename));
		}
	}

	private static void move(Path source, Path destination) throws IOException {
		try {
			Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(source, destination);
		}
	}

	static List<Path> pendingRecoveries(Path databaseDirectory) throws IOException {
		Path root = databaseDirectory.resolve(RECOVERY_DIRECTORY);
		if (!Files.isDirectory(root)) {
			return List.of();
		}
		try (var entries = Files.list(root)) {
			return entries.filter(path -> path.getFileName().toString().startsWith(PENDING_PREFIX))
				.filter(path -> Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS))
				.filter(path -> Files.isRegularFile(path.resolve(DATABASE_FILE), LinkOption.NOFOLLOW_LINKS))
				.sorted(Comparator.reverseOrder())
				.toList();
		}
	}

	private static Path databaseDirectory() {
		return Path.of(DatabaseEmbedded.getDatabaseFilename(MediaDatabase.DATABASE_NAME)).getParent();
	}

	static Path backupDirectory() {
		return Path.of(UmsConfiguration.getProfileDirectory(), "database_backup");
	}

	/**
	 * Restores user data after a successful full scan, using the snapshots saved during recovery.
	 */
	public static void restoreAfterScan() {
		try {
			List<Path> pending = pendingRecoveries(databaseDirectory());
			if (pending.isEmpty()) {
				return;
			}
			try (Connection connection = MediaDatabase.getConnectionIfAvailable()) {
				if (connection != null) {
					restoreBackups(pending, connection);
					RatingBackupManager.scheduleBackup();
				}
			}
		} catch (IOException | SQLException | RuntimeException e) {
			LOGGER.warn("Could not complete the media database recovery. The backup restore remains pending.", e);
		}
	}

	/**
	 * Restores the latest saved backup of each type and keeps all quarantined files.
	 */
	static void restoreBackups(List<Path> pending, Connection connection) throws SQLException, IOException {
		Path playback = latestBackup(pending, FilesStatusBackupManager.BACKUP_FILE_NAME);
		Path ratings = latestBackup(pending, RatingBackupManager.BACKUP_FILE_NAME);
		int restoredPlayback = 0;
		int restoredRatings = 0;
		boolean autoCommit = connection.getAutoCommit();
		boolean transactionFinished = false;
		connection.setAutoCommit(false);
		try {
			if (playback != null) {
				try {
					restoredPlayback = FilesStatusBackupManager.getInstance().restoreMissing(connection, playback);
				} catch (IOException e) {
					LOGGER.warn("Could not read the playback status backup {}. The copy has been retained.", playback, e);
				}
			}
			if (ratings != null) {
				try {
					restoredRatings = RatingBackupManager.restoreMissing(connection, ratings);
				} catch (IOException e) {
					LOGGER.warn("Could not read the ratings backup {}. The copy has been retained.", ratings, e);
				}
			}
			connection.commit();
			transactionFinished = true;
		} catch (SQLException | RuntimeException e) {
			try {
				connection.rollback();
				transactionFinished = true;
			} catch (SQLException rollback) {
				e.addSuppressed(rollback);
			}
			throw e;
		} finally {
			// Restoring auto-commit could commit partial data if the rollback itself failed.
			if (transactionFinished) {
				connection.setAutoCommit(autoCommit);
			}
		}
		for (Path directory : pending) {
			move(directory, directory.resolveSibling("recovered-" + directory.getFileName().toString().substring(PENDING_PREFIX.length())));
		}
		LOGGER.info("Media database recovery completed. Restored {} playback states and {} ratings.", restoredPlayback, restoredRatings);
	}

	private static Path latestBackup(List<Path> pending, String filename) {
		return pending.stream().map(directory -> directory.resolve(filename)).filter(Files::isRegularFile).findFirst().orElse(null);
	}

	/**
	 * Checks whether an automatic backup can replace the existing snapshot.
	 */
	public static boolean canBackUpAutomatically() {
		if (!PMS.getConfiguration().isDatabaseBackupEnabled() || !MediaDatabase.isAvailable()) {
			return false;
		}
		try {
			return pendingRecoveries(databaseDirectory()).isEmpty();
		} catch (IOException e) {
			LOGGER.warn("Could not check for a pending media database recovery. Keeping the existing backups.", e);
			return false;
		}
	}

	/**
	 * Starts periodic playback status backups for the current profile.
	 */
	public static void startAutomaticBackups() {
		if (BACKUPS_STARTED.compareAndSet(false, true)) {
			Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("playback-status-backup").factory())
				.scheduleWithFixedDelay(MediaDatabaseRecovery::backupUserData, 0, 1, TimeUnit.HOURS);
		}
	}

	private static void backupUserData() {
		try {
			if (canBackUpAutomatically()) {
				Duration interval = Duration.ofHours(PMS.getConfiguration().getDatabaseBackupIntervalHours());
				if (playbackBackupDue(backupDirectory().resolve(FilesStatusBackupManager.BACKUP_FILE_NAME), Instant.now(), interval)) {
					FilesStatusBackupManager.getInstance().backup();
				}
				if (!Files.exists(backupDirectory().resolve(RatingBackupManager.BACKUP_FILE_NAME))) {
					RatingBackupManager.scheduleBackup();
				}
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not back up the media database user data automatically", e);
		}
	}

	static boolean playbackBackupDue(Path backup, Instant now, Duration interval) throws IOException {
		return Files.notExists(backup) || !Files.getLastModifiedTime(backup).toInstant().isAfter(now.minus(interval));
	}
}
