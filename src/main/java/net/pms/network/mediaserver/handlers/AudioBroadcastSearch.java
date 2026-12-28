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
package net.pms.network.mediaserver.handlers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.pms.network.mediaserver.handlers.message.SearchRequest;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.namespace.didl_lite.DIDL_LITE;
import net.pms.store.MediaStore;
import net.pms.store.StoreContainer;
import net.pms.store.StoreItem;
import net.pms.store.StoreResource;
import net.pms.store.container.MediaLibrary;
import net.pms.store.container.PlaylistFolder;
import net.pms.store.container.RealFolder;
import net.pms.store.container.UmsPlaylist;
import net.pms.store.container.VirtualFolder;
import net.pms.store.container.audioaddict.AudioAddictEpisodeChunk;
import net.pms.store.container.audioaddict.AudioAddictEvents;
import net.pms.store.container.audioaddict.AudioAddictFollowedPlaylists;
import net.pms.store.container.audioaddict.AudioAddictNetwork;
import net.pms.store.container.audioaddict.AudioAddictNetworkFilter;
import net.pms.store.container.audioaddict.AudioAddictPlatform;
import net.pms.store.container.audioaddict.AudioAddictPlaylists;
import net.pms.store.container.audioaddict.AudioAddictRadio;
import net.pms.store.container.audioaddict.AudioAddictRadioStream;
import net.pms.store.container.audioaddict.AudioAddictShowEpisodes;
import org.jupnp.support.contentdirectory.ContentDirectoryErrorCode;
import org.jupnp.support.contentdirectory.ContentDirectoryException;
import org.jupnp.support.model.SortCriterion;

public final class AudioBroadcastSearch {
	private static final Pattern CONJUNCTION = Pattern.compile("\\s*\\(*\\s*p\\s*\\)*(?:\\s*and\\s*\\(*\\s*p\\s*\\)*)?\\s*", Pattern.CASE_INSENSITIVE);
	private static final Comparator<StoreResource> BY_TITLE = Comparator.comparing(StoreResource::getName, String.CASE_INSENSITIVE_ORDER);
	private static final int UNSUPPORTED_SEARCH_CRITERIA = 708;

	private final SearchRequest request;
	private final String title;
	private final boolean exactTitle;

	private AudioBroadcastSearch(SearchRequest request, String title, boolean exactTitle) {
		this.request = request;
		this.title = title;
		this.exactTitle = exactTitle;
	}

	/**
	 * Recognizes a broadcast class predicate, optionally conjoined with a title predicate.
	 * Other searches are handled by the existing file search.
	 */
	public static AudioBroadcastSearch forRequest(SearchRequest request) throws ContentDirectoryException {
		String criteria = request.getSearchCriteria();
		if (criteria == null) {
			return null;
		}
		Matcher matcher = SearchRequestTokenizer.TOKENIZER_PATTERN.matcher(criteria);
		boolean broadcast = false;
		boolean exactTitle = false;
		boolean supported = true;
		String title = null;
		while (matcher.find()) {
			String property = matcher.group("property");
			String operator = matcher.group("op");
			String value = matcher.group("val");
			if ("upnp:class".equalsIgnoreCase(property) && DIDL_LITE.OBJECT_ITEM_AUDIOITEM_AUDIOBROADCAST_TYPE.equalsIgnoreCase(value)) {
				supported &= !broadcast && ("=".equals(operator) || "derivedfrom".equalsIgnoreCase(operator));
				broadcast = true;
			} else if ("dc:title".equalsIgnoreCase(property) && title == null) {
				exactTitle = "=".equals(operator);
				supported &= exactTitle || "contains".equalsIgnoreCase(operator);
				title = value.replace("\"\"", "\"").toLowerCase(Locale.ROOT);
			} else {
				supported = false;
			}
		}
		if (!broadcast) {
			return null;
		}
		String structure = matcher.replaceAll("p");
		if (
			!supported ||
			!CONJUNCTION.matcher(structure).matches() ||
			structure.chars().filter(character -> character == 'p' || character == 'P').count() != (title == null ? 1 : 2) ||
			!hasBalancedParentheses(structure)
		) {
			throw new ContentDirectoryException(UNSUPPORTED_SEARCH_CRITERIA, "Unsupported audio broadcast search criteria");
		}
		return new AudioBroadcastSearch(request, title, exactTitle);
	}

	private static boolean hasBalancedParentheses(String structure) {
		int depth = 0;
		for (int index = 0; index < structure.length(); index++) {
			char character = structure.charAt(index);
			if (character == '(') {
				depth++;
			} else if (character == ')' && --depth < 0) {
				return false;
			}
		}
		return depth == 0;
	}

	public List<StoreResource> findMatches(MediaStore store) throws ContentDirectoryException {
		String containerId = request.getContainerId();
		if (containerId == null || containerId.isEmpty()) {
			containerId = "0";
		}
		if (!(store.getResource(containerId) instanceof StoreContainer scope)) {
			throw new ContentDirectoryException(ContentDirectoryErrorCode.NO_SUCH_OBJECT);
		}
		Comparator<StoreResource> order = sortOrder();
		List<StoreResource> matches = new ArrayList<>();
		if (!(scope instanceof AudioAddictEvents || scope instanceof AudioAddictShowEpisodes || scope instanceof AudioAddictEpisodeChunk)) {
			collect(store, scope, new HashSet<>(), new HashSet<>(), matches);
		}
		matches.sort(order);
		return matches;
	}

	private Comparator<StoreResource> sortOrder() throws ContentDirectoryException {
		String orderBy = request.getSortCriteria();
		if (orderBy == null || orderBy.isBlank()) {
			return BY_TITLE;
		}
		SortCriterion[] criteria;
		try {
			criteria = SortCriterion.valueOf(orderBy);
		} catch (IllegalArgumentException ex) {
			throw new ContentDirectoryException(ContentDirectoryErrorCode.UNSUPPORTED_SORT_CRITERIA, ex.getMessage());
		}
		Comparator<StoreResource> order = BY_TITLE;
		for (SortCriterion sort : criteria) {
			if ("dc:title".equalsIgnoreCase(sort.getPropertyName())) {
				order = sort.isAscending() ? BY_TITLE : BY_TITLE.reversed();
			} else if (!"upnp:class".equalsIgnoreCase(sort.getPropertyName())) {
				throw new ContentDirectoryException(ContentDirectoryErrorCode.UNSUPPORTED_SORT_CRITERIA);
			}
		}
		return order;
	}

	private void collect(MediaStore store, StoreContainer container, Set<String> playlists,
			Set<String> channels, List<StoreResource> matches) {
		if (container instanceof PlaylistFolder && !playlists.add(container.getSystemName())) {
			return;
		}
		for (StoreResource child : store.getResources(container.getResourceId(), true)) {
			if (child instanceof StoreContainer folder) {
				// The media library already lists indexed playlists. Do not walk the shared filesystem.
				if (
					isAudioAddictBroadcastFolder(folder) ||
					folder instanceof MediaLibrary ||
					folder instanceof PlaylistFolder ||
					folder instanceof UmsPlaylist ||
					folder.getClass() == StoreContainer.class ||
					folder instanceof VirtualFolder &&
					!(folder instanceof RealFolder) ||
					containsPlaylistLibrary(folder, store.getMediaLibrary())
				) {
					collect(store, folder, playlists, channels, matches);
				}
			} else if (child instanceof StoreItem item && isMatchingBroadcast(store, item) && isNewChannel(item, channels)) {
				matches.add(item);
			}
		}
	}

	private boolean isMatchingBroadcast(MediaStore store, StoreItem item) {
		return item.isAudioBroadcast() && item.getFormat() != null && item.getFormat().isAudio() &&
				item.isCompatible() && store.isCodeValid(item) && matchesTitle(item);
	}

	private static boolean isNewChannel(StoreItem item, Set<String> channels) {
		if (item instanceof AudioAddictRadioStream stream && stream.getChannelId() != null) {
			return channels.add(stream.getNetworkShortName() + "/" + stream.getChannelId());
		}
		return true;
	}

	private boolean matchesTitle(StoreResource item) {
		if (title == null) {
			return true;
		}
		String itemTitle = item.getName().toLowerCase(Locale.ROOT);
		return exactTitle ? itemTitle.equals(title) : itemTitle.contains(title);
	}

	private static boolean isAudioAddictBroadcastFolder(StoreContainer folder) {
		// Radio and curated playlists can carry live streams. On-demand episode discovery fetches content from the provider.
		return folder instanceof AudioAddictPlatform || folder instanceof AudioAddictNetwork || folder instanceof AudioAddictRadio ||
				folder instanceof AudioAddictNetworkFilter || folder instanceof AudioAddictPlaylists || folder instanceof AudioAddictFollowedPlaylists;
	}

	private static boolean containsPlaylistLibrary(StoreContainer folder, MediaLibrary library) {
		for (StoreContainer parent = library.getPlaylistFolder(); parent != null; parent = parent.getParent()) {
			if (parent == folder) {
				return true;
			}
		}
		return false;
	}
}
