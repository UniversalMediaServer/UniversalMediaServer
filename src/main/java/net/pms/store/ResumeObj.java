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

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.function.LongSupplier;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.util.TimeRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResumeObj {

	private static final UmsConfiguration CONFIGURATION = PMS.getConfiguration();
	private static final Logger LOGGER = LoggerFactory.getLogger(ResumeObj.class);
	private static final int DAYS = 3600 * 24 * 1000;

	public static final String CLEAN_REG = "_hash_(\\d+)";

	private final File file;
	private final LongSupplier currentTime;
	private long offsetTime;
	private long resDuration;
	private long minDur;
	private Long seekPosition;
	private long seekTime;

	public ResumeObj(File f) {
		this(f, System::currentTimeMillis);
	}

	ResumeObj(File f, LongSupplier currentTime) {
		this.currentTime = currentTime;
		offsetTime = 0;
		resDuration = 0;
		file = f;
		minDur = CONFIGURATION.getMinimumWatchedPlayTime();
	}

	public void setMinDuration(long dur) {
		if (dur == 0) {
			dur = CONFIGURATION.getMinimumWatchedPlayTime();
		}
		minDur = dur;
	}

	public void read() {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
			String str;
			while ((str = in.readLine()) != null) {
				String[] tmp = str.split(",");
				offsetTime = Long.parseLong(tmp[0]);
				if (tmp.length > 1) {
					resDuration = Long.parseLong(tmp[1]);
				}
				break;
			}
		} catch (IOException e) {
		}
	}

	public File getResumeFile() {
		return file;
	}

	public boolean noResume() {
		return (offsetTime == 0);
	}

	public long getTimeOffset() {
		if (seekPosition != null) {
			return seekPosition;
		}
		if (isDone()) {
			return 0;
		}
		read();
		return offsetTime;
	}

	public boolean isDone() {
		return !file.exists();
	}

	public void update(TimeRange range, StoreResource r) {
		if (range.isStartOffsetAvailable() && Double.isFinite(range.getStart()) && range.getStart() >= 0) {
			// A seek is an absolute position, not time spent watching. Keep it
			// available to the stream and persist it when playback stops.
			seekPosition = (long) (range.getStart() * 1000);
			seekTime = currentTime.getAsLong();
		}
	}

	public void stop(long startTime, long expDuration) {
		long now = currentTime.getAsLong();
		long thisPlay = Math.max(0, now - (seekPosition != null ? Math.max(startTime, seekTime) : startTime));
		long duration = thisPlay + (seekPosition != null ? seekPosition : offsetTime);

		if (thisPlay < minDur || thisPlay < CONFIGURATION.getResumeRewind()) {
			// Even an immediate stop must remember an explicit seek, including
			// backward seeks and zero. A brief ordinary play keeps its bookmark.
			if (seekPosition != null) {
				save(Math.max(seekPosition, duration - CONFIGURATION.getResumeRewind()), expDuration);
			}
			return;
		}

		if (expDuration > minDur && duration >= (expDuration * CONFIGURATION.getResumeBackFactor())) {
			// We've seen the whole video (likely)
			file.delete();
			offsetTime = 0;
			seekPosition = null;
			return;
		}

		LOGGER.debug("Resume stop. This segment " + thisPlay + " new time " + duration);
		save(Math.max(0, duration - CONFIGURATION.getResumeRewind()), expDuration);
	}

	/**
	 * Stops an original item, whose requested position is absolute rather than
	 * relative to a previously saved resume bookmark.
	 */
	void stop(StoreItem item, long startTime) {
		offsetTime = 0;
		seekPosition = null;
		if (item.getLastStartPosition() > 0 || item.getLastStartPositionTime() > startTime) {
			seekPosition = (long) (item.getLastStartPosition() * 1000);
			seekTime = Math.max(startTime, item.getLastStartPositionTime());
		}
		long duration = item.getMediaInfo() == null ? 0 : (long) (item.getMediaInfo().getDurationInSeconds() * 1000);
		stop(startTime, duration);
	}

	private void save(long position, long expDuration) {
		offsetTime = position;
		resDuration = expDuration;
		seekPosition = null;
		write(offsetTime, expDuration, file);
	}

	private static File resumePath() {
		File path = new File(CONFIGURATION.getDataFile("resume"));
		path.mkdirs();
		return path;
	}

	private static File resumeFile(StoreItem r) {
		String wName = r.getName().replaceAll("[:\\[\\]\n\r]", "").trim();
		String fName = wName + "_hash_" + r.resumeHash() + ".resume";
		return new File(resumePath(), fName);
	}

	public static File[] resumeFiles() {
		File path = resumePath();
		return path.listFiles();
	}

	/**
	 * Creates a "Resume" version of the incoming resource, which is a video
	 * that has a particular starting point past the beginning.
	 *
	 * @param originalResource
	 * @return
	 */
	public static ResumeObj create(StoreItem originalResource) {
		// resume is off bail early
		if (!originalResource.renderer.getUmsConfiguration().isResumeEnabled()) {
			return null;
		}

		// no file no resume
		File resumeFile = resumeFile(originalResource);
		if (!resumeFile.exists()) {
			return null;
		}

		ResumeObj res = new ResumeObj(resumeFile);
		res.read();
		if (res.noResume()) {
			return null;
		}

		if (originalResource.getMediaInfo() != null) {
			double dur = originalResource.getMediaInfo().getDurationInSeconds();
			if (dur == 0.0 || dur == StoreResource.TRANS_SIZE) {
				//TODO : investigate why setting original resource mediaInfo
				//duration seems never been set to TRANS_SIZE
				originalResource.getMediaInfo().setDuration(res.resDuration / 1000.0);
			}
		}

		res.setMinDuration(originalResource.minPlayTime());

		return res;
	}

	public static ResumeObj store(StoreItem r, long startTime) {
		File f = resumeFile(r);
		ResumeObj obj = new ResumeObj(f);
		obj.setMinDuration(r.minPlayTime());
		obj.stop(r, startTime);
		if (obj.noResume()) {
			return null;
		}
		return obj;
	}

	private static void write(long time, long duration, File f) {
		try {
			try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
				out.write(time + "," + duration);
				out.flush();
				out.close();
				if (CONFIGURATION.getResumeKeepTime() > 0) {
					PMS.get().addTempFile(f, CONFIGURATION.getResumeKeepTime() * DAYS);
				}
			}
		} catch (IOException e) {
		}
	}

}
