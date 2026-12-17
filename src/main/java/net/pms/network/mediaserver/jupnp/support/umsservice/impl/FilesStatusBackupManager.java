package net.pms.network.mediaserver.jupnp.support.umsservice.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.pms.configuration.UmsConfiguration;
import net.pms.database.MediaDatabase;

public class FilesStatusBackupManager {

	private static final Logger LOGGER = LoggerFactory.getLogger(FilesStatusBackupManager.class.getName());
	public static final String BACKUP_FILE_NAME = "files_status_backup.json";
	private static final TypeReference<List<FilesStatusDto>> STATUS_BACKUP_TYPE = new TypeReference<>() { };

	private ObjectMapper om = new ObjectMapper();

	private static MediaDatabase mdb = MediaDatabase.get();

	private final static String STATUS_READ = "SELECT * FROM FILES_STATUS";
	private final static String STATUS_READ_EXISTING = "SELECT ID FROM FILES_STATUS where FILENAME = ? and USERID = ?";
	private final static String STATUS_MERGE = "MERGE INTO FILES_STATUS (BOOKMARK, FILENAME, ISFULLYPLAYED, LASTPLAYBACKPOSITION, PLAYCOUNT, USERID, ID) VALUES (?,?,?,?,?,?,?)";
	private final static String STATUS_INSERT = "INSERT INTO FILES_STATUS (BOOKMARK, FILENAME, ISFULLYPLAYED, LASTPLAYBACKPOSITION, PLAYCOUNT, USERID) VALUES (?,?,?,?,?,?)";
	private static final String STATUS_INSERT_MISSING = """
		MERGE INTO FILES_STATUS AS existing
		USING (VALUES (CAST(? AS INTEGER), CAST(? AS VARCHAR), CAST(? AS BOOLEAN), CAST(? AS DOUBLE PRECISION),
			CAST(? AS INTEGER), CAST(? AS INTEGER))) AS backup(BOOKMARK, FILENAME, ISFULLYPLAYED, LASTPLAYBACKPOSITION, PLAYCOUNT, USERID)
		ON existing.FILENAME = backup.FILENAME AND existing.USERID = backup.USERID
		WHEN NOT MATCHED THEN INSERT (BOOKMARK, FILENAME, ISFULLYPLAYED, LASTPLAYBACKPOSITION, PLAYCOUNT, USERID)
		VALUES (backup.BOOKMARK, backup.FILENAME, backup.ISFULLYPLAYED, backup.LASTPLAYBACKPOSITION, backup.PLAYCOUNT, backup.USERID)
		""";

	private static FilesStatusBackupManager instance = new FilesStatusBackupManager();

	private FilesStatusBackupManager() {
		om.enable(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT);
		om.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
		om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		om.enable(JsonReadFeature.ALLOW_UNQUOTED_FIELD_NAMES.mappedFeature());
	}

	public static FilesStatusBackupManager getInstance() {
		return instance;
	}

	public synchronized void backup() {
		List<FilesStatusDto> backList = new ArrayList<>();
		try (Connection c = mdb.getConnection(); PreparedStatement selectStatement = c.prepareStatement(STATUS_READ)) {
			try (ResultSet rs = selectStatement.executeQuery()) {
				while (rs.next()) {
					FilesStatusDto dto = new FilesStatusDto();
					dto.bookmark = rs.getInt("BOOKMARK");
					dto.filename = rs.getString("FILENAME");
					dto.isFullyPlayed = rs.getBoolean("ISFULLYPLAYED");
					dto.lastPlaybackPos = rs.getDouble("LASTPLAYBACKPOSITION");
					dto.playcount = rs.getInt("PLAYCOUNT");
					dto.userid = rs.getInt("USERID");
					backList.add(dto);
				}
			}
		} catch (SQLException e) {
			LOGGER.error("Could not read playback states for backup", e);
			return;
		}
		Path backup = Path.of(getBackupFilename());
		try {
			Path temporary = Files.createTempFile(backup.getParent(), "files-status-", ".tmp");
			try {
				om.writeValue(temporary.toFile(), backList);
				try {
					Files.move(temporary, backup, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
				} catch (AtomicMoveNotSupportedException e) {
					Files.move(temporary, backup, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(temporary);
			}
			LOGGER.info("Saved {} playback states to {}", backList.size(), backup);
		} catch (IOException e) {
			LOGGER.error("Could not write playback status backup", e);
		}
	}

	private Integer findExisting(String filename, Integer userid) {
		try (Connection c = mdb.getConnection(); PreparedStatement selectStatement = c.prepareStatement(STATUS_READ_EXISTING)) {
			selectStatement.setString(1, filename);
			selectStatement.setInt(2, userid);
			try (ResultSet rs = selectStatement.executeQuery()) {
				if (rs.next()) {
					Integer id = rs.getInt(1);
					return id;
				}
			}
		} catch (Exception e) {
			LOGGER.error("backup files status failed", e);
		}
		return null;
	}

	public void restore() {
		int updated = 0;
		try (Connection c = mdb.getConnection()) {
			List<FilesStatusDto> dtoList = om.readValue(new File(getBackupFilename()), STATUS_BACKUP_TYPE);
			for (FilesStatusDto dto : dtoList) {
				Integer id = findExisting(dto.filename, dto.userid);
				if (id != null) {
					try (PreparedStatement updateStatement = c.prepareStatement(STATUS_MERGE)) {
						setStatusParameters(updateStatement, dto);
						updateStatement.setInt(7, id);

						updateStatement.executeUpdate();
						updated++;
					} catch (SQLException e) {
						LOGGER.warn("restore files status failed for entry {} ", dto.filename, e);
					}
				} else {
					try (PreparedStatement updateStatement = c.prepareStatement(STATUS_INSERT)) {
						setStatusParameters(updateStatement, dto);

						updateStatement.executeUpdate();
						updated++;
					} catch (SQLException e) {
						LOGGER.warn("restore files status failed for entry {} ", dto.filename, e);
					}
				}
			}
		} catch (Exception e) {
			LOGGER.error("restore files status failed", e);
		}
		LOGGER.info("imported {} files status lines", updated);
	}

	/**
	 * Adds backed-up playback states that do not already exist. The caller manages the transaction.
	 */
	public int restoreMissing(Connection connection, Path backup) throws IOException, SQLException {
		List<FilesStatusDto> statuses = om.readValue(backup.toFile(), STATUS_BACKUP_TYPE);
		if (statuses == null || statuses.stream().anyMatch(status -> status == null || status.filename == null ||
			status.filename.isBlank() || status.userid == null || status.bookmark == null || status.isFullyPlayed == null ||
			status.lastPlaybackPos == null || status.playcount == null)) {
			throw new IOException("Invalid playback status backup");
		}
		int restored = 0;
		try (PreparedStatement statement = connection.prepareStatement(STATUS_INSERT_MISSING)) {
			for (FilesStatusDto status : statuses) {
				setStatusParameters(statement, status);
				restored += statement.executeUpdate();
			}
		}
		return restored;
	}

	private static void setStatusParameters(PreparedStatement statement, FilesStatusDto status) throws SQLException {
		statement.setInt(1, status.bookmark);
		statement.setString(2, status.filename);
		statement.setBoolean(3, status.isFullyPlayed);
		statement.setDouble(4, status.lastPlaybackPos);
		statement.setInt(5, status.playcount);
		statement.setInt(6, status.userid);
	}

	private String getBackupFilename() {
		String dir = FilenameUtils.concat(UmsConfiguration.getProfileDirectory(), "database_backup");
		File mydir = new File(dir);
		if (!mydir.exists()) {
			mydir.mkdirs();
		}
		String backupFilename = FilenameUtils.concat(dir, BACKUP_FILE_NAME);
		return backupFilename;
	}
}
