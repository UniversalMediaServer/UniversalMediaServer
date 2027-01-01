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
package net.pms.store.container;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.configuration.RendererConfigurations;
import net.pms.configuration.UmsConfiguration;
import net.pms.configuration.sharedcontent.FolderContent;
import net.pms.configuration.sharedcontent.SharedContentArray;
import net.pms.configuration.sharedcontent.SharedContentConfiguration;
import net.pms.database.MediaDatabase;
import net.pms.database.MediaTableFiles;
import net.pms.database.MediaTableTVSeries;
import net.pms.database.MediaTableVideoMetadata;
import net.pms.database.MediaTableVideoMetadataGenres;
import net.pms.formats.Format;
import net.pms.media.MediaInfo;
import net.pms.media.video.metadata.ApiStringArray;
import net.pms.media.video.metadata.MediaVideoMetadata;
import net.pms.parsers.Parser;
import net.pms.renderers.Renderer;
import net.pms.store.StoreContainer;
import net.pms.store.item.MediaLibraryTvEpisode;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaLibraryFolderTest {
	@TempDir
	Path temp;

	private SharedContentArray originalSharedContent;
	private Long tvSeriesId;

	@BeforeEach
	void initialize() throws Exception {
		PMS.get();
		PMS.setConfiguration(new UmsConfiguration(false));
		RendererConfigurations.loadRendererConfigurations();
		MediaDatabase.init();
		try (Connection connection = MediaDatabase.get().getConnection()) {
			MediaDatabase.dropAllTables(connection);
		}
		MediaDatabase.get().checkTables(true);

		originalSharedContent = SharedContentConfiguration.getSharedContentArray();
		SharedContentArray contents = new SharedContentArray();
		contents.add(new FolderContent(temp.toFile(), false, false));
		SharedContentConfiguration.updateSharedContent(contents, false);
	}

	@AfterEach
	void restoreSharedContent() {
		SharedContentConfiguration.updateSharedContent(originalSharedContent, false);
	}

	@Test
	void episodesWithDatesAreSortedByDate() throws Exception {
		addEpisode(2025, "03/18");
		addEpisode(2025, "03/17");
		addEpisode(2025, "03/04");
		addEpisode(2025, "02/27");

		StoreContainer tvShows = open(new MediaLibrary(new Renderer("test")), "Video", "TvShows");
		assertEquals(List.of("2025 02-27", "2025 03-04", "2025 03-17", "2025 03-18"), getEpisodes(open(tvShows, "tv_series_" + tvSeriesId)));
	}

	@Test
	void episodesOfSeveralYearsAreSortedByDate() throws Exception {
		addEpisode(2025, "03/18");
		addEpisode(2024, "12/31");
		addEpisode(2025, "02/27");
		addEpisode(2024, "03/05");
		List<String> sorted = List.of("2024 03-05", "2024 12-31", "2025 02-27", "2025 03-18");

		StoreContainer tvSeries = open(new MediaLibrary(new Renderer("test")), "Video", "TvShows", "tv_series_" + tvSeriesId);
		assertEquals(sorted, getEpisodes(tvSeries));
		assertEquals(sorted.subList(2, 4), getEpisodes(open(tvSeries, "2025")));
	}

	@Test
	void filteredEpisodesAreSortedBySeason() throws Exception {
		addEpisode(2, "01");
		addEpisode(1, "02");
		addEpisode(2, "02");
		addEpisode(1, "01");

		StoreContainer tvShows = open(new MediaLibrary(new Renderer("test")), "Video", "TvShows");
		for (String filter : List.of("Genres", "Rated", "Released")) {
			StoreContainer values = open(tvShows, "FilterByInformation", filter);
			String value = values.getChildren().get(0).getSystemName();
			assertEquals(List.of("1 01", "1 02", "2 01", "2 02"), getEpisodes(open(values, value, "tv_series_" + tvSeriesId)), filter);
		}
	}

	@Test
	void halfEpisodesAreSortedAfterTheirEpisode() throws Exception {
		addEpisode(1, "10 5");
		addEpisode(1, "10");
		addEpisode(1, "07.5");
		addEpisode(1, "7");
		addEpisode(1, "08-09");

		StoreContainer tvShows = open(new MediaLibrary(new Renderer("test")), "Video", "TvShows");
		assertEquals(List.of("1 7", "1 07.5", "1 08-09", "1 10", "1 10 5"), getEpisodes(open(tvShows, "tv_series_" + tvSeriesId)));
	}

	private void addEpisode(int season, String episode) throws Exception {
		File file = Files.createFile(temp.resolve(season + " " + episode.replace('/', '-') + ".mkv")).toFile();
		MediaVideoMetadata metadata = new MediaVideoMetadata();
		metadata.setIsTvEpisode(true);
		metadata.setTvSeason(season);
		metadata.setTvEpisodeNumber(episode);
		MediaInfo mediaInfo = new MediaInfo();
		// The files are empty, so they must not be parsed again
		mediaInfo.setMediaParser(Parser.MANUAL_PARSER);
		mediaInfo.setContainer(FormatConfiguration.MKV);
		mediaInfo.setVideoMetadata(metadata);
		try (Connection connection = MediaDatabase.get().getConnection()) {
			tvSeriesId = MediaTableTVSeries.set(connection, "Universal Media Server", null);
			metadata.setTvSeriesId(tvSeriesId);
			ApiStringArray genres = new ApiStringArray();
			genres.add("Comedy");
			MediaTableVideoMetadataGenres.set(connection, null, genres, tvSeriesId);
			MediaTableFiles.insertOrUpdateData(connection, file.getAbsolutePath(), file.lastModified(), Format.VIDEO, mediaInfo);
			MediaTableVideoMetadata.insertVideoMetadata(connection, file.getAbsolutePath(), file.lastModified(), mediaInfo);
		}
	}

	private static StoreContainer open(StoreContainer container, String... names) {
		for (String name : names) {
			container = (StoreContainer) container.getChildren().stream().filter(child -> name.equals(child.getSystemName())).findFirst().orElseThrow();
			container.discoverChildren();
		}
		return container;
	}

	private static List<String> getEpisodes(StoreContainer container) {
		return container.getChildren().stream()
			.filter(MediaLibraryTvEpisode.class::isInstance)
			.map(child -> child.getName().replace(".mkv", ""))
			.toList();
	}
}
