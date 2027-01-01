/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is free software; you can redistribute it and/or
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
package net.pms.network.webguiserver.servlets;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import jakarta.servlet.AsyncContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.nio.file.Files;
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.database.MediaDatabase;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.encoders.FFmpegHlsVideo;
import net.pms.encoders.HlsHelper;
import net.pms.encoders.ImageEngine;
import net.pms.external.tmdb.TMDB;
import net.pms.formats.Format;
import net.pms.formats.v2.SubtitleType;
import net.pms.iam.Account;
import net.pms.iam.AuthService;
import net.pms.iam.Permissions;
import net.pms.image.BufferedImageFilterChain;
import net.pms.image.Image;
import net.pms.image.ImageFormat;
import net.pms.image.ImageInfo;
import net.pms.image.ImagesUtil;
import net.pms.io.OutputParams;
import net.pms.io.ProcessWrapper;
import net.pms.media.MediaInfo;
import net.pms.media.subtitle.MediaSubtitle;
import net.pms.media.video.metadata.MediaVideoMetadata;
import net.pms.media.video.metadata.TvSeasonMetadata;
import net.pms.media.video.metadata.TvSeriesMetadata;
import net.pms.network.HTTPResource;
import net.pms.network.mediaserver.MediaServer;
import net.pms.network.StartStopListener;
import net.pms.network.webguiserver.GuiHttpServlet;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.WebGuiRenderer;
import net.pms.store.MediaStatusStore;
import net.pms.store.MediaStoreIds;
import net.pms.store.StoreContainer;
import net.pms.store.StoreItem;
import net.pms.store.StoreResource;
import net.pms.store.container.CodeEnter;
import net.pms.store.container.MediaLibraryFolder;
import net.pms.store.container.MediaLibraryTvSeason;
import net.pms.store.container.MediaLibraryTvSeries;
import net.pms.store.container.RealFolder;
import net.pms.store.container.TranscodeVirtualFolder;
import net.pms.store.item.MediaLibraryTvEpisode;
import net.pms.store.item.RealFile;
import net.pms.store.item.VirtualVideoAction;
import net.pms.store.utils.StoreResourceSorter;
import net.pms.util.ByteRange;
import net.pms.util.CodecUtil;
import net.pms.util.FileUtil;
import net.pms.util.FullyPlayed;
import net.pms.util.Iso639;
import net.pms.util.PropertiesUtil;
import net.pms.util.UMSUtils;
import net.pms.util.SubtitleUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(name = "PlayerApiServlet", urlPatterns = {"/v1/api/player"}, displayName = "Player Api Servlet")
public class PlayerApiServlet extends GuiHttpServlet {

	private static final Logger LOGGER = LoggerFactory.getLogger(PlayerApiServlet.class);

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			String path = req.getPathInfo();
			if (path.equals("/")) {
				Account account = AuthService.getPlayerAccountLoggedIn(req);
				if (account == null) {
					respondUnauthorized(req, resp);
				} else if (!account.havePermission(Permissions.WEB_PLAYER_BROWSE)) {
					respondForbidden(req, resp);
				} else {
					String uuid = ConnectedRenderers.getRandomUUID();
					respond(req, resp, "{\"uuid\":\"" + uuid + "\"}", 200, "application/json");
				}
			} else if (path.startsWith("/thumbnail/")) {
				sendThumbnail(req, resp);
			} else if (path.startsWith("/image/")) {
				sendImageMedia(req, resp);
			} else if (path.startsWith("/raw/")) {
				sendRawMedia(req, resp, false);
			} else if (path.startsWith("/download/")) {
				sendDownloadMedia(req, resp);
			} else if (path.startsWith("/media/")) {
				sendMedia(req, resp);
			} else {
				LOGGER.trace("PlayerApiServlet request not available : {}", path);
				respondNotFound(req, resp);
			}
		} catch (RuntimeException e) {
			LOGGER.error("RuntimeException in PlayerApiServlet: {}", e.getMessage());
			LOGGER.trace("{}", e);
			respondInternalServerError(req, resp);
		}
	}

	/**
	 * @return the logged in user ID, or 0
	 */
	protected static int getLoggedInUserId(HttpServletRequest req) {
		int userId;
		Account account = AuthService.getAccountLoggedIn(req);
		if (account == null) {
			userId = 0;
		} else {
			userId = account.getUser().getId();
			if (userId == Integer.MAX_VALUE) {
				userId = 0;
			}
		}
		return userId;
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			JsonObject requestBody = getJsonObjectFromBody(req);
			if (!requestBody.has("uuid")) {
				respondBadRequest(req, resp);
				return;
			}
			String uuid = requestBody.get("uuid").getAsString();
			WebGuiRenderer renderer = getRenderer(req, uuid);
			if (renderer == null) {
				respondUnauthorized(req, resp);
				return;
			}

			if (
				!renderer.havePermission(Permissions.WEB_PLAYER_BROWSE) ||
				renderer.getAccountUserId() != getLoggedInUserId(req)
			) {
				respondForbidden(req, resp);
				return;
			}

			renderer.setActive(true);
			var path = req.getPathInfo();
			switch (path) {
				case "/browse" -> {
					if (requestBody.has("id")) {
						String id = requestBody.get("id").getAsString();
						String search = requestBody.has("search") ? requestBody.get("search").getAsString() : null;
						String lang = requestBody.has("lang") ? requestBody.get("lang").getAsString() : null;
						JsonObject browse = getBrowsePage(renderer, id, search, lang);
						if (browse != null) {
							respond(req, resp, browse.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/logout" -> {
					ConnectedRenderers.removeWebPlayerRenderer(uuid);
					Cookie tokenCookie = AuthService.getAuthCookie("", req.isSecure(), true);
					resp.addCookie(tokenCookie);
					respond(req, resp, "{}", 200, "application/json");
				}
				case "/play" -> {
					if (requestBody.has("id")) {
						String id = requestBody.get("id").getAsString();
						String lang = requestBody.has("lang") ? requestBody.get("lang").getAsString() : null;
						JsonObject play = getPlayPage(renderer, id, lang);
						if (play != null) {
							respond(req, resp, play.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/edit" -> {
					if (!renderer.havePermission(Permissions.WEB_PLAYER_EDIT)) {
						respondForbidden(req, resp);
					} else if (!TMDB.isReady()) {
						respondNotFound(req, resp);
					} else if (requestBody.has("id")) {
						String id = requestBody.get("id").getAsString();
						JsonObject edit = getEditData(renderer, id);
						if (edit != null) {
							respond(req, resp, edit.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/findMetadata" -> {
					if (!renderer.havePermission(Permissions.WEB_PLAYER_EDIT)) {
						respondForbidden(req, resp);
					} else if (!TMDB.isReady()) {
						respondNotFound(req, resp);
					} else if (
						requestBody.has("id") &&
						!requestBody.get("id").isJsonNull() &&
						requestBody.has("media_type") &&
						!requestBody.get("media_type").isJsonNull() &&
						requestBody.has("search") &&
						!requestBody.get("search").isJsonNull()
					) {
						String id = requestBody.get("id").getAsString();
						String mediaType = requestBody.get("media_type").getAsString();
						String search = requestBody.get("search").getAsString();
						Integer year = null;
						if (requestBody.has("year") && !requestBody.get("year").isJsonNull()) {
							try {
								year = requestBody.get("year").getAsInt();
							} catch (NumberFormatException e) {
								//empty string
							}
						}
						String lang = requestBody.has("lang") && !requestBody.get("lang").isJsonNull() ? requestBody.get("lang").getAsString() : null;
						JsonArray editResults = getMetadataResults(renderer, id, mediaType, search, year, lang);
						if (editResults != null) {
							respond(req, resp, editResults.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/setMetadata" -> {
					if (!renderer.havePermission(Permissions.WEB_PLAYER_EDIT)) {
						respondForbidden(req, resp);
					} else if (!TMDB.isReady()) {
						respondNotFound(req, resp);
					} else if (
						requestBody.has("id") &&
						!requestBody.get("id").isJsonNull() &&
						requestBody.has("tmdb_id") &&
						!requestBody.get("tmdb_id").isJsonNull() &&
						requestBody.has("media_type") &&
						!requestBody.get("media_type").isJsonNull()
					) {
						String id = requestBody.get("id").getAsString();
						Long tmdbId = requestBody.get("tmdb_id").getAsLong();
						String mediaType = requestBody.get("media_type").getAsString();
						//Long episode = requestBody.has("episode") && !requestBody.get("episode").isJsonNull() ? requestBody.get("episode").getAsLong() : null;
						//Long season = requestBody.has("season") && !requestBody.get("season").isJsonNull() ? requestBody.get("season").getAsLong() : null;
						boolean changed = setMetadata(renderer, id, tmdbId, mediaType);
						if (changed) {
							respond(req, resp, "{}", 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/setFullyPlayed" -> {
					if (
						requestBody.has("id") &&
						!requestBody.get("id").isJsonNull() &&
						requestBody.has("fullyPlayed") &&
						!requestBody.get("fullyPlayed").isJsonNull()
					) {
						String id = requestBody.get("id").getAsString();
						boolean fullyPlayed = requestBody.get("fullyPlayed").getAsBoolean();

						int userId = getLoggedInUserId(req);
						boolean changed = setFullyPlayed(renderer, id, fullyPlayed, userId);
						if (changed) {
							respond(req, resp, "{}", 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/show" -> {
					if (requestBody.has("id")) {
						String id = requestBody.get("id").getAsString();
						String lang = requestBody.has("lang") ? requestBody.get("lang").getAsString() : null;
						JsonObject show = getShowPage(renderer, id, lang);
						if (show != null) {
							respond(req, resp, show.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				case "/getMediaInfo" -> {
					if (requestBody.has("id")) {
						String id = requestBody.get("id").getAsString();
						JsonObject mediaInfo = getMediaInfo(renderer, id);
						if (mediaInfo != null) {
							respond(req, resp, mediaInfo.toString(), 200, "application/json");
							return;
						}
					}
					respondBadRequest(req, resp);
				}
				default -> {
					LOGGER.trace("PlayerApiServlet request not available : {}", path);
					respondNotFound(req, resp);
				}
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Exception in PlayerApiServlet: {}", e.getMessage());
			LOGGER.trace("{}", e);
			respondInternalServerError(req, resp);
		} catch (InterruptedException e) {
			respondInternalServerError(req, resp);
			Thread.currentThread().interrupt();
		}
	}

	private static synchronized WebGuiRenderer getRenderer(HttpServletRequest req, String uuid) {
		Account account = AuthService.getPlayerAccountLoggedIn(req);
		if (account == null) {
			return null;
		}

		ConnectedRenderers.RENDERER_LOCK.lock();
		try {
			if (ConnectedRenderers.hasWebPlayerRenderer(uuid)) {
				return ConnectedRenderers.getWebPlayerRenderer(uuid);
			}
			if (ConnectedRenderers.isValidUUID(uuid)) {
				createRenderer(req, uuid);
				if (ConnectedRenderers.hasWebPlayerRenderer(uuid)) {
					return ConnectedRenderers.getWebPlayerRenderer(uuid);
				}
			}
		} finally {
			ConnectedRenderers.RENDERER_LOCK.unlock();
		}
		return null;
	}

	private static void createRenderer(HttpServletRequest req, String uuid) {
		Account account = AuthService.getPlayerAccountLoggedIn(req);
		if (account == null || !account.havePermission(Permissions.WEB_PLAYER_BROWSE)) {
			return;
		}
		try {
			String userAgent = req.getHeader("User-agent");
			String langs = getRequestLanguages(req);
			int id = account.getUser().getId();
			WebGuiRenderer renderer = new WebGuiRenderer(uuid, id, userAgent, langs);
			renderer.associateIP(getInetAddress(req));
			renderer.setActive(true);
			ConnectedRenderers.addWebPlayerRenderer(renderer);
			LOGGER.debug("Created web gui renderer for " + renderer.getRendererName());
		} catch (ConfigurationException ex) {
			LOGGER.warn("Error in loading configuration of WebPlayerRenderer", ex);
		} catch (InterruptedException ex) {
			LOGGER.error("Timeout Exception", ex);
			Thread.currentThread().interrupt();
		} catch (Exception ex) {
			LOGGER.error("Exception creating WebRenderer", ex);
		}
	}

	/**
	 * @param folderName
	 * @param [default] optional change the default icon from "folder"
	 * @return a Tabler icon that matches the folder name
	 */
	private static String getIconNameFromFolderName(String folderName, String defaultIconName) {
		if (folderName.startsWith("i18n@")) {
			folderName = folderName.substring(5);
		}

		if (defaultIconName == null) {
			defaultIconName = "folder";
		}

		// Some of these are dynamic folders we supply, others are guesses at common folder names users will have
		return switch (folderName) {
			case ".." ->
				"back";
			case "#--TRANSCODE--#" ->
				"settings";
			case "3dMovies" ->
				"badge-3d";
			case "4kVideos" ->
				"badge-4k";
			case "Audio" ->
				"audio";
			case "ByDate" ->
				"calendar";
			case "DvdImages" ->
				"disc";
			case "FilterByInformation" ->
				"info-square";
			case "FilterByProgress" ->
				"loader-2";
			case "HdVideos" ->
				"badge-hd";
			case "InProgress" ->
				"loader-2";
			case "MostPlayed" ->
				"heart";
			case "Movies" ->
				"movie";
			case "Music" ->
				"audio";
			case "Photo" ->
				"image";
			case "RecentlyAdded" ->
				"calendar";
			case "RecentlyPlayed" ->
				"eye";
			case "SdVideos" ->
				"badge-sd";
			case "TvShows" ->
				"device-tv";
			case "Unsorted" ->
				"shuffle";
			case "Video" ->
				"movie";
			case "Web" ->
				"world-www";
			case "YouTube" ->
				"brand-youtube";
			case "YouTube Channels" ->
				"brand-youtube";
			default ->
				defaultIconName;
		};
	}

	/**
	 * Display folders as thumbnails instead of down the left side if:
	 * - The parent is TV Shows, or
	 * - This is a filtered metadata folder within TV shows, or
	 * - This is Recommendations, or
	 * - This is Continue Watching
	 *
	 * Keep it in sync with the similar method below.
	 *
	 * @return whether to display folders as thumbnails on the web interface
	 *         vs. displaying them in the left nav
	 */
	private static Boolean isDisplayFoldersAsThumbnails(StoreResource resource) {
		return resource.getParent().getSystemName().equals("TvShows") ||
			resource.getParent().getSystemName().equals("Recommendations") ||
			resource.getParent().getSystemName().equals("ContinueWatching") ||
			(
				resource.getParent().getParent() != null &&
				resource.getParent().getParent().getSystemName().equals("FilterByProgress")
			) ||
			(
				resource.getParent().getParent() != null &&
				resource.getParent().getParent().getParent() != null &&
				resource.getParent().getParent().getParent().getSystemName().equals("FilterByInformation")
			);
	}

	/**
	 * Display folders as thumbnails instead of down the left side if:
	 * - The parent is TV Shows, or
	 * - This is a filtered metadata folder within TV shows, or
	 * - This is Recommendations, or
	 * - This is Continue Watching
	 *
	 * Keep it in sync with the similar method above.
	 *
	 * @return whether to display folders as thumbnails on the web interface
	 *         vs. displaying them in the left nav
	 */
	private static Boolean isDisplayFoldersAsThumbnails(MediaLibraryFolder folder) {
		return folder.getSystemName().equals("TvShows") ||
			folder.getSystemName().equals("Recommendations") ||
			folder.getSystemName().equals("ContinueWatching") ||
			(
				folder.getParent() != null &&
				folder.getParent().getSystemName().equals("FilterByProgress")
			) ||
			(
				folder.getParent() != null &&
				folder.getParent().getParent() != null &&
				folder.getParent().getParent().getSystemName().equals("FilterByInformation")
			);
	}

	private static JsonObject getBrowsePage(WebGuiRenderer renderer, String id, String search, String lang) throws IOException, InterruptedException {
		LOGGER.trace("Make browse page " + id);
		JsonObject result = new JsonObject();
		result.addProperty("goal", "browse");
		JsonArray jBreadcrumbs = new JsonArray();
		JsonArray jFolders = new JsonArray();
		JsonArray mediaLibraryFolders = new JsonArray();
		JsonArray jMedias = new JsonArray();
		StoreResource rootResource = id.equals("0") ? null : renderer.getMediaStore().getResource(id);

		List<StoreResource> resources = renderer.getMediaStore().getResources(id, true);
		if (
			!resources.isEmpty() &&
			resources.get(0).getParent() != null &&
			(resources.get(0).getParent() instanceof CodeEnter)
		) {
			return null;
		}
		if (StringUtils.isNotEmpty(search) && !(resources instanceof CodeEnter)) {
			UMSUtils.filterResourcesByName(resources, search, false, false);
		}

		boolean hasFile = false;
		boolean isRealFolder = false;
		if (
			!resources.isEmpty() &&
			resources.get(0).getParent() != null &&
			resources.get(0).getParent().isFolder()
		) {
			StoreContainer thisResourceFromResources = resources.get(0).getParent();
			if (thisResourceFromResources.isChildrenSorted()) {
				StoreResourceSorter.sortResourcesByDefault(resources, lang);
			}

			String thisName = thisResourceFromResources.getSystemName();
			if (thisName.equals("MediaLibrary")) {
				for (StoreResource resource : resources) {
					hasFile = true;
					JsonObject jMedia = new JsonObject();
					jMedia.addProperty("id", resource.getResourceId());
					jMedia.addProperty("name", resource.getLocalizedDisplayName(lang));
					jMedia.addProperty("icon", getIconNameFromFolderName(resource.getSystemName(), null));
					jMedias.add(jMedia);
				}
			}
			jBreadcrumbs = getBreadcrumbs(thisResourceFromResources, lang);

			if (resources.get(0).getParent().getParent() != null) {
				StoreResource parentFromResources = resources.get(0).getParent().getParent();
				JsonObject jFolder = new JsonObject();
				jFolder.addProperty("id", parentFromResources.getResourceId());
				jFolder.addProperty("name", "..");
				jFolder.addProperty("icon", "back");
				jFolders.add(jFolder);
			}
		}
		if (resources.isEmpty() && rootResource != null && rootResource.isFolder()) {
			jBreadcrumbs = getBreadcrumbs(rootResource, lang);
			if (rootResource.getParent() != null) {
				StoreResource parentFromResources = rootResource.getParent();
				JsonObject jFolder = new JsonObject();
				jFolder.addProperty("id", parentFromResources.getResourceId());
				jFolder.addProperty("name", "..");
				jFolder.addProperty("icon", "back");
				jFolders.add(jFolder);
			}
		}

		// Generate innerHtml snippets for folders and media items
		for (StoreResource resource : resources) {
			if (resource == null) {
				continue;
			}
			if (resource instanceof VirtualVideoAction) {
				// Let's take the VVA real early
				hasFile = true;
				JsonObject jMedia = new JsonObject();
				jMedia.addProperty("id", resource.getResourceId());
				jMedia.addProperty("name", resource.getLocalizedDisplayName(lang));
				jMedias.add(jMedia);
				continue;
			}

			if (resource.isFolder()) {
				Boolean isDisplayFoldersAsThumbnails = isDisplayFoldersAsThumbnails(resource);
				if (!isDisplayFoldersAsThumbnails || !(isDisplayFoldersAsThumbnails && resource instanceof MediaLibraryFolder)) {
					boolean addFolderToFoldersListOnLeft = true;

					// Populate the front page
					if (id.equals("0") && resource.getSystemName().equals("MediaLibrary")) {
						List<StoreResource> mediaLibraryChildren = renderer.getMediaStore().getResources(resource.getId(), true);
						JsonObject mediaLibraryFolder;
						StoreResource videoFolder = UMSUtils.getFirstResourceWithSystemName(mediaLibraryChildren, "Video");
						if (videoFolder != null) {
							mediaLibraryFolder = new JsonObject();
							mediaLibraryFolder.addProperty("id", videoFolder.getResourceId());
							mediaLibraryFolder.addProperty("name", videoFolder.getLocalizedDisplayName(lang));
							mediaLibraryFolder.addProperty("icon", "video");
							mediaLibraryFolders.add(mediaLibraryFolder);
						}

						StoreResource audioFolder = UMSUtils.getFirstResourceWithSystemName(mediaLibraryChildren, "Audio");
						if (audioFolder != null) {
							mediaLibraryFolder = new JsonObject();
							mediaLibraryFolder.addProperty("id", audioFolder.getResourceId());
							mediaLibraryFolder.addProperty("name", audioFolder.getLocalizedDisplayName(lang));
							mediaLibraryFolder.addProperty("icon", "audio");
							mediaLibraryFolders.add(mediaLibraryFolder);
						}

						StoreResource imagesFolder = UMSUtils.getFirstResourceWithSystemName(mediaLibraryChildren, "Photo");
						if (imagesFolder != null) {
							mediaLibraryFolder = new JsonObject();
							mediaLibraryFolder.addProperty("id", imagesFolder.getResourceId());
							mediaLibraryFolder.addProperty("name", imagesFolder.getLocalizedDisplayName(lang));
							mediaLibraryFolder.addProperty("icon", "image");
							mediaLibraryFolders.add(mediaLibraryFolder);
						}

						if (videoFolder != null) {
							JsonObject jMediasSelections = new JsonObject();
							jMediasSelections.add("recentlyAdded", getMediaLibraryFolderChilds(videoFolder, renderer, "RecentlyAdded", lang));
							jMediasSelections.add("recentlyPlayed", getMediaLibraryFolderChilds(videoFolder, renderer, "RecentlyPlayed", lang));
							jMediasSelections.add("inProgress", getMediaLibraryFolderChilds(videoFolder, renderer, "InProgress", lang));
							jMediasSelections.add("mostPlayed", getMediaLibraryFolderChilds(videoFolder, renderer, "MostPlayed", lang));
							result.add("mediasSelections", jMediasSelections);
							addFolderToFoldersListOnLeft = false;
						}
					}

					if (addFolderToFoldersListOnLeft) {
						// The resource is a folder
						JsonObject jFolder = new JsonObject();
						jFolder.addProperty("id", resource.getResourceId());
						String folderName = resource.getLocalizedDisplayName(lang);
						jFolder.addProperty("name", folderName);
						jFolder.addProperty("icon", getIconNameFromFolderName(folderName, null));
						jFolders.add(jFolder);
					}
				}
			} else {
				// The resource is a media file
				hasFile = true;
				jMedias.add(getMediaJsonObject(resource, lang));
			}
		}

		if (rootResource instanceof MediaLibraryFolder folder) {
			if (folder.isTVSeries()) {
				JsonObject metadata = getMetadataAsJsonObject(rootResource, renderer, lang);
				if (metadata != null) {
					metadata.addProperty("isEditable", renderer.havePermission(Permissions.WEB_PLAYER_EDIT) && TMDB.isReady());
					result.add("metadata", metadata);
				}
				if (folder.isFullyPlayedAware()) {
					result.addProperty("fullyplayed", folder.isFullyPlayed());
				}
			} else if (folder.isTVSeason()) {
				JsonObject metadata = getMetadataAsJsonObject(rootResource, renderer, lang);
				if (metadata != null) {
					result.add("metadata", metadata);
				}
			}

			if (isDisplayFoldersAsThumbnails(folder)) {
				for (StoreResource resource : resources) {
					if (resource instanceof MediaLibraryFolder) {
						hasFile = true;
						jMedias.add(getMediaJsonObject(resource, lang));
					}
				}
			}
		} else if (rootResource instanceof RealFolder) {
			File requestedDirectoryFile = new File(rootResource.getSystemName());
			boolean valid = requestedDirectoryFile.exists() && requestedDirectoryFile.isDirectory();
			if (valid) {
				isRealFolder = true;
			}
		}

		result.addProperty("umsversion", PropertiesUtil.getProjectProperties().get("project.version"));
		result.addProperty("name", id.equals("0") || rootResource == null ? CONFIGURATION.getServerDisplayName() : rootResource.getLocalizedDisplayName(lang));
		result.addProperty("hasFile", hasFile);
		result.addProperty("useWebControl", CONFIGURATION.useWebPlayerControls());
		result.addProperty("isRealFolder", isRealFolder);
		result.add("breadcrumbs", jBreadcrumbs);
		result.add("mediaLibraryFolders", mediaLibraryFolders);
		result.add("folders", jFolders);
		result.add("medias", jMedias);
		return result;
	}

	private static JsonObject getMediaJsonObject(StoreResource resource, String lang) {
		JsonObject jMedia = new JsonObject();
		if (resource.isFolder()) {
			jMedia.addProperty("goal", "browse");
			jMedia.addProperty("name", resource.getLocalizedDisplayName(lang));
		} else if (resource instanceof StoreItem item) {
			if (item.getFormat() != null && item.getFormat().isVideo()) {
				jMedia.addProperty("goal", "show");
			} else {
				jMedia.addProperty("goal", "play");
			}
			jMedia.addProperty("name", item.getLocalizedResumeName(lang));
			jMedia.addProperty("updateId", MediaStoreIds.getObjectUpdateIdAsString(item.getLongId()));
		}
		jMedia.addProperty("id", resource.getResourceId());
		return jMedia;
	}

	private static JsonArray getBreadcrumbs(StoreResource resource, String lang) {
		JsonArray jBreadcrumbs = new JsonArray();
		JsonObject jBreadcrumb = new JsonObject();
		jBreadcrumb.addProperty("id", "");
		jBreadcrumb.addProperty("name", resource.getLocalizedDisplayName(lang));

		jBreadcrumbs.add(jBreadcrumb);
		StoreResource thisResourceFromResources = resource;
		while (thisResourceFromResources.getParent() != null && thisResourceFromResources.getParent().isFolder()) {
			thisResourceFromResources = thisResourceFromResources.getParent();
			jBreadcrumb = new JsonObject();
			jBreadcrumb.addProperty("id", thisResourceFromResources.getResourceId());
			jBreadcrumb.addProperty("name", thisResourceFromResources.getLocalizedDisplayName(lang));
			jBreadcrumbs.add(jBreadcrumb);
		}
		JsonArray jBreadcrumbsInverted = new JsonArray();
		for (int i = jBreadcrumbs.size(); i > 0; i--) {
			jBreadcrumbsInverted.add(jBreadcrumbs.get(i - 1));
		}
		return jBreadcrumbsInverted;
	}

	private static JsonArray getMediaLibraryFolderChilds(
			StoreResource videoFolder,
			Renderer renderer,
			String systemName,
			String lang
	) throws IOException {
		List<StoreResource> videoFolderChildren = renderer.getMediaStore().getResources(videoFolder.getId(), true);
		StoreResource videoFolderChild = UMSUtils.getFirstResourceWithSystemName(videoFolderChildren, systemName);
		if (videoFolderChild == null) {
			LOGGER.trace("The videoFolderChildren folder was empty after filtering for " + systemName);
			return null;
		}
		JsonArray jLibraryVideos = new JsonArray();
		List<StoreResource> libraryVideos = renderer.getMediaStore().getResources(videoFolderChild.getId(), true);

		for (StoreResource libraryVideo : libraryVideos) {
			// Skip the #--TRANSCODE--# entries
			if (!(libraryVideo instanceof TranscodeVirtualFolder)) {
				jLibraryVideos.add(getMediaJsonObject(libraryVideo, lang));
				if (jLibraryVideos.size() > 5) {
					break;
				}
			}
		}
		return jLibraryVideos;
	}

	private static JsonObject getShowPage(WebGuiRenderer renderer, String id, String lang) throws IOException, InterruptedException {
		JsonObject result = getPlayPage(renderer, id, lang);
		result.remove("goal");
		result.addProperty("goal", "show");
		return result;
	}

	private static JsonObject getPlayPage(WebGuiRenderer renderer, String id, String lang) throws IOException, InterruptedException {
		LOGGER.debug("Make play page " + id);
		JsonObject result = new JsonObject();
		result.addProperty("goal", "play");
		JsonArray jFolders = new JsonArray();
		JsonArray medias = new JsonArray();
		JsonObject media = new JsonObject();

		StoreResource resource = renderer.getMediaStore().getResource(id);
		StoreItem item = resource instanceof StoreItem libraryItem ? libraryItem : null;
		if (item == null) {
			LOGGER.debug("Bad web play id: " + id);
			throw new IOException("Bad Id");
		}

		if (
			item.getParent() != null &&
			item.getParent().isFolder()
		) {
			JsonObject jFolder = new JsonObject();
			jFolder.addProperty("id", item.getParent().getResourceId());
			jFolder.addProperty("name", "..");
			jFolders.add(jFolder);
		}

		Format format = item.getFormat();
		boolean isImage = format.isImage();
		boolean isVideo = format.isVideo();
		boolean isAudio = format.isAudio();

		String mime = item.getMimeType();
		media.addProperty("mime", mime);
		media.addProperty("updateId", MediaStoreIds.getObjectUpdateIdAsString(item.getLongId()));

		if (isVideo) {
			media.addProperty("mediaType", "video");
			JsonObject metadata = getMetadataAsJsonObject(item, renderer, lang);
			if (metadata != null) {
				metadata.addProperty("isEditable", renderer.havePermission(Permissions.WEB_PLAYER_EDIT) && TMDB.isReady());
				media.add("metadata", metadata);
			}
			media.add("externalSubtitles", getExternalSubtitles(item));
			if (hasExternalHlsSubtitles(item)) {
				media.add("subtitleStyle", getSubtitleStyle(item));
			}
			media.addProperty("isVideoWithChapters", item.getMediaInfo() != null && item.getMediaInfo().hasChapters());
			if (item.getMediaStatus() != null && item.getMediaStatus().getLastPlaybackPosition() != null && item.getMediaStatus().getLastPlaybackPosition() > 0) {
				media.addProperty("resumePosition", item.getMediaStatus().getLastPlaybackPosition().intValue());
			}
		} else if (isAudio) {
			media.addProperty("mediaType", "audio");
			// Controls whether to use the browser's native audio player
			// Audio types that are natively supported by all major browsers:
			media.addProperty("isNativeAudio", mime.equals(HTTPResource.AUDIO_MP3_TYPEMIME));
		} else if (isImage) {
			media.addProperty("mediaType", "image");
			// do this like this to simplify the code
			// skip all player crap since img tag works well
			int delay = CONFIGURATION.getWebPlayerImgSlideDelay() * 1000;
			if (delay > 0 && CONFIGURATION.getWebPlayerAutoCont(format)) {
				media.addProperty("delay", delay);
			}
			media.remove("mime");
		} else {
			media.addProperty("mediaType", "");
		}

		media.addProperty("name", item.getLocalizedResumeName(lang));
		media.addProperty("id", id);
		media.addProperty("autoContinue", CONFIGURATION.getWebPlayerAutoCont(format));
		media.addProperty("isDynamicPls", CONFIGURATION.isDynamicPls());
		media.addProperty("isDownload", renderer.havePermission(Permissions.WEB_PLAYER_DOWNLOAD) && CONFIGURATION.useWebPlayerDownload());
		if (item.isFullyPlayedAware()) {
			media.addProperty("fullyplayed", item.isFullyPlayed());
			media.addProperty("isFullyPlayedMark", item.isFullyPlayedMark());
		}
		media.addProperty("hasMediaInfo", true);

		media.add("surroundMedias", getSurroundingByType(item, lang));

		medias.add(media);
		result.add("medias", medias);
		result.add("folders", jFolders);
		result.add("breadcrumbs", getBreadcrumbs(item, lang));
		result.addProperty("useWebControl", CONFIGURATION.useWebPlayerControls());
		return result;
	}

	private static JsonObject getEditData(WebGuiRenderer renderer, String id) throws IOException, InterruptedException {
		LOGGER.debug("Make edit data " + id);
		StoreResource resource = renderer.getMediaStore().getResource(id);
		StoreItem item = resource instanceof StoreItem libraryItem ? libraryItem : null;
		MediaLibraryTvSeries tvSeries = resource instanceof MediaLibraryTvSeries mediaLibraryTvSeries ? mediaLibraryTvSeries : null;
		if (tvSeries == null && item == null) {
			LOGGER.debug("Bad web edit id: " + id);
			throw new IOException("Bad Id");
		}
		JsonObject result = new JsonObject();
		if (item != null && item.getMediaInfo().isVideo() &&
				item.getMediaInfo().hasVideoMetadata()) {
			MediaVideoMetadata metadata = item.getMediaInfo().getVideoMetadata();
			String search = metadata.getMovieOrShowName();
			if (item instanceof RealFile realFile && realFile.getFile() != null) {
				String filename = realFile.getFile().getName();
				String absolutePath = realFile.getFile().getParent();
				result.addProperty("filename", filename);
				result.addProperty("folder", absolutePath);
				if (StringUtils.isBlank(search)) {
					search = FileUtil.basicPrettify(filename);
				}
			}
			result.addProperty("search", search);
			if (metadata.isTvEpisode()) {
				result.addProperty("media_type", "tv_episode");
				result.addProperty("episode", getLong(metadata.getTvEpisodeNumberUnpadded()));
				result.addProperty("season", metadata.getTvSeason());
				if (metadata.getSeriesMetadata() != null) {
					result.addProperty("year", metadata.getSeriesMetadata().getStartYear());
				}
			} else {
				result.addProperty("media_type", "movie");
				result.addProperty("year", metadata.getYear());
			}
		} else if (tvSeries != null && tvSeries.getTvSeriesMetadata() != null) {
			TvSeriesMetadata metadata = tvSeries.getTvSeriesMetadata();
			result.addProperty("search", metadata.getTitle());
			result.addProperty("year", metadata.getStartYear());
			result.addProperty("media_type", "tv");
		}
		return result;
	}

	private static JsonObject getMediaInfo(WebGuiRenderer renderer, String id) throws IOException, InterruptedException {
		LOGGER.debug("Make media info " + id);
		StoreResource resource = renderer.getMediaStore().getResource(id);
		RealFile item = resource instanceof RealFile realFile ? realFile : null;
		if (item == null) {
			LOGGER.debug("Bad media info id: " + id);
			throw new IOException("Bad Id");
		}
		JsonObject result = new JsonObject();
		File file = item.getFile();
		result.addProperty("filename", item.getFileName());
		result.addProperty("size", file.length());
		MediaInfo mediaInfo = item.getMediaInfo();
		if (mediaInfo != null) {
			result.add("mediaInfo", mediaInfo.toJson());
		}
		return result;
	}

	private static JsonArray getMetadataResults(WebGuiRenderer renderer, String id, String mediaType, String search, Integer year, String lang) throws IOException, InterruptedException {
		LOGGER.debug("Make metadata results " + id);
		StoreResource resource = renderer.getMediaStore().getResource(id);
		StoreItem item = resource instanceof StoreItem libraryItem ? libraryItem : null;
		MediaLibraryTvSeries tvSeries = resource instanceof MediaLibraryTvSeries mediaLibraryTvSeries ? mediaLibraryTvSeries : null;
		if (item == null && tvSeries == null) {
			LOGGER.debug("Bad web edit id: " + id);
			throw new IOException("Bad Id");
		}
		JsonArray result = null;
		if ("tv".equals(mediaType) || "tv_episode".equals(mediaType)) {
			Long currentId;
			if (item != null &&
				item.getMediaInfo() != null &&
				item.getMediaInfo().hasVideoMetadata() &&
				item.getMediaInfo().getVideoMetadata().isTvEpisode()) {
				currentId = item.getMediaInfo().getVideoMetadata().getTmdbTvId();
			} else if (tvSeries != null &&
				tvSeries.getTvSeriesMetadata() != null) {
				currentId = tvSeries.getTvSeriesMetadata().getTmdbId();
			} else {
				currentId = null;
			}
			result = TMDB.getTvShowsFromEpisode(search, year, lang, currentId);
		} else if ("movie".equals(mediaType) && item != null) {
			Long currentId;
			if (item.getMediaInfo() != null &&
				item.getMediaInfo().hasVideoMetadata() &&
				!item.getMediaInfo().getVideoMetadata().isTvEpisode()) {
				currentId = item.getMediaInfo().getVideoMetadata().getTmdbId();
			} else {
				currentId = null;
			}
			result = TMDB.getMovies(search, year, lang, currentId);
		}
		return result;
	}

	private static boolean setMetadata(WebGuiRenderer renderer, String id, Long tmdbId, String mediaType) throws IOException, InterruptedException {
		LOGGER.debug("Setd metadata " + id);
		StoreResource resource = renderer.getMediaStore().getResource(id);
		StoreItem item = resource instanceof StoreItem libraryItem ? libraryItem : null;
		MediaLibraryTvSeries tvSeries = resource instanceof MediaLibraryTvSeries mediaLibraryTvSeries ? mediaLibraryTvSeries : null;
		if ((tvSeries == null && item == null) || tmdbId == null) {
			LOGGER.debug("Bad metadata id: " + id);
			throw new IOException("Bad Id");
		}
		if (item != null && item.getMediaInfo() != null && item.getMediaInfo().getFileId() != null) {
			if (mediaType.equals("tv_episode")) {
				return TMDB.updateTvShowForEpisode(item.getMediaInfo(), tmdbId);
			} else if (mediaType.equals("movie")) {
				return TMDB.updateMovieMetadata(item.getMediaInfo(), tmdbId);
			}
		} else if (mediaType.equals("tv") && tvSeries != null && tvSeries.getTvSeriesMetadata() != null && tvSeries.getTvSeriesMetadata().getTvSeriesId() != null) {
			return TMDB.updateTvShowMetadata(tvSeries.getTvSeriesMetadata().getTvSeriesId(), tmdbId);
		}
		return false;
	}

	/**
	 * Sets the fully played status of a resource.
	 * If the resource is fully played aware, it sets it directly,
	 * otherwise it starts a loop to set the status for all files
	 * in the directory.
	 *
	 * @param renderer
	 * @param resourceId
	 * @param fullyPlayed
	 * @param userId
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	private static boolean setFullyPlayed(WebGuiRenderer renderer, String resourceId, boolean fullyPlayed, int userId) {
		try {
			StoreResource resource = renderer.getMediaStore().getResource(resourceId);
			if (resource == null) {
				LOGGER.warn("setFullyPlayed requested for invalid resource id: {}", resourceId);
				return false;
			}

			if (resource.isFullyPlayedAware()) {
				// for files and TV series folders
				resource.setFullyPlayed(fullyPlayed);
				return true;
			} else if (resource instanceof RealFolder) {
				// for real directories
				File requestedDirectoryFile = new File(resource.getSystemName());
				boolean valid = requestedDirectoryFile.exists() && requestedDirectoryFile.isDirectory();
				if (!valid) {
					LOGGER.warn("setFullyPlayed requested for invalid directory: {}", resource.getSystemName());
					return false;
				}

				Connection connection = null;
				try {
					connection = MediaDatabase.getConnectionIfAvailable();
					if (connection != null) {
						String directory = resource.getParent() != null ? resource.getSystemName() : null;
						if (directory == null) {
							return false;
						}

						MediaStatusStore.setDirectoryFullyPlayed(connection, directory, userId, fullyPlayed);
					}
				} finally {
					MediaDatabase.close(connection);
				}

				return true;
			}
		} catch (Exception e) {
			LOGGER.error("Exception in setFullyPlayed: {}", e.getMessage());
			LOGGER.trace("{}", e);
		}

		return false;
	}

	private static JsonObject getSurroundingByType(StoreItem item, String lang) {
		JsonObject result = new JsonObject();
		List<StoreResource> children = item.getParent().getChildren();
		boolean looping = CONFIGURATION.getWebPlayerAutoLoop(item.getFormat());
		int type = item.getType();
		int size = children.size();
		int mod = looping ? size : 9999;
		int self = children.indexOf(item);
		for (int step = -1; step < 2; step += 2) {
			int i = self;
			int offset = (step < 0 && looping) ? size : 0;
			StoreResource next = null;
			while (true) {
				i = (offset + i + step) % mod;
				if (i >= size || i < 0 || i == self) {
					break; // Not found
				}
				next = children.get(i);
				if (next instanceof StoreItem storeItem && storeItem.getType() == type) {
					break; // Found
				}
				next = null;
			}
			if (next != null && next instanceof StoreItem storeItem) {
				JsonObject jMedia = new JsonObject();
				jMedia.addProperty("id", storeItem.getResourceId());
				jMedia.addProperty("name", storeItem.getLocalizedResumeName(lang));
				result.add(step > 0 ? "next" : "prev", jMedia);
			}
		}
		return result;
	}

	private static DLNAThumbnailInputStream getMediaThumbImage(StoreResource resource) {
		if (resource == null) {
			return null;
		}
		DLNAThumbnailInputStream in;
		resource.checkThumbnail();
		try {
			in = resource.fetchThumbnailInputStream();
			if (in == null) {
				// if r is null for some reason, default to generic thumb
				in = resource.getGenericThumbnailInputStream(null);
			}
		} catch (IOException ex) {
			return null;
		}
		BufferedImageFilterChain filterChain = null;
		if (resource.isFullyPlayedMark()) {
			filterChain = new BufferedImageFilterChain(FullyPlayed.getOverlayFilter());
		}
		filterChain = resource.addFlagFilters(filterChain);
		if (filterChain != null) {
			try {
				in = in.transcode(in.getDLNAImageProfile(), false, filterChain);
			} catch (IOException ex) {
			}
		}
		return in;
	}

	private static WebGuiRenderer getValidRendererOrRespondError(HttpServletRequest req, HttpServletResponse resp, String[] data, int count, int permissions) throws IOException {
		if (data.length < count) {
			respondBadRequest(req, resp);
		} else {
			WebGuiRenderer renderer = getRenderer(req, data[2]);
			if (renderer == null) {
				respondUnauthorized(req, resp);
			} else if (
				!renderer.havePermission(permissions) ||
				renderer.getAccountUserId() != getLoggedInUserId(req)
			) {
				respondForbidden(req, resp);
				return null;
			}
			return renderer;
		}
		return null;
	}

	private static void sendRawMedia(HttpServletRequest req, HttpServletResponse resp, boolean isDownload) throws IOException {
		String path = req.getPathInfo();
		String[] pathData = path.split("/");
		WebGuiRenderer renderer = getValidRendererOrRespondError(req, resp, pathData, 4, Permissions.WEB_PLAYER_BROWSE);
		if (renderer == null) {
			return;
		}
		String id = pathData[3];
		List<StoreResource> res;
		try {
			res = renderer.getMediaStore().getResources(id, false);
			StoreItem item;
			if (res.size() == 1) {
				StoreResource resource = res.get(0);
				item = resource instanceof StoreItem storeItem ? storeItem : null;
			} else {
				// another error
				item = null;
			}
			if (item == null) {
				LOGGER.debug("media unknown");
				respondNotFound(req, resp);
				return;
			}
			long len = item.length();
			ByteRange range = parseRange(req, len);
			AsyncContext async = req.startAsync();
			InputStream in = item.getInputStream(range);
			if (len == 0) {
				// For web resources actual length may be unknown until we open the stream
				len = item.length();
			}
			String mime = item.getMimeType();
			resp.setContentType(mime);
			resp.setHeader("Accept-Ranges", "bytes");
			resp.setHeader("Server", MediaServer.getServerName());
			resp.setHeader("Connection", "keep-alive");

			if (isDownload) {
				resp.setHeader("Content-Disposition", "attachment; filename=\"" + new File(item.getFileName()).getName() + "\"");
			}
			if (in != null) {
				if (in.available() != len) {
					resp.setHeader("Content-Range", "bytes " + range.getStart() + "-" + in.available() + "/" + len);
					resp.setStatus(206);
					resp.setContentLength(in.available());
				} else {
					resp.setStatus(200);
					resp.setContentLength(in.available());
				}
				if (LOGGER.isTraceEnabled()) {
					logHttpServletResponse(req, resp, null, true);
				}
				OutputStream os = new BufferedOutputStream(resp.getOutputStream(), 512 * 1024);
				LOGGER.debug("start raw dump");
				copyStreamAsync(in, os, async);
			} else {
				resp.setStatus(500);
				resp.setContentLength(0);
				async.complete();
			}
		} catch (IOException ex) {
			respondInternalServerError(req, resp);
		}
	}

	private static void sendDownloadMedia(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		String[] pathData = path.split("/");
		WebGuiRenderer renderer = getValidRendererOrRespondError(req, resp, pathData, 4, Permissions.WEB_PLAYER_DOWNLOAD);
		if (renderer == null) {
			return;
		}
		String id = pathData[3];
		List<StoreResource> res;
		try {
			res = renderer.getMediaStore().getResources(id, false);
			StoreItem item;
			if (res.size() == 1) {
				StoreResource resource = res.get(0);
				item = resource instanceof StoreItem storeItem ? storeItem : null;
			} else {
				// another error
				item = null;
			}
			if (item == null) {
				LOGGER.debug("media unknown");
				respondNotFound(req, resp);
				return;
			}
			File media = new File(item.getFileName());
			String mime = item.getMimeType();
			resp.setContentType(mime);
			resp.setHeader("Server", MediaServer.getServerName());
			resp.setHeader("Connection", "keep-alive");
			resp.setHeader("Content-Disposition", "attachment; filename=\"" + media.getName() + "\"");
			resp.setStatus(200);
			resp.setContentLengthLong(media.length());
			InputStream in = item.getInputStream();
			if (LOGGER.isTraceEnabled()) {
				logHttpServletResponse(req, resp, null, true);
			}
			AsyncContext async = req.startAsync();
			OutputStream os = resp.getOutputStream();
			copyStreamAsync(in, os, async);
		} catch (IOException ex) {
			respondInternalServerError(req, resp);
		}
	}

	private static void sendImageMedia(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		String[] pathData = path.split("/");
		WebGuiRenderer renderer = getValidRendererOrRespondError(req, resp, pathData, 4, Permissions.WEB_PLAYER_BROWSE);
		if (renderer == null) {
			return;
		}
		String id = pathData[3];
		List<StoreResource> res;
		try {
			res = renderer.getMediaStore().getResources(id, false);
			StoreItem item;
			if (res.size() == 1) {
				StoreResource resource = res.get(0);
				item = resource instanceof StoreItem storeItem ? storeItem : null;
			} else {
				// another error
				item = null;
			}
			if (item == null) {
				LOGGER.debug("media unknown");
				respondNotFound(req, resp);
				return;
			}
			String mime;
			InputStream in;
			long len;
			ByteRange range;
			if (item.getMediaInfo() != null && item.getMediaInfo().isImage() && item.getMediaInfo().getImageInfo() != null) {
				ImageInfo imageInfo = item.getMediaInfo().getImageInfo();
				boolean supported = renderer.isImageFormatSupported(imageInfo.getFormat());
				mime = item.getFormat() != null ?
						item.getFormat().mimeType() :
						item.getMimeType();

				len = supported && imageInfo.getSize() != ImageInfo.SIZE_UNKNOWN ? imageInfo.getSize() : item.length();

				if (supported) {
					in = item.getInputStream();
				} else {
					InputStream imageInputStream;
					if (item.isTranscoded() && item.getTranscodingSettings().getEngine() instanceof ImageEngine) {
						ProcessWrapper transcodeProcess = item.getTranscodingSettings().getEngine().launchTranscode(item,
								item.getMediaInfo(),
								new OutputParams(PMS.getConfiguration())
						);
						imageInputStream = transcodeProcess != null ? transcodeProcess.getInputStream(0) : null;
					} else {
						imageInputStream = item.getInputStream();
					}
					Image image = Image.toImage(imageInputStream, 3840, 2400, ImagesUtil.ScaleType.MAX, ImageFormat.JPEG, false);
					len = image == null ? 0 : image.getBytes(false).length;
					in = image == null ? null : new ByteArrayInputStream(image.getBytes(false));
				}
				range = new ByteRange(0L, len);
			} else {
				respondUnsupportedMediaType(req, resp);
				return;
			}
			AsyncContext async = req.startAsync();
			resp.setContentType(mime);
			resp.setHeader("Accept-Ranges", "bytes");
			resp.setHeader("Server", MediaServer.getServerName());
			resp.setHeader("Connection", "keep-alive");
			if (in != null) {
				if (in.available() != len) {
					resp.setHeader("Content-Range", "bytes " + range.getStart() + "-" + in.available() + "/" + len);
					resp.setStatus(206);
					resp.setContentLength(in.available());
				} else {
					resp.setStatus(200);
					resp.setContentLength(in.available());
				}
				if (LOGGER.isTraceEnabled()) {
					logHttpServletResponse(req, resp, null, true);
				}
				OutputStream os = new BufferedOutputStream(resp.getOutputStream(), 512 * 1024);
				copyStreamAsync(in, os, async);
			} else {
				resp.setStatus(500);
				resp.setContentLength(0);
				async.complete();
			}
		} catch (IOException ex) {
			respondInternalServerError(req, resp);
		}
	}

	private static boolean hasExternalHlsSubtitles(StoreItem item) {
		return item.isTranscoded() && item.getTranscodingSettings().getEngine() instanceof FFmpegHlsVideo &&
			!HlsHelper.hasExplicitTrackSelection(item) && !item.getDefaultRenderer().getUmsConfiguration().isDisableSubtitles();
	}

	static JsonObject getSubtitleStyle(StoreItem item) {
		var configuration = item.getDefaultRenderer().getUmsConfiguration();
		JsonObject style = new JsonObject();
		style.addProperty("color", configuration.getSubsColor().getHexValue("#", "RRGGBBAA", null, true, false));
		String font = configuration.getFont();
		if (StringUtils.isNotBlank(font)) {
			style.addProperty("fontFamily", StringUtils.defaultIfBlank(CodecUtil.isFontRegisteredInOS(font), "sans-serif"));
		}
		style.addProperty("fontHeightPercent", configuration.getSubtitleFontHeightPercent());
		return style;
	}

	private static String externalSubtitleId(MediaSubtitle subtitle) {
		// External tracks can all have the same numeric stream id (usually zero).
		return DigestUtils.sha256Hex(subtitle.getExternalFile().toPath().toAbsolutePath().normalize().toString());
	}

	static MediaSubtitle findExternalSubtitle(StoreItem item, String id) {
		if (!hasExternalHlsSubtitles(item) || item.getMediaInfo() == null) {
			return null;
		}
		for (MediaSubtitle subtitle : item.getMediaInfo().getSubtitlesTracks()) {
			if (subtitle.isExternal() && subtitle.getType().isText() && subtitle.getExternalFile() != null &&
				id.equals(externalSubtitleId(subtitle))) {
				return subtitle;
			}
		}
		return null;
	}

	static JsonArray getExternalSubtitles(StoreItem item) {
		JsonArray tracks = new JsonArray();
		if (!hasExternalHlsSubtitles(item) || item.getMediaInfo() == null) {
			return tracks;
		}
		for (MediaSubtitle subtitle : item.getMediaInfo().getSubtitlesTracks()) {
			if (subtitle.isExternal() && subtitle.getType().isText() && subtitle.getExternalFile() != null) {
				JsonObject track = new JsonObject();
				track.addProperty("id", externalSubtitleId(subtitle));
				track.addProperty("label", StringUtils.defaultIfBlank(subtitle.getTitle(), subtitle.getLangFullName()));
				track.addProperty("language", StringUtils.defaultIfBlank(Iso639.getISOCode(subtitle.getLang()), "und"));
				MediaSubtitle selected = item.getMediaSubtitle();
				track.addProperty("default", selected != null && selected.getExternalFile() != null &&
					externalSubtitleId(subtitle).equals(externalSubtitleId(selected)));
				tracks.add(track);
			}
		}
		return tracks;
	}

	private static void sendExternalSubtitle(HttpServletRequest req, HttpServletResponse resp,
			StoreItem item, WebGuiRenderer renderer, String filename) throws IOException {
		if (!hasExternalHlsSubtitles(item) || item.getMediaInfo() == null || !filename.matches("[0-9a-f]{64}\\.vtt")) {
			respondNotFound(req, resp);
			return;
		}
		String id = filename.substring(0, filename.length() - 4);
		MediaSubtitle subtitle = findExternalSubtitle(item, id);
		if (subtitle != null) {
			File source = subtitle.getExternalFile();
			if (source == null || !source.canRead()) {
				respondNotFound(req, resp);
				return;
			}
			byte[] content;
			if (subtitle.getType() == SubtitleType.WEBVTT && subtitle.isExternalFileUtf8()) {
				content = Files.readAllBytes(source.toPath());
			} else {
				OutputParams params = new OutputParams(renderer.getUmsConfiguration());
				params.setSid(subtitle);
				File converted = SubtitleUtils.convertSubsToSubtitleType(source.getAbsolutePath(),
					item.getMediaInfo(), params, renderer.getUmsConfiguration(), SubtitleType.WEBVTT);
				if (converted == null || !converted.canRead() || converted.length() == 0) {
					respondInternalServerError(req, resp);
					return;
				}
				try {
					content = Files.readAllBytes(converted.toPath());
				} finally {
					Files.deleteIfExists(converted.toPath());
				}
			}
			resp.setContentType(HTTPResource.WEBVTT_TYPEMIME);
			resp.setContentLength(content.length);
			resp.getOutputStream().write(content);
			return;
		}
		respondNotFound(req, resp);
	}

	private static void sendMedia(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		String[] pathData = path.split("/");
		WebGuiRenderer renderer = getValidRendererOrRespondError(req, resp, pathData, 4, Permissions.WEB_PLAYER_BROWSE);
		if (renderer == null) {
			return;
		}

		String sessionId = pathData[2];
		String resourceId = pathData[3];
		String uri = req.getRequestURI();

		StoreResource resource = renderer.getMediaStore().getResource(resourceId);
		StoreItem item = resource instanceof StoreItem storeItem ? storeItem : null;

		if (item == null) {
			// another error
			LOGGER.debug("media unknown");
			respondNotFound(req, resp);
			return;
		}
		if (pathData.length == 6 && "subtitles".equals(pathData[4])) {
			sendExternalSubtitle(req, resp, item, renderer, pathData[5]);
			return;
		}
		String mimeType = item.getMimeType();
		MediaInfo media = item.getMediaInfo();
		if (media == null) {
			media = new MediaInfo();
			item.setMediaInfo(media);
		}
		if (mimeType.equals(FormatConfiguration.MIMETYPE_AUTO) && media.getMimeType() != null) {
			mimeType = media.getMimeType();
		}

		try {
			//hls part
			if (item.getFormat().isVideo() && item.isTranscoded() && item.getTranscodingSettings().getEngine() instanceof FFmpegHlsVideo) {
				resp.setHeader("Server", MediaServer.getServerName());
				if (uri.endsWith("/chapters.vtt")) {
					String response = HlsHelper.getChaptersWebVtt(item);
					respond(req, resp, response, 200, HTTPResource.WEBVTT_TYPEMIME);
				} else if (uri.endsWith("/chapters.json")) {
					String response = HlsHelper.getChaptersHls(item);
					respond(req, resp, response, 200, HTTPResource.JSON_TYPEMIME);
				} else if (pathData.length > 5 && "hls".equals(pathData[4])) {
					if (pathData[5].endsWith(".m3u8")) {
						String rendition = pathData[5];
						rendition = rendition.replace(".m3u8", "");
						String response = HlsHelper.getHLSm3u8ForRendition(item, renderer, req.getServletPath() + "/media/" + sessionId + "/", rendition);
						respond(req, resp, response, 200, HTTPResource.HLS_TYPEMIME);
					} else {
						//we need to hls stream
						AsyncContext async = req.startAsync();
						InputStream in = HlsHelper.getInputStream(uri, item);
						if (in != null) {
							StartStopListener startStopListener = null;
							resp.setHeader("Connection", "keep-alive");
							if (uri.endsWith(".ts")) {
								resp.setContentType(HTTPResource.MPEGTS_BYTESTREAM_TYPEMIME);
								startStopListener = new StartStopListener(renderer.getUUID(), item);
							} else if (uri.endsWith(".vtt")) {
								resp.setContentType(HTTPResource.WEBVTT_TYPEMIME);
							}
							resp.setHeader("Transfer-Encoding", "chunked");
							resp.setStatus(200);
							if (LOGGER.isTraceEnabled()) {
								logHttpServletResponse(req, resp, null, true);
							}
							OutputStream os = new BufferedOutputStream(resp.getOutputStream(), 512 * 1024);
							copyStreamAsync(in, os, async, startStopListener);
						} else {
							resp.setStatus(500);
							resp.setContentLength(0);
							async.complete();
						}
					}
				} else {
					String response = HlsHelper.getHLSm3u8(item, renderer, req.getServletPath() + "/media/" + sessionId + "/");
					respond(req, resp, response, 200, HTTPResource.HLS_TYPEMIME);
				}
			} else {
				AsyncContext async = req.startAsync();
				ByteRange range = parseRange(req, item.length());
				LOGGER.debug("Sending {} with mime type {} to {}", item, mimeType, renderer);
				InputStream in = item.getInputStream(range);
				long len = item.length();
				boolean isTranscoding = item.isTranscoded();
				resp.setContentType(mimeType);
				resp.setHeader("Server", MediaServer.getServerName());
				resp.setHeader("Connection", "keep-alive");
				if (in != null) {
					if (isTranscoding) {
						resp.setHeader("Transfer-Encoding", "chunked");
						resp.setStatus(200);
					} else if (in.available() != len) {
						range.setEnd(range.getStart() + in.available());
						if (in.available() == 0) {
							len = range.getEnd() + 1;
						}
						resp.setHeader("Content-Range", "bytes " + range.getStart() + "-" + range.getEnd() + "/" + len);
						resp.setContentLength(in.available());
						resp.setStatus(206);
					} else {
						resp.setContentLength(in.available());
						resp.setStatus(200);
					}
					if (LOGGER.isTraceEnabled()) {
						logHttpServletResponse(req, resp, null, true);
					}
					StartStopListener startStopListener = new StartStopListener(req.getRemoteAddr(), item);
					OutputStream os = new BufferedOutputStream(resp.getOutputStream(), 8 * 1024);
					copyStreamAsync(in, os, async, startStopListener);
				} else {
					resp.setStatus(500);
					resp.setContentLength(0);
					async.complete();
				}
			}
		} catch (IOException ex) {
			respondInternalServerError(req, resp);
		}
	}

	private static void sendThumbnail(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		String[] pathData = path.split("/");
		WebGuiRenderer renderer = getValidRendererOrRespondError(req, resp, pathData, 4, Permissions.WEB_PLAYER_BROWSE);
		if (renderer == null) {
			return;
		}
		StoreResource resource = renderer.getMediaStore().getResource(pathData[3]);
		String eTag = getThumbnailETag(resource);
		if (eTag != null && eTag.equals(req.getHeader("If-None-Match"))) {
			setThumbnailCacheHeaders(resp, eTag);
			respondNotModified(req, resp);
			return;
		}
		DLNAThumbnailInputStream thumb = getMediaThumbImage(resource);
		if (thumb != null) {
			AsyncContext async = req.startAsync();
			resp.setContentType(ImageFormat.PNG.equals(thumb.getFormat()) ? HTTPResource.PNG_TYPEMIME : HTTPResource.JPEG_TYPEMIME);
			resp.setHeader("Server", MediaServer.getServerName());
			resp.setHeader("Accept-Ranges", "bytes");
			resp.setHeader("Connection", "keep-alive");
			// Resolving the picture may have been what stored it, so ask again for the tag.
			setThumbnailCacheHeaders(resp, eTag != null ? eTag : getThumbnailETag(resource));
			resp.setStatus(200);
			resp.setContentLengthLong(thumb.getSize());
			OutputStream os = resp.getOutputStream();
			copyStreamAsync(thumb, os, async);
		} else {
			respondNotFound(req, resp);
		}
	}

	/**
	 * The stored thumbnail id is the hash of the picture itself, so it changes exactly when the picture does.
	 */
	private static String getThumbnailETag(StoreResource resource) {
		if (resource == null || resource.getMediaInfo() == null || resource.getMediaInfo().getThumbnailId() == null) {
			return null;
		}
		return "\"t" + resource.getMediaInfo().getThumbnailId() + "\"";
	}

	private static void setThumbnailCacheHeaders(HttpServletResponse resp, String eTag) {
		if (eTag != null) {
			resp.setHeader("ETag", eTag);
			// Short enough that a replaced cover shows up on its own
			resp.setHeader("Cache-Control", "private, max-age=300, must-revalidate");
		} else {
			// A pending cover or a generated picture: reuse it briefly
			resp.setHeader("Cache-Control", "private, max-age=60");
		}
	}

	/**
	 * Gets metadata from our database, which may be there from our API, for
	 * this resource, which could be a TV series, TV episode, or movie.
	 *
	 * @param resource
	 * @param renderer the renderer, used for looking up IDs
	 * @param lang the renderer language
	 * @return a JsonObject to be used by a web browser which includes metadata
	 * names and when applicable, associated IDs, or null when there is no
	 * metadata
	 */
	private static JsonObject getMetadataAsJsonObject(StoreResource resource, Renderer renderer, String lang) {
		JsonObject result = null;
		if (resource instanceof MediaLibraryTvSeries mediaLibraryTvSeries) {
			TvSeriesMetadata tvSeriesMetadata = mediaLibraryTvSeries.getTvSeriesMetadata();
			result = tvSeriesMetadata.asJsonObject(lang);
		} else if (resource instanceof MediaLibraryTvSeason mediaLibraryTvSeason) {
			TvSeasonMetadata tvSeasonMetadata = mediaLibraryTvSeason.getTvSeasonMetadata();
			if (tvSeasonMetadata != null) {
				result = tvSeasonMetadata.asJsonObject(lang);
			}
		} else if (resource != null && resource.getMediaInfo() != null && resource.getMediaInfo().hasVideoMetadata()) {
			result = resource.getMediaInfo().getVideoMetadata().asJsonObject(lang);
		}
		if (result == null) {
			return null;
		}
		StoreResource actorsFolder = null;
		StoreResource countriesFolder = null;
		StoreResource directorsFolder = null;
		StoreResource genresFolder = null;
		StoreResource ratedFolder = null;
		if (CONFIGURATION.isShowMediaLibraryFolder()) {
			// prepare to get IDs of certain metadata resources, to make them clickable
			List<StoreResource> rootFolderChildren = renderer.getMediaStore().getResources("0", true);
			StoreResource mediaLibraryFolder = UMSUtils.getFirstResourceWithSystemName(rootFolderChildren, "MediaLibrary");
			if (mediaLibraryFolder == null) {
				return null;
			}
			List<StoreResource> mediaLibraryChildren = renderer.getMediaStore().getResources(mediaLibraryFolder.getId(), true);
			StoreResource videoFolder = UMSUtils.getFirstResourceWithSystemName(mediaLibraryChildren, "Video");

			boolean isRelatedToTV = resource instanceof MediaLibraryTvSeries || resource instanceof MediaLibraryTvEpisode;
			String folderName = isRelatedToTV ? "TvShows" : "Movies";
			List<StoreResource> videoFolderChildren = renderer.getMediaStore().getResources(videoFolder.getId(), true);
			StoreResource tvShowsOrMoviesFolder = UMSUtils.getFirstResourceWithSystemName(videoFolderChildren, folderName);

			List<StoreResource> tvShowsOrMoviesChildren = renderer.getMediaStore().getResources(tvShowsOrMoviesFolder.getId(), true);
			StoreResource filterByInformationFolder = UMSUtils.getFirstResourceWithSystemName(tvShowsOrMoviesChildren, "FilterByInformation");

			if (filterByInformationFolder != null) {
				List<StoreResource> filterByInformationChildren = renderer.getMediaStore().getResources(filterByInformationFolder.getId(), true);

				for (int filterByInformationChildrenIterator = 0; filterByInformationChildrenIterator < filterByInformationChildren.size(); filterByInformationChildrenIterator++) {
					StoreResource filterByInformationChild = filterByInformationChildren.get(filterByInformationChildrenIterator);
					switch (filterByInformationChild.getSystemName()) {
						case "Actors" -> {
							actorsFolder = filterByInformationChild;
						}
						case "Country" -> {
							countriesFolder = filterByInformationChild;
						}
						case "Director" -> {
							directorsFolder = filterByInformationChild;
						}
						case "Genres" -> {
							genresFolder = filterByInformationChild;
						}
						case "Rated" -> {
							ratedFolder = filterByInformationChild;
						}
						default -> {
							//nothing to do
						}
					}
				}
			}
		}
		addJsonArrayStoreIds(result, "actors", actorsFolder, renderer);
		addJsonArrayStoreIds(result, "countries", countriesFolder, renderer);
		addJsonArrayStoreIds(result, "directors", directorsFolder, renderer);
		addJsonArrayStoreIds(result, "genres", genresFolder, renderer);
		addStringStoreId(result, "rated", ratedFolder, renderer);
		result.addProperty("imageBaseURL", TMDB.getTmdbImageBaseURL());

		return result;
	}

	private static void addJsonArrayStoreIds(final JsonObject object, final String memberName, final StoreResource folder, final Renderer renderer) {
		if (object.has(memberName)) {
			JsonElement element = object.remove(memberName);
			if (element.isJsonArray()) {
				JsonArray array = element.getAsJsonArray();
				if (!array.isEmpty()) {
					JsonArray dlnaChilds = new JsonArray();
					for (JsonElement child : array) {
						if (child.isJsonPrimitive()) {
							String value = child.getAsString();
							JsonObject dlnaChild = new JsonObject();
							dlnaChild.addProperty("name", value);
							if (folder != null) {
								List<StoreResource> folderChildren = renderer.getMediaStore().getResources(folder.getId(), true);
								UMSUtils.filterResourcesByName(folderChildren, value, true, true);
								if (!folderChildren.isEmpty()) {
									dlnaChild.addProperty("id", folderChildren.get(0).getId());
								}
							}
							dlnaChilds.add(dlnaChild);
						}
					}
					object.add(memberName, dlnaChilds);
				}
			}
		}
	}

	private static void addStringStoreId(final JsonObject object, final String memberName, final StoreResource folder, final Renderer renderer) {
		if (object.has(memberName)) {
			JsonElement element = object.remove(memberName);
			if (element.isJsonPrimitive()) {
				String value = element.getAsString();
				JsonObject dlnaChild = new JsonObject();
				dlnaChild.addProperty("name", value);
				if (folder != null) {
					List<StoreResource> folderChildren = renderer.getMediaStore().getResources(folder.getId(), true);
					UMSUtils.filterResourcesByName(folderChildren, value, true, true);
					if (!folderChildren.isEmpty()) {
						dlnaChild.addProperty("id", folderChildren.get(0).getId());
					}
				}
				object.add(memberName, dlnaChild);
			}
		}
	}

	private static Long getLong(String value) {
		try {
			return Long.valueOf(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static ByteRange parseRange(HttpServletRequest req, long len) {
		String range = req.getHeader("Range");
		if (range == null || "".equals(range)) {
			return new ByteRange(0L, len);
		}
		String[] tmp = range.split("=")[1].split("-");
		long start = Long.parseLong(tmp[0]);
		long end = tmp.length == 1 ? len : Long.parseLong(tmp[1]);
		return new ByteRange(start, end);
	}

	/**
	 * Whether the MIME type is supported by all browsers. Note: This is a
	 * flawed approach because while browsers may support the container format,
	 * they may not support the codecs within. For example, most browsers
	 * support MP4 with H.264, but do not support it with H.265 (HEVC)
	 *
	 * @param mime
	 * @return
	 * @todo refactor to be more specific
	 */
	private static boolean directmime(String mime) {
		return mime != null &&
				(mime.equals(HTTPResource.MP4_TYPEMIME) ||
				mime.equals(HTTPResource.WEBM_TYPEMIME) ||
				mime.equals(HTTPResource.OGG_TYPEMIME) ||
				mime.equals(HTTPResource.AUDIO_M4A_TYPEMIME) ||
				mime.equals(HTTPResource.AUDIO_MP3_TYPEMIME) ||
				mime.equals(HTTPResource.AUDIO_OGA_TYPEMIME) ||
				mime.equals(HTTPResource.AUDIO_WAV_TYPEMIME) ||
				mime.equals(HTTPResource.BMP_TYPEMIME) ||
				mime.equals(HTTPResource.PNG_TYPEMIME) ||
				mime.equals(HTTPResource.JPEG_TYPEMIME) ||
				mime.equals(HTTPResource.GIF_TYPEMIME));
	}

}
