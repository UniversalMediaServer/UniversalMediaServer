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
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.pms.database.MediaDatabase;
import net.pms.database.MediaTableAudioMetadata;
import net.pms.database.MediaTableFiles;
import net.pms.database.MediaTableResourceRatings;
import net.pms.database.MediaTableStoreIds;
import net.pms.media.audio.metadata.DoubleRecordFilter;
import net.pms.media.audio.metadata.AlbumMetadata;
import net.pms.renderers.Renderer;
import net.pms.store.DbIdMediaType;
import net.pms.store.DbIdResourceLocator;
import net.pms.store.DbIdTypeAndIdent;
import net.pms.store.MediaStoreIds;
import net.pms.store.StoreResource;
import net.pms.store.AlbumThumbnailProvider;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.util.StringUtil;

/**
 * This StoreContainer implements support for RealFileDbId's database backed
 * IDs.
 */
public class VirtualFolderDbId extends LocalizedStoreContainer {

	private static final Logger LOGGER = LoggerFactory.getLogger(VirtualFolderDbId.class);

	private final DbIdTypeAndIdent typeIdent;

	// System update id the children were built at. -1 means never built.
	private long builtAtSystemUpdateId = -1;

	public VirtualFolderDbId(Renderer renderer, String i18nName, DbIdTypeAndIdent typeIdent) {
		super(renderer, i18nName, null);
		this.typeIdent = typeIdent;
		setId(typeIdent.toString());
	}

	/**
	 * This folder is a database query, and its result can only differ once something in the store was written.
	 */
	@Override
	public boolean isRefreshNeeded() {
		return builtAtSystemUpdateId != MediaStoreIds.getSystemUpdateId().getValue();
	}

	@Override
	public String getSystemName() {
		return this.typeIdent.toString();
	}

	/**
	 * The system name is the type prefix followed by an intrinsic identifier, for
	 * example $DBID$MUSICBRAINZALBUM$ and a MusicBrainz release id. That is
	 * globally unique and independent of the store tree, of the UI language and
	 * of any generated database id, so it must not be qualified with the ancestor
	 * names. This is what lets an album keep its rating across a database
	 * rebuild.
	 *
	 * @see net.pms.store.StoreResource GETRATINGKEY()
	 */
	@Override
	protected boolean hasGlobalRatingKey() {
		return true;
	}

	public String getMediaIdent() {
		return typeIdent.ident;
	}

	public DbIdMediaType getMediaType() {
		return typeIdent.type;
	}

	public DbIdTypeAndIdent getMediaTypeIdent() {
		return typeIdent;
	}

	public String getMediaTypeUclass() {
		return typeIdent.type.uclass;
	}

	@Override
	public DLNAThumbnailInputStream getThumbnailInputStream() throws IOException {
		DLNAThumbnailInputStream thumbnail = AlbumThumbnailProvider.getThumbnail(
			getAlbumThumbnailFiles(), renderer, this::getCachedAlbumThumbnailInputStream);
		return thumbnail != null ? thumbnail : super.getThumbnailInputStream();
	}

	protected DLNAThumbnailInputStream getCachedAlbumThumbnailInputStream() throws IOException {
		return null;
	}

	private List<File> getAlbumThumbnailFiles() {
		String column = switch (typeIdent.type) {
			case TYPE_ALBUM -> MediaTableAudioMetadata.TABLE_COL_ALBUM;
			case TYPE_MUSICBRAINZ_RECORDID -> MediaTableAudioMetadata.TABLE_COL_MBID_RECORD;
			case TYPE_DISCOGS_RELEASEID -> MediaTableAudioMetadata.TABLE_COL_DISCOGS_RELEASE_ID;
			case TYPE_PERSON_ALBUM_FILES -> "";
			default -> null;
		};
		List<File> files = new ArrayList<>();
		if (column == null || StringUtils.isBlank(typeIdent.ident)) {
			return files;
		}
		try (Connection connection = MediaDatabase.getConnectionIfAvailable()) {
			if (connection == null) {
				return files;
			}
			if (typeIdent.type == DbIdMediaType.TYPE_PERSON_ALBUM_FILES) {
				return MediaTableFiles.getFiles(connection, personAlbumFileSql(typeIdent));
			}
			String sql = "SELECT " + MediaTableFiles.TABLE_COL_FILENAME + " FROM " + MediaTableFiles.TABLE_NAME +
				MediaTableFiles.SQL_LEFT_JOIN_TABLE_AUDIO_METADATA + " WHERE " + MediaTableFiles.TABLE_COL_FORMAT_TYPE +
				" = 1 AND " + column + " = ?";
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				statement.setString(1, typeIdent.ident);
				try (ResultSet result = statement.executeQuery()) {
					while (result.next()) {
						files.add(new File(result.getString(1)));
					}
				}
			}
		} catch (SQLException e) {
			LOGGER.debug("Could not get album artwork: {}", e.getMessage());
		}
		return files;
	}

	@Override
	public void discoverChildren() {
		doRefreshChildren();
	}

	@Override
	public synchronized void doRefreshChildren() {
		Connection connection = null;
		try {
			connection = MediaDatabase.getConnectionIfAvailable();
			if (connection != null) {
				try (Statement statement = connection.createStatement()) {
					List<File> filesListFromDb = null;
					getChildren().clear();
					String sql;
					switch (typeIdent.type) {
						case TYPE_ALBUM -> {
							sql = String.format("SELECT " + MediaTableFiles.TABLE_COL_FILENAME + ", " + MediaTableFiles.TABLE_COL_ID +
									", " + MediaTableFiles.TABLE_COL_MODIFIED + " FROM " + MediaTableFiles.TABLE_NAME + " LEFT OUTER JOIN " +
									MediaTableAudioMetadata.TABLE_NAME + " ON " + MediaTableFiles.TABLE_COL_ID + " = " +
									MediaTableAudioMetadata.TABLE_COL_FILEID + " WHERE ( " + MediaTableFiles.TABLE_COL_FORMAT_TYPE +
									" = 1  AND  " + MediaTableAudioMetadata.TABLE_COL_ALBUM + " = '%s')", StringUtil.escapeSql(typeIdent.ident));
							if (LOGGER.isTraceEnabled()) {
								LOGGER.trace(String.format("SQL AUDIO-ALBUM : %s", sql));
							}
							try (ResultSet resultSet = statement.executeQuery(sql)) {
								filesListFromDb = new ArrayList<>();
								while (resultSet.next()) {
									filesListFromDb.add(new File(resultSet.getString("FILENAME")));
								}
							}
						}
						case TYPE_MUSICBRAINZ_RECORDID -> {
							if (StringUtils.isAllBlank(typeIdent.ident)) {
								LOGGER.debug("collecting all music albums having a musicBrainzId identifier ...");
								sql = "SELECT DISTINCT ON (MBID_RECORD) MBID_RECORD, " +
									MediaTableAudioMetadata.TABLE_COL_ALBUM + ", " + MediaTableAudioMetadata.TABLE_COL_GENRE + ", " +
									MediaTableAudioMetadata.TABLE_COL_ARTIST + ", " + MediaTableAudioMetadata.TABLE_COL_MEDIA_YEAR + " FROM " +
									MediaTableAudioMetadata.TABLE_NAME + " WHERE MBID_RECORD IS NOT NULL";
								if (LOGGER.isTraceEnabled()) {
									LOGGER.trace(String.format("SQL TYPE_MUSICBRAINZ_RECORDID : %s", sql));
								}
								try (ResultSet resultSet = statement.executeQuery(sql)) {
									while (resultSet.next()) {
										AlbumMetadata mbAlbum = new AlbumMetadata(resultSet.getString("MBID_RECORD"), null, resultSet.getString("ALBUM"),
											resultSet.getString("ARTIST"), Integer.toString(resultSet.getInt("MEDIA_YEAR")), resultSet.getString("GENRE"));
										addChild(new MusicAlbumFolder(renderer, mbAlbum));
									}
								} catch (Exception e) {
									LOGGER.error("Error in SQL : " + sql, e);
								}
							} else {
								LOGGER.debug("collecting musicBrainz album {}", typeIdent.toString());
								sql = String
									.format("SELECT " + MediaTableFiles.TABLE_COL_FILENAME + ", " + MediaTableAudioMetadata.TABLE_COL_MBID_TRACK +
											", " + MediaTableFiles.TABLE_COL_ID + ", " + MediaTableAudioMetadata.TABLE_COL_ALBUM + " FROM " +
											MediaTableFiles.TABLE_NAME + " LEFT OUTER JOIN " + MediaTableAudioMetadata.TABLE_NAME + " ON " +
											MediaTableFiles.TABLE_COL_ID + " = " + MediaTableAudioMetadata.TABLE_COL_FILEID + " " + "WHERE ( " +
											MediaTableFiles.TABLE_COL_FORMAT_TYPE + " = 1 and " + MediaTableAudioMetadata.TABLE_COL_MBID_RECORD +
											" = '%s' ) ORDER BY ID ", StringUtil.escapeSql(typeIdent.ident));
								if (LOGGER.isTraceEnabled()) {
									LOGGER.trace(String.format("SQL TYPE_MUSICBRAINZ_RECORDID : %s", sql));
								}
								try (ResultSet resultSet = statement.executeQuery(sql)) {
									filesListFromDb = new ArrayList<>();
									String lastUuidTrack = "";
									while (resultSet.next()) {
										// Find "best track" logic should be
										// optimized !!
										setName(resultSet.getString(MediaTableAudioMetadata.TABLE_COL_ALBUM));
										String currentUuidTrack = resultSet.getString("ID");
										if (!currentUuidTrack.equals(lastUuidTrack)) {
											lastUuidTrack = currentUuidTrack;
											filesListFromDb.add(new File(resultSet.getString("FILENAME")));
										}
									}
								} catch (Exception e) {
									LOGGER.error("Error in SQL : " + sql, e);
								}
							}
						}
						case TYPE_DISCOGS_RELEASEID -> {
							if (StringUtils.isAllBlank(typeIdent.ident)) {
								LOGGER.debug("collecting all music albums having a discogs identifier ...");
								sql = "SELECT DISTINCT ON (DISCOGS_RELEASE_ID) DISCOGS_RELEASE_ID, " +
									MediaTableAudioMetadata.TABLE_COL_ALBUM + ", " + MediaTableAudioMetadata.TABLE_COL_GENRE + ", " +
									MediaTableAudioMetadata.TABLE_COL_ARTIST + ", " + MediaTableAudioMetadata.TABLE_COL_MEDIA_YEAR + " FROM " +
									MediaTableAudioMetadata.TABLE_NAME + " WHERE DISCOGS_RELEASE_ID IS NOT NULL";
								if (LOGGER.isTraceEnabled()) {
									LOGGER.trace(String.format("SQL DISCOGS_RELEASE_ID : %s", sql));
								}
								try (ResultSet resultSet = statement.executeQuery(sql)) {
									while (resultSet.next()) {
										AlbumMetadata mbAlbum = new AlbumMetadata(null, resultSet.getLong("DISCOGS_RELEASE_ID"), resultSet.getString("ALBUM"),
											resultSet.getString("ARTIST"), Integer.toString(resultSet.getInt("MEDIA_YEAR")), resultSet.getString("GENRE"));
										addChild(new MusicAlbumFolder(renderer, mbAlbum));
									}
								} catch (Exception e) {
									LOGGER.error("Error in SQL : " + sql, e);
								}
							} else {
								LOGGER.debug("collecting songs for discogs album {}", typeIdent.toString());
								sql = String
									.format("SELECT " + MediaTableFiles.TABLE_COL_FILENAME + ", " + MediaTableAudioMetadata.TABLE_COL_MBID_TRACK +
											", " + MediaTableFiles.TABLE_COL_ID + ", " + MediaTableAudioMetadata.TABLE_COL_ALBUM + " FROM " +
											MediaTableFiles.TABLE_NAME + " LEFT OUTER JOIN " + MediaTableAudioMetadata.TABLE_NAME + " ON " +
											MediaTableFiles.TABLE_COL_ID + " = " + MediaTableAudioMetadata.TABLE_COL_FILEID + " " + "WHERE ( " +
											MediaTableFiles.TABLE_COL_FORMAT_TYPE + " = 1 and " + MediaTableAudioMetadata.TABLE_COL_DISCOGS_RELEASE_ID +
											" = %s ) ORDER BY ID ", typeIdent.ident);
								if (LOGGER.isTraceEnabled()) {
									LOGGER.trace(String.format("SQL TYPE_DISCOGS_RELEASEID : %s", sql));
								}
								try (ResultSet resultSet = statement.executeQuery(sql)) {
									filesListFromDb = new ArrayList<>();
									String lastUuidTrack = "";
									while (resultSet.next()) {
										// Find "best track" logic should be
										// optimized !!
										setName(resultSet.getString(MediaTableAudioMetadata.TABLE_COL_ALBUM));
										String currentUuidTrack = resultSet.getString("ID");
										if (!currentUuidTrack.equals(lastUuidTrack)) {
											lastUuidTrack = currentUuidTrack;
											filesListFromDb.add(new File(resultSet.getString("FILENAME")));
										}
									}
								} catch (Exception e) {
									LOGGER.error("Error in SQL : " + sql, e);
								}
							}
						}
						case TYPE_MYMUSIC_ALBUM -> {
							clearChildren();
							// Liked albums are the album containers rated with 5 stars in
							// RESOURCE_RATINGS. Their RESOURCE_KEY is the system name of the
							// album container, so the release id prefixed with its DBID type.
							// That key is independent of any generated id and survives a
							// database rebuild.
							sql = "SELECT DISTINCT ON (MBID_RELEASE, DISCOGS_RELEASE_ID) " +
								"    AM.DISCOGS_RELEASE_ID, " +
								"    AM.MBID_RECORD AS MBID_RELEASE, " +
								"    AM.ALBUM, " +
								"    AM.GENRE, " +
								"    AM.ARTIST, " +
								"    AM.MEDIA_YEAR " +
								"FROM AUDIO_METADATA AM " +
								"WHERE EXISTS ( " +
								"    SELECT 1 FROM " + MediaTableResourceRatings.TABLE_NAME + " RR " +
								"    WHERE RR.RESOURCE_KEY = '" + DbIdMediaType.TYPE_MUSICBRAINZ_RECORDID + "' || CAST(AM.MBID_RECORD AS VARCHAR) " +
								"      AND RR.RATING = " + MediaTableResourceRatings.RATING_LIKED + " " +
								") " +
								"OR EXISTS ( " +
								"    SELECT 1 FROM " + MediaTableResourceRatings.TABLE_NAME + " RR " +
								"    WHERE RR.RESOURCE_KEY = '" + DbIdMediaType.TYPE_DISCOGS_RELEASEID + "' || CAST(AM.DISCOGS_RELEASE_ID AS VARCHAR) " +
								"      AND RR.RATING = " + MediaTableResourceRatings.RATING_LIKED + " " +
								");";

							LOGGER.debug("VirtualFolderDbid TYPE_MYMUSIC_ALBUM.");
							DoubleRecordFilter filter = new DoubleRecordFilter();
							try (ResultSet resultSet = statement.executeQuery(sql)) {
								while (resultSet.next()) {
									String mbid = resultSet.getString("MBID_RELEASE");
									Long discogs = resultSet.getLong("DISCOGS_RELEASE_ID");
									filter.addAlbum(generateMusicAlbum(mbid, discogs, resultSet));
								}
								for (AlbumMetadata album : filter.getUniqueAlbumSet()) {
									MusicAlbumFolder albumFolder = new MusicAlbumFolder(renderer, album);
									addChild(albumFolder);
								}
							}
						}
						case TYPE_PERSON_ALL_FILES -> {
							sql = personAllFilesSql(typeIdent);
							if (LOGGER.isTraceEnabled()) {
								LOGGER.trace(String.format("SQL PERSON : %s", sql));
							}
							try (ResultSet resultSet = statement.executeQuery(sql)) {
								filesListFromDb = new ArrayList<>();
								while (resultSet.next()) {
									filesListFromDb.add(new File(resultSet.getString("FILENAME")));
								}
							}
						}
						case TYPE_PERSON_ALBUM -> {
							// Add all albums by a person
							sql = personAlbumSql(typeIdent);
							try (ResultSet resultSet = statement.executeQuery(sql)) {
								while (resultSet.next()) {
									String mbid = resultSet.getString("MBID_RELEASE");
									Long discogs = resultSet.getObject("DISCOGS_RELEASE_ID", Long.class);
									if (StringUtils.isNotBlank(mbid) || discogs != null) {
										addChild(new MusicAlbumFolder(renderer, generateMusicAlbum(mbid, discogs, resultSet)));
									} else {
										String album = resultSet.getString("ALBUM");
										String filesSql = personAllFilesSql(typeIdent) + " AND " + MediaTableAudioMetadata.TABLE_COL_ALBUM +
											" = '" + StringUtil.escapeSql(album) + "'";
										MediaLibraryFolder folder = new MediaLibraryFolderNamed(renderer, album,
											new String[]{filesSql}, new int[]{MediaLibraryFolder.FILES}, null);
										folder.setAudioAlbumDepth(0);
										addChild(folder);
									}
								}
							}
						}
						case TYPE_PERSON_ALBUM_FILES -> {
							sql = personAlbumFileSql(typeIdent);
							try (ResultSet resultSet = statement.executeQuery(sql)) {
								filesListFromDb = new ArrayList<>();
								while (resultSet.next()) {
									filesListFromDb.add(new File(resultSet.getString("FILENAME")));
								}
							}
						}
						case TYPE_PERSON, TYPE_PERSON_COMPOSER, TYPE_PERSON_CONDUCTOR, TYPE_PERSON_ALBUMARTIST -> {
							if (StringUtils.isAllBlank(typeIdent.ident)) {
								//
								// If no ident is given means we seek all known person in respect to its role.
								// This folder is filled lazy. Entries will be created after a user submits a search request.
								// Without any submitted search requests with hits this folder will stay empty.
								//
								VirtualFolderDbId root = DbIdResourceLocator.getPersonRoot(renderer, typeIdent.type);
								Long sourceId = root == null ? getLongId() : root.getLongId();
								sql = String.format("SELECT ID, NAME FROM " + MediaTableStoreIds.TABLE_NAME + " WHERE PARENT_ID = %s " +
									"AND name like '%s%s%%'", sourceId, DbIdMediaType.GENERAL_PREFIX, typeIdent.type.dbidPrefix);
								LOGGER.debug("All person Folder sql : {}", sql);
								try (ResultSet resultSet = statement.executeQuery(sql)) {
									while (resultSet.next()) {
										String name = resultSet.getString("NAME");
										LOGGER.debug("person name is : {}", name);
										DbIdTypeAndIdent tiPerson = new DbIdTypeAndIdent(typeIdent.type, name.substring(typeIdent.type.toString().length()));
										PersonFolder person = new PersonFolder(renderer, tiPerson.getIdentUnprefixed(), tiPerson);
										addChild(person);
										person.discoverChildren();
									}
								} catch (Exception e) {
									LOGGER.error("TYPE_PERSON, TYPE_PERSON_COMPOSER, TYPE_PERSON_CONDUCTOR, TYPE_PERSON_ALBUMARTIST", e);
								}
							} else {
								// We have a person folder which means, we need to add the two virtual folders "all files" and "by album".
								LOGGER.debug("Person {}", typeIdent.ident);
								if (this instanceof PersonFolder person) {
									person.discoverChildren();
								} else {
									LOGGER.warn("unknown folder type.");
								}
							}
						}
						case TYPE_FOLDER -> {
							StoreResource res = DbIdResourceLocator.getLibraryResourceFolder(renderer, typeIdent.toString());
							if (res != null) {
								addChild(res);
							}
						}
						default -> throw new RuntimeException("Unknown Type : " + typeIdent);
					}
					if (filesListFromDb != null) {
						renderer.getMediaStore().prepareResources(filesListFromDb);
						for (File file : filesListFromDb) {
							if (renderer.hasShareAccess(file)) {
								StoreResource sr = renderer.getMediaStore().createResourceFromFile(file);
								if (sr != null) {
									addChild(sr);
								} else {
									LOGGER.trace("createResourceFromFile has failed for {}", file);
								}
							} else {
								LOGGER.debug("renderer has no share access to resource {}", file.getAbsolutePath());
							}
						}
					}
				}
				builtAtSystemUpdateId = MediaStoreIds.getSystemUpdateId().getValue();
			} else {
				LOGGER.error("database not available !");
			}
		} catch (SQLException e) {
			LOGGER.warn("getLibraryResourceByDBID", e);
		} finally {
			MediaDatabase.close(connection);
		}
		sortChildrenIfNeeded();
	}

	private AlbumMetadata generateMusicAlbum(String mbid, Long discogs, ResultSet resultSet) throws SQLException {
		return new AlbumMetadata(mbid, discogs, resultSet.getString("ALBUM"),
				resultSet.getString("ARTIST"), Integer.toString(resultSet.getInt("MEDIA_YEAR")), resultSet.getString("GENRE"));
	}

	private static String personAlbumFileSql(DbIdTypeAndIdent typeAndIdent) {
		StringBuilder sb = new StringBuilder();

		sb.append("SELECT ").append(MediaTableFiles.TABLE_COL_FILENAME).append(", ").append(MediaTableFiles.TABLE_COL_ID).append(", ")
				.append(MediaTableFiles.TABLE_COL_MODIFIED).append(" FROM ").append(MediaTableFiles.TABLE_NAME).append(" LEFT OUTER JOIN ")
				.append(MediaTableAudioMetadata.TABLE_NAME).append(" ON ").append(MediaTableFiles.TABLE_COL_ID).append(" = ")
				.append(MediaTableAudioMetadata.TABLE_COL_FILEID).append(" ").append("WHERE (").append(MediaTableAudioMetadata.TABLE_COL_ALBUM)
				.append(" = '").append(StringUtil.escapeSql(typeAndIdent.getIdentUnprefixed())).append("') AND ( ");
		wherePartPersonByType(typeAndIdent, sb);
		sb.append(")");
		LOGGER.debug("personAlbumFilesSql : {}", sb.toString());
		return sb.toString();
	}

	private static String personAlbumSql(DbIdTypeAndIdent typeAndIdent) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT DISTINCT ON (").append(MediaTableAudioMetadata.TABLE_COL_ALBUM).append(")" + MediaTableAudioMetadata.TABLE_COL_ALBUM +
			", MBID_RECORD as MBID_RELEASE, DISCOGS_RELEASE_ID, " + MediaTableAudioMetadata.TABLE_COL_GENRE + ", " + MediaTableAudioMetadata.TABLE_COL_ARTIST +
			", " + MediaTableAudioMetadata.TABLE_COL_MEDIA_YEAR + " FROM ").append(MediaTableAudioMetadata.TABLE_NAME).append(" WHERE (");
		wherePartPersonByType(typeAndIdent, sb);
		sb.append(")");
		LOGGER.debug("personAlbumSql : {}", sb.toString());
		return sb.toString();
	}

	private static void wherePartPersonByType(DbIdTypeAndIdent typeAndIdent, StringBuilder sb) {
		String ident = StringUtil.escapeSql(typeAndIdent.getIdentUnprefixed());
		if (typeAndIdent.ident.startsWith(DbIdMediaType.PERSON_COMPOSER_PREFIX)) {
			sb.append(MediaTableAudioMetadata.TABLE_COL_COMPOSER);
			LOGGER.trace("WHERE PERSON COMPOSER");
		} else if (typeAndIdent.ident.startsWith(DbIdMediaType.PERSON_CONDUCTOR_PREFIX)) {
			sb.append(MediaTableAudioMetadata.TABLE_COL_CONDUCTOR);
			LOGGER.trace("WHERE PERSON CONDUCTOR");
		} else if (typeAndIdent.ident.startsWith(DbIdMediaType.PERSON_ALBUMARTIST_PREFIX)) {
			sb.append(MediaTableAudioMetadata.TABLE_COL_ALBUMARTIST);
			LOGGER.trace("WHERE PERSON ALBUMARTIST");
		} else {
			sb.append(MediaTableAudioMetadata.TABLE_COL_ARTIST);
			LOGGER.trace("WHERE PERSON ARTIST");
		}
		sb.append(" = '").append(ident).append("'");
	}

	private static String personAllFilesSql(DbIdTypeAndIdent typeAndIdent) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT ").append(MediaTableFiles.TABLE_COL_FILENAME).append(", ").append(MediaTableFiles.TABLE_COL_ID).append(", ")
				.append(MediaTableFiles.TABLE_COL_MODIFIED).append(" FROM ").append(MediaTableFiles.TABLE_NAME).append(" LEFT OUTER JOIN ")
				.append(MediaTableAudioMetadata.TABLE_NAME).append(" ON ").append(MediaTableFiles.TABLE_COL_ID).append(" = ")
				.append(MediaTableAudioMetadata.TABLE_COL_FILEID).append(" WHERE ( ");
		wherePartPersonByType(typeAndIdent, sb);
		sb.append(")");
		LOGGER.debug("personAllFilesSql : {}", sb.toString());
		return sb.toString();
	}

}
