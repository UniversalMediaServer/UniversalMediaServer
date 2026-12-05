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
package net.pms.store;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.store.item.RealFile;
import net.pms.util.TimeRange;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResumeObjTest {
	private static final long DURATION = 3600000;
	private static final long START = 1000000;
	@TempDir
	Path tempDir;
	private Path bookmark;
	private AtomicLong clock;
	private ResumeObj resume;
	private RealFile movie;

	@BeforeAll
	static void configure() throws Exception {
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@BeforeEach
	void prepare() throws Exception {
		bookmark = tempDir.resolve("movie.resume");
		Files.writeString(bookmark, "600000," + DURATION);
		clock = new AtomicLong(START);
		resume = new ResumeObj(bookmark.toFile(), clock::get);
		resume.read();
		resume.setMinDuration(30000);
		movie = new RealFile(null, tempDir.resolve("movie.mkv").toFile()) {
			@Override
			public long getLastStartPositionTime() {
				return START + 120000;
			}
		};
		MediaInfo media = new MediaInfo();
		media.setDuration(DURATION / 1000D);
		movie.setMediaInfo(media);
	}

	@Test
	void backwardSeekStopAndReloadKeepsRequestedPosition() {
		seekStopAndReload(120);
	}

	@Test
	void smallForwardSeekStopAndReloadKeepsRequestedPosition() {
		seekStopAndReload(610);
	}

	@Test
	void forwardSeekStopAndReloadDoesNotApplyRewindToSeek() {
		seekStopAndReload(1200);
	}

	@Test
	void seekToBeginningStopsResumingFromOldPosition() {
		seekStopAndReload(0);
	}

	@Test
	void seekNearEndDoesNotDeleteBookmarkWithoutWatching() {
		seekStopAndReload(3500);
	}

	@Test
	void playbackAfterSeekCountsOnlyTimeSinceLatestSeek() {
		clock.addAndGet(120000);
		resume.update(new TimeRange(1200D, null), movie);
		clock.addAndGet(40000);
		resume.stop(START, DURATION);
		assertEquals(1240000 - PMS.getConfiguration().getResumeRewind(), reloadOffset());
	}

	@Test
	void shortPlaybackAfterSeekAppliesRewindWithoutGoingBeforeSeek() {
		resume.update(new TimeRange(1200D, null), movie);
		clock.addAndGet(25000);
		resume.stop(START, DURATION);
		assertEquals(1200000 + Math.max(0, 25000 - PMS.getConfiguration().getResumeRewind()), reloadOffset());
	}

	@Test
	void shortPlaybackWithoutSeekPreservesExistingBookmark() {
		clock.addAndGet(1000);
		resume.stop(START, DURATION);
		assertEquals(600000, reloadOffset());
	}

	@Test
	void normalPlaybackStillSavesProgressWithConfiguredRewind() {
		clock.addAndGet(40000);
		resume.stop(START, DURATION);
		assertEquals(640000 - PMS.getConfiguration().getResumeRewind(), reloadOffset());
	}

	@Test
	void ordinaryItemSeekStopAndReloadIncludesAbsoluteSeekPosition() {
		clock.addAndGet(120000);
		movie.setLastStartPosition(1200);
		resume.stop(movie, START);
		assertEquals(1200000, reloadOffset());
	}

	@Test
	void firstPlaybackSeekCreatesBookmarkOnImmediateStop() throws Exception {
		Files.delete(bookmark);
		resume = new ResumeObj(bookmark.toFile(), clock::get);
		clock.addAndGet(120000);
		movie.setLastStartPosition(1200);
		resume.stop(movie, START);
		assertFalse(resume.noResume());
		assertEquals(1200000, reloadOffset());
	}

	@Test
	void shortFirstPlaybackWithoutSeekDoesNotCreateBookmark() throws Exception {
		Files.delete(bookmark);
		resume = new ResumeObj(bookmark.toFile(), clock::get);
		clock.addAndGet(1000);
		resume.stop(START, DURATION);
		assertFalse(Files.exists(bookmark));
	}

	@Test
	void ordinaryItemPlaybackAfterSeekExcludesTimeBeforeSeekAndOldBookmark() {
		clock.addAndGet(160000);
		movie.setLastStartPosition(1200);
		resume.stop(movie, START);
		assertEquals(1240000 - PMS.getConfiguration().getResumeRewind(), reloadOffset());
	}

	@Test
	void ordinaryItemSeekToZeroReplacesOldBookmark() {
		clock.addAndGet(120000);
		movie.setLastStartPosition(0);
		resume.stop(movie, START);
		assertEquals(0, reloadOffset());
	}

	@Test
	void ordinaryPlaybackFromBeginningDoesNotAddOldBookmark() {
		clock.addAndGet(160000);
		resume.stop(movie, START + 120000);
		assertEquals(40000 - PMS.getConfiguration().getResumeRewind(), reloadOffset());
	}

	@Test
	void seekWithoutPlaybackStopDoesNotOverwriteSavedBookmark() {
		resume.update(new TimeRange(1200D, null), movie);
		assertEquals(1200000, resume.getTimeOffset());
		assertEquals(600000, reloadOffset());
	}

	@Test
	void watchedEndingStillRemovesBookmark() {
		resume.update(new TimeRange(3500D, null), movie);
		clock.addAndGet(40000);
		resume.stop(START, DURATION);
		assertTrue(resume.isDone());
		assertTrue(resume.noResume());
	}

	@Test
	void seekStopAndResumeAgainContinuesFromSavedPosition() {
		seekStopAndReload(1200);
		ResumeObj nextPlayback = new ResumeObj(bookmark.toFile(), clock::get);
		nextPlayback.read();
		long restarted = clock.get();
		clock.addAndGet(40000);
		nextPlayback.stop(restarted, DURATION);
		assertEquals(1240000 - PMS.getConfiguration().getResumeRewind(), reloadOffset());
	}

	@Test
	void unknownDurationStillSavesSeekOnImmediateStop() {
		movie.setMediaInfo(null);
		resume.update(new TimeRange(1200D, null), movie);
		resume.stop(START, 0);
		assertEquals(1200000, reloadOffset());
	}

	private void seekStopAndReload(double seconds) {
		clock.addAndGet(120000);
		resume.update(new TimeRange(seconds, null), movie);
		assertEquals((long) (seconds * 1000), resume.getTimeOffset(), "Stream must start at the requested position");
		resume.stop(START, DURATION);
		assertTrue(Files.exists(bookmark), "A seek is not proof of completion");
		assertEquals((long) (seconds * 1000), reloadOffset(), "Reload must retain the seek position");
	}

	private long reloadOffset() {
		return new ResumeObj(bookmark.toFile(), clock::get).getTimeOffset();
	}
}
