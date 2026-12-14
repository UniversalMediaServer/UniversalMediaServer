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

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.dlna.DLNAThumbnail;
import net.pms.formats.FormatFactory;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.updateobject.AlbumArtUriHandler;
import net.pms.renderers.Renderer;
import net.pms.store.AlbumThumbnailProvider;
import net.pms.store.DbIdMediaType;
import net.pms.store.DbIdTypeAndIdent;
import net.pms.store.MediaInfoStore;
import net.pms.store.MediaStore;
import net.pms.store.StoreContainer;
import net.pms.store.ThumbnailSource;
import net.pms.store.ThumbnailStore;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AlbumArtworkIntegrationTest {
	@TempDir
	Path directory;
	private UmsConfiguration configuration;
	private Renderer renderer;

	@BeforeAll
	static void configure() {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
	}

	@BeforeEach
	void setup() throws Exception {
		configuration = new UmsConfiguration(false);
		configuration.getConfiguration().setProperty("folder_thumbnail_names", "folder.jpg, cover.jpg");
		PMS.setConfiguration(configuration);
		renderer = new Renderer((String) null) {
			private MediaStore store;
			@Override
			public boolean hasShareAccess(File file) {
				return file.toPath().startsWith(directory);
			}
			@Override
			public synchronized MediaStore getMediaStore() {
				if (store == null) {
					store = new MediaStore(this);
				}
				return store;
			}
			@Override
			public boolean isUseMediaInfo() {
				return false;
			}
		};
	}

	private static byte[] imageBytes(Color color) throws java.io.IOException {
		BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {
				image.setRGB(x, y, color.getRGB());
			}
		}
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		ImageIO.write(image, "png", bytes);
		return bytes.toByteArray();
	}

	private File cover(Path folder, String name, Color color) throws Exception {
		return Files.write(folder.resolve(name), imageBytes(color)).toFile();
	}

	private RealFile track(Path folder, String name) throws Exception {
		File file = Files.writeString(folder.resolve(name), "test audio").toFile();
		RealFile result = new RealFile(renderer, file);
		result.setFormat(FormatFactory.getAssociatedFormat(file.getName()));
		MediaInfo media = new MediaInfo();
		media.addAudioTrack(new MediaAudio());
		result.setMediaInfo(media);
		MediaInfoStore.storeMediaInfo(file.getAbsolutePath(), media);
		return result;
	}

	private static void assertColor(Color expected, InputStream stream) throws Exception {
		assertNotNull(stream);
		try (stream) {
			BufferedImage image = ImageIO.read(stream);
			assertNotNull(image);
			assertEquals(expected.getRGB(), image.getRGB(0, 0));
		}
	}

	@Test
	void realFolderAndVirtualFolderUseConfiguredOrderBeforeDiscovery() throws Exception {
		cover(directory, "folder.jpg", Color.RED);
		cover(directory, "cover.jpg", Color.BLUE);
		configuration.getConfiguration().setProperty("folder_thumbnail_names", "cover.jpg, folder.jpg");
		assertColor(Color.BLUE, new RealFolder(renderer, directory.toFile()).getThumbnailInputStream());
		VirtualFolder virtual = new VirtualFolder(renderer);
		virtual.addFile(directory.toFile());
		assertColor(Color.BLUE, virtual.getThumbnailInputStream());
	}

	@Test
	void audioInDatabaseContainerFindsItsPhysicalFolderCover() throws Exception {
		cover(directory, "CoVeR.JPG", Color.BLUE);
		RealFile track = track(directory, "01.flac");
		track.setParent(new StoreContainer(renderer, "Database album", null));
		assertColor(Color.BLUE, track.getThumbnailInputStream());
	}

	@Test
	void embeddedAudioArtWinsOverSidecarAndFolderArt() throws Exception {
		cover(directory, "folder.jpg", Color.RED);
		cover(directory, "01.png", Color.GREEN);
		RealFile track = track(directory, "01.flac");
		DLNAThumbnail embedded = DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE));
		track.getMediaInfo().setThumbnailId(ThumbnailStore.getTempId(embedded));
		track.getMediaInfo().setThumbnailSource(ThumbnailSource.EMBEDDED);
		assertColor(Color.BLUE, track.getThumbnailInputStream());
		track.setFormat(null);
		assertColor(Color.BLUE, track.getThumbnailInputStream());
	}

	@Test
	void sidecarAndAlternateDirectoryKeepPriorityOverFolderCover() throws Exception {
		cover(directory, "cover.jpg", Color.RED);
		Path alternate = Files.createDirectory(directory.resolve("alternate"));
		configuration.setAlternateThumbFolder(alternate.toString());
		cover(alternate, "01.FLAC.COVER.PNG", Color.BLUE);
		RealFile track = track(directory, "01.flac");
		assertColor(Color.BLUE, track.getThumbnailInputStream());
		cover(directory, "01.png", Color.GREEN);
		assertColor(Color.GREEN, track.getThumbnailInputStream());
	}

	@Test
	void albumSidecarsUseTheTracksOwnDirectoryAndTheAlternateDirectory() throws Exception {
		Path discOne = Files.createDirectory(directory.resolve("disc1"));
		Path discTwo = Files.createDirectory(directory.resolve("disc2"));
		Path alternate = Files.createDirectory(directory.resolve("alternate"));
		configuration.setAlternateThumbFolder(alternate.toString());
		cover(discOne, "cover.jpg", Color.RED);
		RealFile first = track(discOne, "01.flac");
		RealFile second = track(discTwo, "02.flac");
		RealFile third = track(discTwo, "03.flac");
		List<File> tracks = List.of(first.getFile(), second.getFile(), third.getFile());

		cover(discOne, "02.png", Color.RED);
		cover(alternate, "02.FLAC.COVER.PNG", Color.BLUE);
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(tracks, renderer));

		cover(discTwo, "02.PNG", Color.GREEN);
		assertColor(Color.GREEN, AlbumThumbnailProvider.getThumbnail(tracks, renderer));
	}

	@Test
	void mergedFolderDoesNotLeakAnotherAlbumsArtIntoTrack() throws Exception {
		Path first = Files.createDirectory(directory.resolve("first"));
		Path second = Files.createDirectory(directory.resolve("second"));
		File foreignCover = cover(first, "folder.jpg", Color.RED);
		cover(second, "cover.jpg", Color.BLUE);
		VirtualFolder merged = new VirtualFolder(renderer);
		merged.addFile(first.toFile());
		merged.addFile(second.toFile());
		merged.setPotentialCover(foreignCover);
		RealFile track = track(second, "01.flac");
		track.setParent(merged);
		assertColor(Color.BLUE, track.getThumbnailInputStream());
	}

	@Test
	void brokenPreferredImageFallsBackToNextCandidate() throws Exception {
		Files.writeString(directory.resolve("folder.jpg"), "broken image");
		cover(directory, "cover.jpg", Color.BLUE);
		assertColor(Color.BLUE, new RealFolder(renderer, directory.toFile()).getThumbnailInputStream());
		assertColor(Color.BLUE, track(directory, "01.flac").getThumbnailInputStream());
	}

	@Test
	void allAlbumCoversAreMetadataEvenWhenTheyAreNotSelected() throws Exception {
		for (String name : List.of("folder.jpg", "cover.jpg", "AlbumArtSmall.PNG")) {
			File image = cover(directory, name, Color.RED);
			assertNull(renderer.getMediaStore().createResourceFromFile(image));
			assertFalse(new RealFile(renderer, image).isValid());
			assertFalse(new RealFile(null, image).isValid(), name);
		}
		File photo = cover(directory, "holiday.jpg", Color.BLUE);
		assertNotNull(renderer.getMediaStore().createResourceFromFile(photo));
		assertTrue(new RealFile(null, photo).isValid());
	}

	@Test
	void virtualFolderRefreshDropsDeletedWinnerAndHidesAllCandidates() throws Exception {
		File first = cover(directory, "folder.jpg", Color.RED);
		File second = cover(directory, "cover.jpg", Color.BLUE);
		VirtualFolder folder = new VirtualFolder(renderer);
		folder.addFile(directory.toFile());
		folder.discoverChildren();
		assertEquals(first, folder.getPotentialCover());
		assertTrue(folder.getChildren().isEmpty());
		Files.delete(first.toPath());
		folder.doRefreshChildren();
		assertEquals(second, folder.getPotentialCover());
		Files.delete(second.toPath());
		folder.doRefreshChildren();
		assertNull(folder.getPotentialCover());
	}

	@Test
	void albumUsesEmbeddedArtFromAnyTrackBeforeExternalArt() throws Exception {
		cover(directory, "cover.jpg", Color.RED);
		RealFile first = track(directory, "01.flac");
		RealFile second = track(directory, "02.flac");
		DLNAThumbnail embedded = DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE));
		second.getMediaInfo().setThumbnailId(ThumbnailStore.getTempId(embedded));
		second.getMediaInfo().setThumbnailSource(ThumbnailSource.EMBEDDED);
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(List.of(first.getFile(), second.getFile()), renderer));
	}

	@Test
	void albumChecksAllPhysicalDirectoriesAndHonorsFilenamePriority() throws Exception {
		Path first = Files.createDirectory(directory.resolve("disc1"));
		Path second = Files.createDirectory(directory.resolve("disc2"));
		RealFile a = track(first, "01.flac");
		RealFile b = track(second, "02.flac");
		cover(first, "cover.jpg", Color.RED);
		cover(second, "folder.jpg", Color.BLUE);
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(List.of(b.getFile(), a.getFile()), renderer));
	}

	@Test
	void changingPreferencesRevealsNoLongerReservedImages() throws Exception {
		File cover = cover(directory, "cover.jpg", Color.BLUE);
		configuration.getConfiguration().setProperty("folder_thumbnail_names", "");
		assertNotNull(renderer.getMediaStore().createResourceFromFile(cover));
		assertTrue(UmsConfiguration.NEED_RENDERERS_MEDIA_STORE_RELOAD_FLAGS.contains("folder_thumbnail_names"));
	}
	@Test
	void realEmbeddedTagBeatsExternalCover() throws Exception {
		File file = Files.copy(net.pms.parsers.ParserTest.getTestFile("audio-mp3.mp3").toPath(),
			directory.resolve("tagged.mp3")).toFile();
		File image = cover(directory, "embedded.png", Color.BLUE);
		var audio = org.jaudiotagger.audio.AudioFileIO.read(file);
		audio.getTagOrCreateAndSetDefault().setField(org.jaudiotagger.tag.images.ArtworkFactory.createArtworkFromFile(image));
		audio.commit();
		MediaInfo media = new MediaInfo();
		media.addAudioTrack(new MediaAudio());
		DLNAThumbnail embedded = net.pms.parsers.JaudiotaggerParser.getThumbnail(media, file);
		assertNotNull(embedded);
		assertEquals(ThumbnailSource.EMBEDDED, media.getThumbnailSource());
		media.setThumbnailId(ThumbnailStore.getTempId(embedded));
		RealFile track = new RealFile(renderer, file);
		track.setFormat(FormatFactory.getAssociatedFormat(file.getName()));
		track.setMediaInfo(media);
		cover(directory, "cover.jpg", Color.RED);
		assertColor(Color.BLUE, track.getThumbnailInputStream());
	}

	@Test
	void databaseAlbumNodesFindCoversWithoutBrowsingChildren() throws Exception {
		net.pms.database.MediaDatabase.init();
		RealFile track = track(directory, "database.flac");
		cover(directory, "cover.jpg", Color.BLUE);
		String mbid = "00000000-0000-0000-0000-000000006453";
		String album = "Album's title";
		try (var connection = net.pms.database.MediaDatabase.getConnectionIfAvailable()) {
			assertNotNull(connection);
			long id;
			try (var insert = connection.prepareStatement(
				"INSERT INTO FILES (FILENAME, MODIFIED, FORMAT_TYPE) VALUES (?, ?, 1)", java.sql.Statement.RETURN_GENERATED_KEYS)) {
				insert.setString(1, track.getFile().getAbsolutePath());
				insert.setTimestamp(2, new java.sql.Timestamp(track.getFile().lastModified()));
				insert.executeUpdate();
				try (var keys = insert.getGeneratedKeys()) {
					assertTrue(keys.next());
					id = keys.getLong(1);
				}
			}
			try {
				try (var insert = connection.prepareStatement(
					"INSERT INTO AUDIO_METADATA (FILEID, ALBUM, MBID_RECORD, DISCOGS_RELEASE_ID) VALUES (?, ?, ?, 6453)")) {
					insert.setLong(1, id);
					insert.setString(2, album);
					insert.setString(3, mbid);
					insert.executeUpdate();
				}
				for (DbIdTypeAndIdent identity : List.of(
					new DbIdTypeAndIdent(DbIdMediaType.TYPE_MUSICBRAINZ_RECORDID, mbid),
					new DbIdTypeAndIdent(DbIdMediaType.TYPE_DISCOGS_RELEASEID, "6453"),
					new DbIdTypeAndIdent(DbIdMediaType.TYPE_ALBUM, album))) {
					var folder = new net.pms.store.container.MusicAlbumFolder(renderer, identity);
					assertTrue(folder.getChildren().isEmpty());
					assertColor(Color.BLUE, folder.getThumbnailInputStream());
					assertTrue(folder.getChildren().isEmpty());
				}
				var plain = new net.pms.store.container.MediaLibraryFolder(renderer, "ByAlbum",
					"SELECT FILENAME, MODIFIED FROM FILES WHERE ID = " + id,
					net.pms.store.container.MediaLibraryFolder.FILES);
				plain.setAudioAlbumDepth(0);
				assertColor(Color.BLUE, plain.getThumbnailInputStream());
			} finally {
				try (var delete = connection.prepareStatement("DELETE FROM FILES WHERE ID = ?")) {
					delete.setLong(1, id);
					delete.executeUpdate();
				}
			}
		}
	}

	@Test
	void albumDoesNotReadCoversFromUnsharedTracks() throws Exception {
		RealFile track = track(directory, "denied.flac");
		cover(directory, "cover.jpg", Color.BLUE);
		Renderer denied = new Renderer((String) null) {
			@Override
			public boolean hasShareAccess(File file) {
				return false;
			}
		};
		assertNull(AlbumThumbnailProvider.getThumbnail(List.of(track.getFile()), denied));
	}

	@Test
	void albumArchiveIsNotOverriddenByExternalCover() throws Exception {
		RealFile track = track(directory, "archive.flac");
		cover(directory, "cover.jpg", Color.RED);
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(List.of(track.getFile()), renderer,
			() -> net.pms.dlna.DLNAThumbnailInputStream.toThumbnailInputStream(imageBytes(Color.BLUE))));
		DLNAThumbnail embedded = DLNAThumbnail.toThumbnail(imageBytes(Color.GREEN));
		track.getMediaInfo().setThumbnailId(ThumbnailStore.getTempId(embedded));
		track.getMediaInfo().setThumbnailSource(ThumbnailSource.EMBEDDED);
		assertColor(Color.GREEN, AlbumThumbnailProvider.getThumbnail(List.of(track.getFile()), renderer,
			() -> net.pms.dlna.DLNAThumbnailInputStream.toThumbnailInputStream(imageBytes(Color.BLUE))));
	}

	@Test
	void flattenedFoldersRemoveCoversBeforeAzGrouping() throws Exception {
		configuration.setFlattenFolders(true);
		configuration.setATZLimit(1);
		Path first = Files.createDirectory(directory.resolve("first"));
		Path second = Files.createDirectory(directory.resolve("second"));
		cover(first, "cover.jpg", Color.RED);
		File preferred = cover(second, "folder.jpg", Color.BLUE);
		VirtualFolder folder = new VirtualFolder(renderer);
		folder.addFile(directory.toFile());
		folder.discoverChildren();
		assertEquals(preferred, folder.getPotentialCover());
		assertTrue(folder.getChildren().isEmpty());
	}


	@Test
	void defaultNamesHideUppercaseCoversAndRefreshClearsThem() throws Exception {
		configuration.getConfiguration().setProperty("folder_thumbnail_names", "");
		File image = cover(directory, "FOLDER.PNG", Color.BLUE);
		VirtualFolder folder = new VirtualFolder(renderer);
		folder.addFile(directory.toFile());
		folder.discoverChildren();
		assertEquals(image, folder.getPotentialCover());
		assertTrue(folder.getChildren().isEmpty());
		Files.delete(image.toPath());
		folder.doRefreshChildren();
		assertNull(folder.getPotentialCover());
	}

	@Test
	void corruptSidecarDoesNotBlockValidFolderArt() throws Exception {
		Files.writeString(directory.resolve("01.jpg"), "corrupt");
		cover(directory, "cover.jpg", Color.BLUE);
		assertColor(Color.BLUE, track(directory, "01.flac").getThumbnailInputStream());
	}

	@Test
	void playlistUsesOrderedFolderFallbackAfterItsOwnCover() throws Exception {
		File playlist = Files.writeString(directory.resolve("Mix.m3u8"), "#EXTM3U\n").toFile();
		Files.writeString(directory.resolve("folder.jpg"), "corrupt");
		cover(directory, "cover.jpg", Color.BLUE);
		PlaylistFolder folder = new PlaylistFolder(renderer, playlist);
		assertColor(Color.BLUE, folder.getThumbnailInputStream());
		cover(directory, "Mix.PNG", Color.GREEN);
		assertColor(Color.GREEN, folder.getThumbnailInputStream());
	}

	@Test
	void uppercaseSidecarIsHiddenWhenFolderIsBrowsed() throws Exception {
		File audio = directory.resolve("01.flac").toFile();
		File image = cover(directory, "01.FLAC.COVER.PNG", Color.RED);
		List<File> files = new java.util.ArrayList<>(List.of(audio, image));
		VirtualFolder.removeFileThumbnails(files, new java.util.HashSet<>(List.of(image)), java.util.Set.of(audio));
		assertEquals(List.of(audio), files);
	}


	private void indexTrack(RealFile track, String album, String artist, String mbid) throws Exception {
		net.pms.database.MediaDatabase.init();
		var metadata = new net.pms.media.audio.metadata.MediaAudioMetadata();
		metadata.setAlbum(album);
		metadata.setArtist(artist);
		metadata.setGenre("Regression");
		metadata.setMbidRecord(mbid);
		track.getMediaInfo().setAudioMetadata(metadata);
		net.pms.database.MediaTableFiles.insertOrUpdateData(track.getFile().getAbsolutePath(),
			track.getFile().lastModified(), net.pms.formats.Format.AUDIO, track.getMediaInfo());
	}

	private void removeIndexedTrack(RealFile track) throws Exception {
		try (var connection = net.pms.database.MediaDatabase.getConnectionIfAvailable();
			var statement = connection.prepareStatement("DELETE FROM FILES WHERE FILENAME = ?")) {
			statement.setString(1, track.getFile().getAbsolutePath());
			statement.executeUpdate();
		}
	}

	private StoreContainer findAlbum(StoreContainer group, String album, int depth) {
		if (group.getName().equals(album)) {
			return group;
		}
		if (depth == 0) {
			return null;
		}
		group.discoverChildren();
		for (var child : group.getChildren()) {
			if (child instanceof StoreContainer container) {
				StoreContainer found = findAlbum(container, album, depth - 1);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	@Test
	void allFourAudioLibraryGroupingsPropagateAlbumArtwork() throws Exception {
		RealFile track = track(directory, "grouped.flac");
		String album = "Regression album 6453";
		indexTrack(track, album, "Artist 6453", null);
		cover(directory, "cover.jpg", Color.BLUE);
		try {
			MediaLibrary library = new MediaLibrary(renderer);
			int checked = 0;
			for (var child : library.getAudioFolder().getChildren()) {
				if (List.of("ByAlbum", "ByArtistAlbum", "ByGenreArtistAlbum", "ByLetterArtistAlbum").contains(child.getSystemName())) {
					StoreContainer leaf = findAlbum((StoreContainer) child, album, 3);
					assertNotNull(leaf, child.getSystemName());
					assertTrue(leaf.getChildren().isEmpty());
					assertColor(Color.BLUE, leaf.getThumbnailInputStream());
					assertTrue(leaf.getChildren().isEmpty());
					checked++;
				}
			}
			assertEquals(4, checked);
		} finally {
			removeIndexedTrack(track);
		}
	}

	@Test
	void personAlbumsResolveWithAndWithoutReleaseIdentifiers() throws Exception {
		RealFile track = track(directory, "person.flac");
		String artist = "Artist's name 6453";
		String album = "Different album title 6453";
		cover(directory, "cover.jpg", Color.BLUE);
		for (String mbid : new String[]{null, "00000000-0000-0000-0000-000000006453"}) {
			indexTrack(track, album, artist, mbid);
			try {
				VirtualFolderDbId person = new VirtualFolderDbId(renderer, "ByAlbum",
					new DbIdTypeAndIdent(DbIdMediaType.TYPE_PERSON_ALBUM, artist));
				person.discoverChildren();
				assertEquals(1, person.getChildren().size());
				var leaf = (StoreContainer) person.getChildren().getFirst();
				assertEquals(album, leaf.getName());
				assertColor(Color.BLUE, leaf.getThumbnailInputStream());
			} finally {
				removeIndexedTrack(track);
			}
		}
	}

	@Test
	void databasePhotoListingExcludesReservedArtwork() throws Exception {
		File cover = cover(directory, "CoVeR.JPG", Color.BLUE);
		net.pms.database.MediaDatabase.init();
		Long id = net.pms.database.MediaTableFiles.getOrInsertFileId(cover.getAbsolutePath(), cover.lastModified(), net.pms.formats.Format.IMAGE);
		try {
			MediaLibraryFolder photos = new MediaLibraryFolder(renderer, "AllPhotos",
				"SELECT FILENAME, MODIFIED FROM FILES WHERE ID = " + id, MediaLibraryFolder.FILES);
			photos.discoverChildren();
			assertTrue(photos.getChildren().isEmpty());
		} finally {
			removeIndexedTrack(new RealFile(renderer, cover));
		}
	}

	@Test
	void albumDoesNotReadArchiveWhenEmbeddedCoverAlreadyExists() throws Exception {
		RealFile track = track(directory, "embedded.flac");
		track.getMediaInfo().setThumbnailId(ThumbnailStore.getTempId(DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE))));
		track.getMediaInfo().setThumbnailSource(ThumbnailSource.EMBEDDED);
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(List.of(track.getFile()), renderer, () -> {
			fail("Archive must not be loaded before embedded art");
			return null;
		}));
	}


	@Test
	void playlistWriterProtectsExactConfiguredFolderNames() throws Exception {
		File cover = cover(directory, "cover.jpg", Color.RED);
		File file = Files.writeString(directory.resolve("cover.m3u8"), "#EXTM3U\n").toFile();
		PlaylistFolder playlist = new PlaylistFolder(renderer, file);
		assertNull(playlist.writeCoverFile(DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE))));
		assertColor(Color.RED, Files.newInputStream(cover.toPath()));
	}

	@Test
	void reservedFolderCoverIsAPlaylistFallback() throws Exception {
		cover(directory, "cover.jpg", Color.RED);
		File file = Files.writeString(directory.resolve("cover.m3u8"), "#EXTM3U\n").toFile();
		PlaylistFolder playlist = new PlaylistFolder(renderer, file);
		assertColor(Color.RED, playlist.getThumbnailInputStream());

		MediaInfo media = new MediaInfo();
		media.setThumbnailSource(ThumbnailSource.USER);
		media.setThumbnailId(ThumbnailStore.getTempId(DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE))));
		MediaInfoStore.storeMediaInfo(playlist.getFileName(), media);
		assertColor(Color.BLUE, playlist.getThumbnailInputStream());
	}

	@Test
	void updatingPlaylistArtworkKeepsCoverOfDistinctCasePlaylist() throws Exception {
		File first = Files.writeString(directory.resolve("Mix.m3u8"), "#EXTM3U\n").toFile();
		File second = Files.writeString(directory.resolve("mix.pls"), "[playlist]\n").toFile();
		File firstCover = cover(directory, "Mix.GIF", Color.GREEN);
		File secondCover = cover(directory, "mix.jpg", Color.RED);
		PlaylistFolder firstPlaylist = new PlaylistFolder(renderer, first);
		PlaylistFolder secondPlaylist = new PlaylistFolder(renderer, second);

		assertNotNull(firstPlaylist.writeCoverFile(DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE))));
		assertFalse(firstCover.exists());
		assertTrue(secondCover.isFile());
		assertColor(Color.BLUE, firstPlaylist.getThumbnailInputStream());
		assertColor(Color.RED, secondPlaylist.getThumbnailInputStream());
	}

	@Test
	void playlistWriterDoesNotOverwriteADifferentBasenameThatAliasesItsDestination() throws Exception {
		File first = Files.writeString(directory.resolve("Mix.m3u8"), "#EXTM3U\n").toFile();
		File second = Files.writeString(directory.resolve("mix.pls"), "[playlist]\n").toFile();
		File secondCover = cover(directory, "mix.png", Color.RED);
		PlaylistFolder firstPlaylist = new PlaylistFolder(renderer, first);
		PlaylistFolder secondPlaylist = new PlaylistFolder(renderer, second);
		boolean aliases = Files.exists(directory.resolve("Mix.png"));

		File written = firstPlaylist.writeCoverFile(DLNAThumbnail.toThumbnail(imageBytes(Color.BLUE)));
		if (aliases) {
			assertNull(written);
		} else {
			assertNotNull(written);
			assertColor(Color.BLUE, firstPlaylist.getThumbnailInputStream());
		}
		assertColor(Color.RED, Files.newInputStream(secondCover.toPath()));
		assertColor(Color.RED, secondPlaylist.getThumbnailInputStream());
	}

	@Test
	void writingFolderArtworkKeepsUploadedFormatAndRemovesTheOldExtension() throws Exception {
		configuration.getConfiguration().setProperty("folder_thumbnail_names", "cover.jpg");
		File preferredCover = cover(directory, "Cover.JPG", Color.RED);
		File fallback = cover(directory, "folder.png", Color.GREEN);
		RealFolder folder = new RealFolder(renderer, directory.toFile());
		assertColor(Color.RED, folder.getThumbnailInputStream());
		byte[] upload = imageBytes(Color.BLUE);
		File written = folder.writeCoverFile(upload);

		assertEquals(directory.resolve("Cover.png").toFile(), written);
		assertArrayEquals(upload, Files.readAllBytes(written.toPath()));
		assertFalse(preferredCover.exists());
		assertColor(Color.BLUE, new RealFolder(renderer, directory.toFile()).getThumbnailInputStream());
		assertColor(Color.GREEN, Files.newInputStream(fallback.toPath()));
		assertFalse(new RealFile(renderer, written).isValid());
		VirtualFolder virtual = new VirtualFolder(renderer);
		virtual.addFile(directory.toFile());
		assertColor(Color.BLUE, virtual.getThumbnailInputStream());
		assertColor(Color.BLUE, AlbumThumbnailProvider.getThumbnail(List.of(track(directory, "01.flac").getFile()), renderer));
	}

	@Test
	void folderArtworkUploadStoresWebpBytesThroughUpdateObject() throws Exception {
		File old = cover(directory, "folder.jpg", Color.RED);
		String webp = "UklGRiIAAABXRUJQVlA4TBUAAAAvD8ADEA8w/xHzH4wRiOh/EAAAAAAA";
		var document = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().newDocument();
		var tags = document.createElement("tags");
		var artworkUri = document.createElement("albumArtURI");
		artworkUri.setTextContent("data:image/webp;base64," + webp);
		tags.appendChild(artworkUri);
		RealFolder folder = new RealFolder(renderer, directory.toFile());

		new AlbumArtUriHandler(folder, null, tags.getChildNodes()).handle();

		assertArrayEquals(Base64.getDecoder().decode(webp), Files.readAllBytes(directory.resolve("folder.webp")));
		assertFalse(old.exists());
		assertFalse(Files.exists(directory.resolve(".ums-folder-cover")));
	}

	@Test
	void writingFolderArtworkPreservesBothFilesWhenTheNewNameIsAlreadyTaken() throws Exception {
		File old = cover(directory, "folder.jpg", Color.RED);
		File occupied = cover(directory, "folder.png", Color.GREEN);
		RealFolder folder = new RealFolder(renderer, directory.toFile());
		assertThrows(java.nio.file.FileAlreadyExistsException.class, () -> folder.writeCoverFile(imageBytes(Color.BLUE)));
		assertColor(Color.RED, Files.newInputStream(old.toPath()));
		assertColor(Color.GREEN, Files.newInputStream(occupied.toPath()));
	}

	@Test
	void writingFolderArtworkCreatesAConventionalFileWhenNoCoverExists() throws Exception {
		RealFolder folder = new RealFolder(renderer, directory.toFile());
		File written = folder.writeCoverFile(imageBytes(Color.GREEN));
		assertEquals(directory.resolve("folder.png").toFile(), written);
		assertColor(Color.GREEN, folder.getThumbnailInputStream());
	}

	@Test
	void writingFolderArtworkReplacesTheDisplayedFallbackAfterAnInvalidFile() throws Exception {
		Path corrupt = Files.writeString(directory.resolve("folder.jpg"), "invalid image");
		File fallback = cover(directory, "cover.jpg", Color.RED);
		RealFolder folder = new RealFolder(renderer, directory.toFile());
		assertColor(Color.RED, folder.getThumbnailInputStream());

		File written = folder.writeCoverFile(imageBytes(Color.GRAY));
		assertEquals(directory.resolve("cover.png").toFile(), written);
		assertFalse(fallback.exists());
		assertColor(Color.GRAY, folder.getThumbnailInputStream());
		assertEquals("invalid image", Files.readString(corrupt));
	}
}
