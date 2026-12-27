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
package net.pms.encoders;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.pms.media.MediaInfo;
import net.pms.store.StoreItem;

/**
 * Stateless VOD playlists for fixed HLS outputs. Each segment has its own bounded FFmpeg process.
 */
public final class ResourceVariantHls {

	private static final double TARGET_DURATION = HlsHelper.DEFAULT_TARGETDURATION;
	private static final int MAX_SEGMENTS = 100000;
	private static final Pattern SEGMENT_NAME = Pattern.compile("segment-(0|[1-9][0-9]{0,8})\\.ts");

	public record Segment(double start, double duration) {
	}

	private ResourceVariantHls() {
	}

	public static boolean supports(StoreItem source) {
		MediaInfo media = source.getMediaInfo();
		if (source.isUnboundedLiveStream() || media == null || !media.isVideo()) {
			return false;
		}
		double duration = media.getDurationInSeconds();
		return Double.isFinite(duration) && duration > 0 && Math.ceil(duration / TARGET_DURATION) <= MAX_SEGMENTS;
	}

	public static Segment segment(StoreItem source, String filename) {
		Matcher matcher = SEGMENT_NAME.matcher(filename);
		if (!supports(source) || !matcher.matches()) {
			return null;
		}
		double start = Integer.parseInt(matcher.group(1)) * TARGET_DURATION;
		double remaining = source.getMediaInfo().getDurationInSeconds() - start;
		return remaining > 0 ? new Segment(start, Math.min(TARGET_DURATION, remaining)) : null;
	}

	public static String playlist(StoreItem source) {
		if (!supports(source)) {
			throw new IllegalArgumentException("Fixed HLS needs a finite video duration");
		}
		double duration = source.getMediaInfo().getDurationInSeconds();
		int count = (int) Math.ceil(duration / TARGET_DURATION);
		StringBuilder playlist = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:");
		playlist.append((int) Math.ceil(TARGET_DURATION));
		playlist.append("\n#EXT-X-MEDIA-SEQUENCE:0\n#EXT-X-PLAYLIST-TYPE:VOD\n#EXT-X-INDEPENDENT-SEGMENTS\n");
		for (int index = 0; index < count; index++) {
			if (index > 0) {
				// Independently encoded segments restart their transport timestamps and continuity counters.
				playlist.append("#EXT-X-DISCONTINUITY\n");
			}
			double segmentDuration = Math.min(TARGET_DURATION, duration - index * TARGET_DURATION);
			playlist.append("#EXTINF:").append(String.format(Locale.ROOT, "%.6f", segmentDuration)).append(",\n");
			playlist.append("segment-").append(index).append(".ts\n");
		}
		return playlist.append("#EXT-X-ENDLIST\n").toString();
	}
}
