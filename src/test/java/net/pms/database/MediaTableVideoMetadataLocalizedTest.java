package net.pms.database;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.sql.Connection;
import java.sql.DriverManager;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.video.metadata.VideoMetadataLocalized;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

public class MediaTableVideoMetadataLocalizedTest {
	@Test
	public void cacheOnlyForVisibleSeriesAndFiles() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
		String url = "jdbc:h2:mem:localized_metadata";
		Logger logger = (Logger) LoggerFactory.getLogger(MediaTableVideoMetadataLocalized.class);
		Level previous = logger.getLevel();
		ListAppender<ILoggingEvent> errors = new ListAppender<>();
		errors.start();
		logger.addAppender(errors);
		logger.setLevel(Level.ERROR);
		try (Connection scanner = DriverManager.getConnection(url);
			Connection worker = DriverManager.getConnection(url);
			var statement = scanner.createStatement()) {
			MediaTableTablesVersions.checkTable(scanner);
			MediaTableTVSeries.checkTable(scanner);
			statement.execute("CREATE TABLE VIDEO_METADATA(FILEID BIGINT PRIMARY KEY, TVSERIESID BIGINT)");
			MediaTableVideoMetadataLocalized.checkTable(scanner);

			scanner.setAutoCommit(false);
			Long id = MediaTableTVSeries.set(scanner, "Series", 2020);
			assertNotNull(id);
			lookup(worker, id, true);
			assertTrue(MediaTableVideoMetadataLocalized.getAllVideoMetadataLocalized(worker, id, true).isEmpty());

			scanner.commit();
			lookup(worker, id, true);
			assertNotNull(lookup(worker, id, true));
			lookup(worker, id, false);
			assertTrue(MediaTableVideoMetadataLocalized.getAllVideoMetadataLocalized(worker, id, false).isEmpty());

			MediaTableTVSeries.cleanup(scanner);
			statement.execute("INSERT INTO VIDEO_METADATA(FILEID) VALUES (" + id + ")");
			scanner.commit();
			lookup(worker, id, true);
			assertTrue(MediaTableVideoMetadataLocalized.getAllVideoMetadataLocalized(worker, id, true).isEmpty());
			lookup(worker, id, false);
			assertNotNull(lookup(worker, id, false));
			assertTrue(errors.list.isEmpty(), errors.list::toString);
		} finally {
			logger.setLevel(previous);
			logger.detachAppender(errors);
			errors.stop();
		}
	}

	private static VideoMetadataLocalized lookup(Connection worker, Long id, boolean series) {
		return MediaTableVideoMetadataLocalized.getVideoMetadataLocalized(worker, id, series, "en-gb", null, series ? "tv" : "movie", null, null, null);
	}
}
