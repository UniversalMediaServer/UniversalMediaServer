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

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.network.mediaserver.jupnp.support.umsservice.impl.FilesStatusBackupManager;
import net.pms.network.mediaserver.jupnp.support.umsservice.impl.RatingBackupManager;
import org.h2.api.ErrorCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaDatabaseRecoveryTest {

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@Test
	void openingCorruptMediaDatabaseRetriesWithANewFile(@TempDir Path temp) throws Exception {
		String oldDirectory = System.getProperty(DatabaseEmbedded.PROPERTY_TEST_DB_DIR);
		System.setProperty(DatabaseEmbedded.PROPERTY_TEST_DB_DIR, temp.toString());
		try {
			Path activeDatabase = Path.of(DatabaseEmbedded.getDatabaseFilename(MediaDatabase.DATABASE_NAME) + ".mv.db");
			Files.createDirectories(activeDatabase.getParent());
			byte[] damaged = new byte[16384];
			Arrays.fill(damaged, (byte) 0x5a);
			Files.write(activeDatabase, damaged);
			Path users = Files.writeString(temp.resolve("USERS.mv.db"), "unrelated user database");
			Database database = new Database(MediaDatabase.DATABASE_NAME) {
				@Override
				void onOpening(boolean force) {
				}

				@Override
				void onOpeningFail(boolean force) {
				}
			};
			try {
				database.init(false);
				assertTrue(database.isOpened());
				assertTrue(Files.isRegularFile(activeDatabase));
				assertEquals("unrelated user database", Files.readString(users));
				List<Path> pending = MediaDatabaseRecovery.pendingRecoveries(temp);
				assertEquals(1, pending.size());
				assertArrayEquals(damaged, Files.readAllBytes(pending.getFirst().resolve("medias.mv.db")));
			} finally {
				database.close();
			}
		} finally {
			if (oldDirectory == null) {
				System.clearProperty(DatabaseEmbedded.PROPERTY_TEST_DB_DIR);
			} else {
				System.setProperty(DatabaseEmbedded.PROPERTY_TEST_DB_DIR, oldDirectory);
			}
		}
	}

	@Test
	void quarantinesDamagedMediaDatabaseAndRestoresOnlyMissingRowsAfterScan(@TempDir Path temp) throws Exception {
		Path directory = Files.createDirectory(temp.resolve("database"));
		Path backups = Files.createDirectory(temp.resolve("database_backup"));
		Path medias = directory.resolve("medias");
		Path users = directory.resolve("USERS");
		try (Connection connection = open(medias); var statement = connection.createStatement()) {
			statement.execute("CREATE TABLE media_fixture(id INT)");
			statement.execute("INSERT INTO media_fixture VALUES (1)");
		}
		try (Connection connection = open(users); var statement = connection.createStatement()) {
			statement.execute("CREATE TABLE user_fixture(id INT)");
			statement.execute("INSERT INTO user_fixture VALUES (42)");
		}
		Path activeDatabase = directory.resolve("medias.mv.db");
		byte[] damaged = Files.readAllBytes(activeDatabase);
		Arrays.fill(damaged, 0, Math.min(8192, damaged.length), (byte) 0x5a);
		Files.write(activeDatabase, damaged);
		SQLException corruption = assertThrows(SQLException.class, () -> open(medias).close());
		assertEquals(ErrorCode.FILE_CORRUPTED_1, corruption.getErrorCode());

		Path oldIndex = Files.createDirectory(medias);
		Files.writeString(oldIndex.resolve("index-fixture"), "old index");
		Path playback = backups.resolve(FilesStatusBackupManager.BACKUP_FILE_NAME);
		Files.writeString(playback, """
			[
				{"filename":"old.mp3","userid":0,"bookmark":4,"isFullyPlayed":true,"playcount":3,"lastPlaybackPos":12.5},
				{"filename":"new.mp3","userid":0,"bookmark":0,"isFullyPlayed":false,"playcount":2,"lastPlaybackPos":6.0}
			]
			""");
		Path ratings = backups.resolve(RatingBackupManager.BACKUP_FILE_NAME);
		writeRatings(ratings, "5", "2");
		Path pending = MediaDatabaseRecovery.quarantine(directory, backups);
		assertFalse(Files.exists(activeDatabase));
		assertFalse(Files.exists(oldIndex));
		assertArrayEquals(damaged, Files.readAllBytes(pending.resolve("medias.mv.db")));
		assertEquals("old index", Files.readString(pending.resolve("medias/index-fixture")));

		// A later backup must not replace the snapshot taken before the rebuild.
		Files.writeString(playback, "[]");
		writeRatings(ratings, "1", "1");
		try (Connection rebuilt = open(medias)) {
			createRestoreTables(rebuilt);
			MediaTableResourceRatings.setRating(rebuilt, "new-album", "MusicAlbumFolder", 4);
			MediaTableResourceRatings.setRating(rebuilt, "unrelated-album", "MusicAlbumFolder", 3);
			try (var statement = rebuilt.createStatement()) {
				statement.execute("INSERT INTO FILES_STATUS (FILENAME, USERID, PLAYCOUNT) VALUES ('new.mp3', 0, 7)");
			}

			assertEquals(List.of(pending), MediaDatabaseRecovery.pendingRecoveries(directory));
			assertEquals(0, playCount(rebuilt, "old.mp3"));
			assertNull(MediaTableResourceRatings.getRating(rebuilt, "old-album"));
			MediaDatabaseRecovery.restoreBackups(MediaDatabaseRecovery.pendingRecoveries(directory), rebuilt);

			assertEquals(3, playCount(rebuilt, "old.mp3"));
			assertEquals(7, playCount(rebuilt, "new.mp3"));
			assertEquals(5, MediaTableResourceRatings.getRating(rebuilt, "old-album"));
			assertEquals(4, MediaTableResourceRatings.getRating(rebuilt, "new-album"));
			assertEquals(3, MediaTableResourceRatings.getRating(rebuilt, "unrelated-album"));
		}
		assertTrue(MediaDatabaseRecovery.pendingRecoveries(directory).isEmpty());
		try (var cases = Files.list(pending.getParent())) {
			Path completed = cases.findFirst().orElseThrow();
			assertArrayEquals(damaged, Files.readAllBytes(completed.resolve("medias.mv.db")));
		}
		try (Connection connection = open(users); var statement = connection.createStatement();
			var result = statement.executeQuery("SELECT id FROM user_fixture")) {
			assertTrue(result.next());
			assertEquals(42, result.getInt(1));
		}
	}

	@Test
	void playbackBackupIsDueWhenAbsentOrAtLeastTheConfiguredAge(@TempDir Path directory) throws Exception {
		Instant now = Instant.parse("2026-12-14T09:00:00Z");
		for (int hours : List.of(6, 24)) {
			Path backup = directory.resolve(hours + "-" + FilesStatusBackupManager.BACKUP_FILE_NAME);
			Duration interval = Duration.ofHours(hours);
			assertTrue(MediaDatabaseRecovery.playbackBackupDue(backup, now, interval));
			Files.createFile(backup);
			Files.setLastModifiedTime(backup, FileTime.from(now.minus(interval).plusSeconds(1)));
			assertFalse(MediaDatabaseRecovery.playbackBackupDue(backup, now, interval));
			Files.setLastModifiedTime(backup, FileTime.from(now.minus(interval)));
			assertTrue(MediaDatabaseRecovery.playbackBackupDue(backup, now, interval));
		}
	}

	@Test
	void unreadablePlaybackBackupDoesNotPreventRatingsRestore(@TempDir Path temp) throws Exception {
		Path backups = Files.createDirectory(temp.resolve("database_backup"));
		Files.writeString(backups.resolve(FilesStatusBackupManager.BACKUP_FILE_NAME), "{");
		writeRatings(backups.resolve(RatingBackupManager.BACKUP_FILE_NAME), "5", "2");
		Path activeDatabase = Files.writeString(temp.resolve("medias.mv.db"), "damaged database");
		MediaDatabaseRecovery.quarantine(temp, backups);
		try (Connection connection = open(temp.resolve("medias"))) {
			createRestoreTables(connection);
			MediaDatabaseRecovery.restoreBackups(MediaDatabaseRecovery.pendingRecoveries(temp), connection);
			assertEquals(5, MediaTableResourceRatings.getRating(connection, "old-album"));
		}
		assertTrue(Files.isRegularFile(activeDatabase));
		assertTrue(MediaDatabaseRecovery.pendingRecoveries(temp).isEmpty());
	}

	@Test
	void aDatabaseFailureRollsBackTheImportAndKeepsItPending(@TempDir Path temp) throws Exception {
		Path backups = Files.createDirectory(temp.resolve("database_backup"));
		Files.writeString(backups.resolve(FilesStatusBackupManager.BACKUP_FILE_NAME), """
			[{"filename":"old.mp3","userid":0,"bookmark":4,"isFullyPlayed":true,"playcount":3,"lastPlaybackPos":12.5}]
			""");
		writeRatings(backups.resolve(RatingBackupManager.BACKUP_FILE_NAME), "5", "2");
		Files.writeString(temp.resolve("medias.mv.db"), "damaged database");
		Path pending = MediaDatabaseRecovery.quarantine(temp, backups);
		try (Connection connection = open(temp.resolve("medias"))) {
			MediaTableTablesVersions.checkTable(connection);
			MediaTableFilesStatus.checkTable(connection);
			assertThrows(SQLException.class, () -> MediaDatabaseRecovery.restoreBackups(List.of(pending), connection));
			assertEquals(0, playCount(connection, "old.mp3"));
			assertTrue(connection.getAutoCommit());
			assertEquals(List.of(pending), MediaDatabaseRecovery.pendingRecoveries(temp));

			MediaTableResourceRatings.checkTable(connection);
			MediaDatabaseRecovery.restoreBackups(List.of(pending), connection);
			assertEquals(3, playCount(connection, "old.mp3"));
			assertEquals(5, MediaTableResourceRatings.getRating(connection, "old-album"));
		}
		assertTrue(MediaDatabaseRecovery.pendingRecoveries(temp).isEmpty());
	}

	private static Connection open(Path database) throws SQLException {
		return DriverManager.getConnection("jdbc:h2:" + database, "sa", "");
	}

	private static void createRestoreTables(Connection connection) throws SQLException {
		MediaTableTablesVersions.checkTable(connection);
		MediaTableFilesStatus.checkTable(connection);
		MediaTableResourceRatings.checkTable(connection);
	}

	private static void writeRatings(Path backup, String oldRating, String newRating) throws Exception {
		Properties properties = new Properties();
		properties.setProperty("resource:MusicAlbumFolder:old-album", oldRating);
		properties.setProperty("resource:MusicAlbumFolder:new-album", newRating);
		try (var output = Files.newOutputStream(backup)) {
			properties.store(output, null);
		}
	}

	private static int playCount(Connection connection, String filename) throws SQLException {
		try (var statement = connection.prepareStatement("SELECT PLAYCOUNT FROM FILES_STATUS WHERE FILENAME = ?")) {
			statement.setString(1, filename);
			try (var result = statement.executeQuery()) {
				return result.next() ? result.getInt(1) : 0;
			}
		}
	}
}
