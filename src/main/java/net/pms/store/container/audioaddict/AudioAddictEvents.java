package net.pms.store.container.audioaddict;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.pms.external.audioaddict.AudioAddictEventDto;
import net.pms.external.audioaddict.AudioAddictService;
import net.pms.external.audioaddict.Platform;
import net.pms.renderers.Renderer;

/**
 * Upcoming events (scheduled show episodes) of a network. Each event contributes the current,
 * already aired episode as a directly playable item (when available) plus a container holding the
 * show's older, on-demand episodes. The episode content URLs are signed and expire, so the children
 * are rebuilt when the event list is refreshed by AudioAddictService.
 */
public class AudioAddictEvents extends AudioAddictFolder {

	private static final Logger LOGGER = LoggerFactory.getLogger(AudioAddictEvents.class.getName());

	private final Platform network;
	private List<AudioAddictEventDto> renderedEvents;

	public AudioAddictEvents(Renderer renderer, Platform network) {
		super(renderer, "Events", network, null);
		this.network = network;
	}

	@Override
	public void discoverChildren() {
		refreshChildren();
	}

	@Override
	public boolean isRefreshNeeded() {
		// Check the event cache on browse because the signed content URLs expire.
		return true;
	}

	@Override
	public void doRefreshChildren() {
		refreshChildren();
	}

	@Override
	public synchronized void clearChildren() {
		super.clearChildren();
		renderedEvents = null;
	}

	@Override
	public synchronized boolean refreshChildren() {
		List<AudioAddictEventDto> events = AudioAddictService.get().getUpcomingEvents(network);
		// The provider returns the same list until the cached event data expires.
		if (events == renderedEvents || events.isEmpty() && getChildren().isEmpty()) {
			return false;
		}
		clearChildren();
		LOGGER.debug("{} : adding {} events.", network.displayName, events.size());
		for (AudioAddictEventDto event : events) {
			// Every event we list has a playable content stream (that is what makes currentEpisode
			// non-null), so it is a directly playable top-level item.
			if (event.currentEpisode != null) {
				addChild(AudioAddictFileStream.from(renderer, event.currentEpisode));
			}
			// Older episodes of the show go into their own (lazily filled) container.
			if (event.showSlug != null && event.ondemandEpisodeCount > 0) {
				addChild(new AudioAddictShowEpisodes(renderer, network, event.showSlug, event.showName, event.albumArt));
			}
		}
		renderedEvents = events;
		return true;
	}
}
