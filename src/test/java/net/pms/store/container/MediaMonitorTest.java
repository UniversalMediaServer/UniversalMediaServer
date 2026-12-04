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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MediaMonitorTest {

	@Test
	void previewNearEndDoesNotCountAsWatched() {
		// Issue #6444: 4.285 seconds of browsing, seeking to 5252.548 seconds.
		assertFalse(MediaMonitor.isFullyPlayed(5299.04, 4.285, 5256.832672019685, 30, 4875.1168));
	}

	@Test
	void fullPlaybackFromReportedLogStillCountsAsWatched() {
		assertTrue(MediaMonitor.isFullyPlayed(5552.64, 5543.34, 11095.98221826141, 30, 5108.4288));
	}

	@Test
	void resumedPlaybackMustMeetBothThresholds() {
		assertFalse(MediaMonitor.isFullyPlayed(1000, 5, 955, 30, 920));
		assertTrue(MediaMonitor.isFullyPlayed(1000, 31, 981, 30, 920));
		assertFalse(MediaMonitor.isFullyPlayed(1000, 31, 531, 30, 920));
	}

	@Test
	void normalPlaybackStillUsesCompletionThreshold() {
		assertFalse(MediaMonitor.isFullyPlayed(1000, 919, 919, 30, 920));
		assertTrue(MediaMonitor.isFullyPlayed(1000, 920, 920, 30, 920));
	}

	@Test
	void minimumPlayTimeIsStrictAndConfigurable() {
		assertFalse(MediaMonitor.isFullyPlayed(1000, 30, 980, 30, 920));
		assertTrue(MediaMonitor.isFullyPlayed(1000, 30.001, 980, 30, 920));
		assertFalse(MediaMonitor.isFullyPlayed(1000, 31, 981, 60, 920));
		assertTrue(MediaMonitor.isFullyPlayed(1000, 61, 981, 60, 920));
		assertTrue(MediaMonitor.isFullyPlayed(1000, 1, 981, 0, 920));
	}

	@Test
	void unknownDurationDoesNotBypassMinimumPlayTime() {
		assertFalse(MediaMonitor.isFullyPlayed(0, 0, 0, 30, 0));
		assertFalse(MediaMonitor.isFullyPlayed(0, 5, 5005, 30, 0));
		assertFalse(MediaMonitor.isFullyPlayed(0, 30, 30, 30, 0));
		assertTrue(MediaMonitor.isFullyPlayed(0, 31, 31, 30, 0));
	}

	@Test
	void missingPlaybackStartCannotBeReplacedBySeekOffset() {
		assertFalse(MediaMonitor.isFullyPlayed(1000, 0, 1000, 30, 920));
		assertFalse(MediaMonitor.isFullyPlayed(1000, 0, 1000, 0, 920));
	}
}
