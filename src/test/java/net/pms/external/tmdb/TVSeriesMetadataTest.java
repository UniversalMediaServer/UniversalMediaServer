package net.pms.external.tmdb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.universalmediaserver.tmdbapi.schema.tv.TvDetailsSchema;
import java.util.UUID;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.database.MediaDatabase;
import net.pms.database.MediaTableTVSeries;
import net.pms.database.MediaTableVideoMetadataLocalized;
import org.junit.jupiter.api.Test;

class TVSeriesMetadataTest {
	@Test
	void newSeriesIsVisibleToTheTranslationWorkerBeforeTheEpisodeTransactionFinishes() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		var configuration = new UmsConfiguration(false);
		configuration.setExternalNetwork(false);
		configuration.setLanguage("en-US");
		PMS.setConfiguration(configuration);
		MediaDatabase.init();
		String title = "Series " + UUID.randomUUID();
		var details = new Gson().fromJson("""
			{"name":"%s","id":12345,"first_air_date":"2020-01-01","number_of_episodes":1,
			"number_of_seasons":1,"vote_count":1,"overview":"Series overview"}
			""".formatted(title), TvDetailsSchema.class);

		try (var writer = MediaDatabase.get().getConnection(); var worker = MediaDatabase.get().getConnection()) {
			writer.setAutoCommit(false);
			var series = TMDB.setTvShowMetadata(writer, details);
			assertNotNull(series);
			Long id = series.getTvSeriesId();
			try {
				var saved = MediaTableTVSeries.getTvSeriesMetadata(worker, id);
				assertNotNull(saved);
				assertEquals(12345L, saved.getTmdbId());
				assertEquals("Series overview", saved.getOverview());

				MediaTableVideoMetadataLocalized.getVideoMetadataLocalized(worker, id, true, "de", null, "tv", 12345L, null, null);
				assertTrue(MediaTableVideoMetadataLocalized.getAllVideoMetadataLocalized(worker, id, true).containsKey("de"));
			} finally {
				writer.rollback();
				try (var delete = worker.prepareStatement("DELETE FROM TV_SERIES WHERE ID = ?")) {
					delete.setLong(1, id);
					delete.executeUpdate();
				}
			}
		}
	}
}
