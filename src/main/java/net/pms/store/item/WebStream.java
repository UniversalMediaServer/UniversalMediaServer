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
package net.pms.store.item;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.pms.dlna.DLNAThumbnailInputStream;
import net.pms.media.MediaInfo;
import net.pms.media.audio.metadata.MediaAudioMetadata;
import net.pms.external.radiobrowser.RadioBrowser4j;
import net.pms.network.HTTPResourceAuthenticator;
import net.pms.parsers.YoutubeParser;
import net.pms.renderers.Renderer;
import net.pms.store.MediaInfoStore;
import net.pms.store.MediaStoreIds;
import net.pms.store.StoreItem;
import net.pms.store.ThumbnailSource;
import net.pms.store.ThumbnailStore;
import net.pms.store.container.PlaylistFolder;
import net.pms.util.FileUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebStream extends StoreItem {

	private static final Logger LOGGER = LoggerFactory.getLogger(WebStream.class);

	// Probing a stream is an HTTP round trip, so a browse hands it over here instead of waiting for it.
	private static final ExecutorService RESOLVE_EXECUTOR = Executors.newFixedThreadPool(4, r -> {
		Thread thread = new Thread(r, "web-stream-resolve");
		thread.setDaemon(true);
		return thread;
	});

	// Every resource for the same URL must receive the result, including the playback renderer's copy.
	private static final Map<String, CompletableFuture<MediaInfo>> RESOLVING = new ConcurrentHashMap<>();
	private static final long RESOLVE_TIMEOUT_SECONDS = 30;

	private String url;
	private String fluxName;
	private String thumbURL;
	private final Map<String, String> directives;
	private volatile String lastStreamError;

	public WebStream(Renderer renderer, String fluxName, String url, String thumbURL, int type, Map<String, String> directives) {
		super(renderer, type);

		if (url != null) {
			try {
				URL tmpUrl = URI.create(url).toURL();
				tmpUrl = HTTPResourceAuthenticator.concatenateUserInfo(tmpUrl);
				this.url = tmpUrl.toString();
			} catch (IllegalArgumentException | MalformedURLException e) {
				this.url = url;
			}
		}

		if (thumbURL != null) {
			try {
				URL tmpUrl = URI.create(thumbURL).toURL();
				tmpUrl = HTTPResourceAuthenticator.concatenateUserInfo(tmpUrl);
				this.thumbURL = tmpUrl.toString();
			} catch (IllegalArgumentException | MalformedURLException e) {
				this.thumbURL = thumbURL;
			}
		}

		this.fluxName = fluxName;
		this.directives = directives;
	}

	@Override
	public String write() {
		return fluxName + ">" + url + ">" + thumbURL + ">" + getSpecificType();
	}

	@Override
	public DLNAThumbnailInputStream getThumbnailInputStream() throws IOException {
		DLNAThumbnailInputStream result = null;
		if (getMediaInfo() != null && getMediaInfo().getThumbnail() != null) {
			result = getMediaInfo().getThumbnailInputStream();
		}
		if (result == null && thumbURL != null) {
			result = FileUtil.isUrl(thumbURL) ? ThumbnailStore.getThumbnailInputStreamForUrl(thumbURL) : ThumbnailStore.getThumbnailInputStreamForFile(new File(thumbURL));
		}
		return result != null ? result : super.getThumbnailInputStream();
	}

	@Override
	public InputStream getInputStream() {
		try {
			if (isYouTubeVideo()) {
				InputStream input = YoutubeParser.openDirectVideo(url, false, null).body();
				lastStreamError = null;
				return input;
			}
			if (url == null) {
				throw new MalformedURLException("URL is null");
			}
			URLConnection connection = URI.create(url).toURL().openConnection();
			if (isUnboundedLiveStream()) {
				connection.setConnectTimeout(10000);
				connection.setReadTimeout(10000);
			}
			InputStream input = connection.getInputStream();
			lastStreamError = null;
			return input;
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.error("cannot read input stream from {}", url, e);
			lastStreamError = e.getMessage();
		}
		return null;
	}

	public String getLastStreamError() {
		return lastStreamError;
	}

	/**
	 * A radio stream has neither a size nor a duration, a hosted file has both.
	 */
	@Override
	public boolean isUnboundedLiveStream() {
		MediaInfo media = getMediaInfo();
		if (media == null || !media.isMediaParsed()) {
			return true;
		}
		return media.getSize() <= 0 && media.getDurationInSeconds() <= 0;
	}

	@Override
	public boolean isAudioBroadcast() {
		return isUnboundedLiveStream();
	}

	@Override
	public boolean isValid() {
		resolveFormat();
		return getFormat() != null;
	}

	@Override
	public long length() {
		return TRANS_SIZE;
	}

	@Override
	public String getName() {
		return getFluxName();
	}

	@Override
	public String getSystemName() {
		return getUrl();
	}

	/**
	 * @return the url
	 * @since 1.50
	 */
	public String getUrl() {
		return url;
	}

	/**
	 * @param url the url to set
	 * @since 1.50
	 */
	protected void setUrl(String url) {
		this.url = url;
	}

	/**
	 * @return the fluxName
	 * @since 1.50
	 */
	protected String getFluxName() {
		return fluxName;
	}

	/**
	 * @param fluxName the fluxName to set
	 * @since 1.50
	 */
	protected void setFluxName(String fluxName) {
		this.fluxName = fluxName;
	}

	/**
	 * @return the thumbURL
	 * @since 1.50
	 */
	protected String getThumbURL() {
		return thumbURL;
	}

	/**
	 * @param thumbURL the thumbURL to set
	 * @since 1.50
	 */
	protected void setThumbURL(String thumbURL) {
		this.thumbURL = thumbURL;
	}

	@Override
	public boolean isSubSelectable() {
		return true;
	}

	/**
	 * Puts the stream away from the request that asked for it.
	 */
	public void resolveInBackground() {
		if (url == null) {
			return;
		}
		resolveMediaInfoInBackground().thenAccept(resolved -> {
			applyResolvedMediaInfo(resolved);
			MediaStoreIds.incrementUpdateId(getLongId());
		}).exceptionally(e -> {
			LOGGER.debug("Could not resolve the web stream \"{}\": {}", url, e.getMessage());
			LOGGER.trace("", e);
			return null;
		});
	}

	private CompletableFuture<MediaInfo> resolveMediaInfoInBackground() {
		MediaInfo current = getMediaInfo();
		if (current != null && current.isMediaParsed()) {
			return CompletableFuture.completedFuture(current);
		}
		MediaInfo cached = MediaInfoStore.getCachedWebStreamMediaInfo(url);
		if (cached != null) {
			return CompletableFuture.completedFuture(cached);
		}

		String streamUrl = url;
		CompletableFuture<MediaInfo> pending = new CompletableFuture<>();
		CompletableFuture<MediaInfo> existing = RESOLVING.putIfAbsent(streamUrl, pending);
		if (existing != null) {
			return existing;
		}
		RESOLVE_EXECUTOR.execute(() -> {
			try {
				pending.complete(MediaInfoStore.getWebStreamMediaInfo(streamUrl, getSpecificType()));
			} catch (Exception e) {
				pending.completeExceptionally(e);
			} finally {
				RESOLVING.remove(streamUrl, pending);
			}
		});
		return pending;
	}

	private void applyResolvedMediaInfo(MediaInfo resolved) {
		if (resolved != null) {
			keepStaticAudioMetadata(getMediaInfo(), resolved);
			setMediaInfo(resolved);
		}
	}

	boolean awaitMediaInfo(long timeout, TimeUnit unit) {
		if (url == null) {
			LOGGER.error("WebStream points to a null url.");
			return false;
		}
		try {
			applyResolvedMediaInfo(resolveMediaInfoInBackground().get(timeout, unit));
			return getMediaInfo() != null && getMediaInfo().isMediaParsed();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			LOGGER.debug("Interrupted while resolving the web stream \"{}\"", url);
		} catch (TimeoutException e) {
			// Other resources may still need this probe, so leave it running.
			LOGGER.debug("Timed out waiting for the web stream \"{}\"", url);
		} catch (ExecutionException e) {
			LOGGER.debug("Could not resolve the web stream \"{}\": {}", url, e.getCause().getMessage());
			LOGGER.trace("", e);
		}
		return false;
	}

	/**
	 * Browsing can choose an engine before the background probe has finished.
	 * Resolve again for the playback renderer before response headers or stream data are sent.
	 */
	public synchronized void prepareForPlayback() {
		resolve();
		if (getMediaInfo() != null && getMediaInfo().isMediaParsed() && !isInsideTranscodeFolder()) {
			setTranscodingSettings(resolveTranscodingSettings());
		}
	}

	@Override
	public synchronized void resolve() {
		if (!awaitMediaInfo(RESOLVE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
			return;
		}
		String radioBrowserUuid = getDirective(PlaylistFolder.DIRECTIVE_RADIOBROWSERUUID);
		if (radioBrowserUuid != null) {
			// Attempt to enhance the metadata via RADIOBROWSER API.
			RadioBrowser4j.backgroundLookupAndAddMetadata(url, radioBrowserUuid, mediaInfo);
		}
		String albumArtUri = getDirective(PlaylistFolder.DIRECTIVE_ALBUMART_URI);
		if (albumArtUri != null) {
			ThumbnailStore.enqueueThumbnailUpdate(albumArtUri, getFileName(), ThumbnailSource.PLAYLIST);
		}
		applyRatingDirective();
	}

	/**
	 * A container that knows its stream fills album, artist and genre itself, i.e. an AudioAddict channel.
	 */
	private static void keepStaticAudioMetadata(MediaInfo previous, MediaInfo resolved) {
		if (previous == null || resolved == null || previous == resolved || !previous.hasAudioMetadata()) {
			return;
		}
		MediaAudioMetadata staticMetadata = previous.getAudioMetadata();
		if (!resolved.hasAudioMetadata()) {
			resolved.setAudioMetadata(staticMetadata);
			return;
		}
		MediaAudioMetadata metadata = resolved.getAudioMetadata();
		if (StringUtils.isBlank(metadata.getAlbum())) {
			metadata.setAlbum(staticMetadata.getAlbum());
		}
		if (StringUtils.isBlank(metadata.getArtist())) {
			metadata.setArtist(staticMetadata.getArtist());
		}
		if (StringUtils.isBlank(metadata.getGenre())) {
			metadata.setGenre(staticMetadata.getGenre());
		}
	}

	protected String getDirective(String directive) {
		return directives == null ? null : directives.get(directive);
	}

	public Map<String, String> getPlaylistDirectives() {
		Map<String, String> result = directives == null ? new HashMap<>() : new HashMap<>(directives);
		if (StringUtils.isNotBlank(thumbURL)) {
			result.putIfAbsent(PlaylistFolder.DIRECTIVE_ALBUMART_URI, thumbURL);
		}
		return result;
	}

	private void applyRatingDirective() {
		String rating = getDirective(PlaylistFolder.DIRECTIVE_RATING);
		if (rating == null || getRating() != null) {
			return;
		}
		String value = rating.trim();
		try {
			setRating(Integer.valueOf(value));
		} catch (NumberFormatException e) {
			LOGGER.debug("Ignoring the rating directive \"{}\" of {} because it is not a number", value, url);
		}
	}

}
