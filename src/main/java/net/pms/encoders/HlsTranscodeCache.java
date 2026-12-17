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

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import net.pms.io.OutputParams;
import net.pms.io.ProcessWrapperImpl;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.StoreItem;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shares a bounded run of independently playable segments between requests. */
final class HlsTranscodeCache {
	private static final Logger LOGGER = LoggerFactory.getLogger(HlsTranscodeCache.class);
	private static final int SEGMENTS_PER_BATCH = 4;
	private static final double SECONDS = HlsHelper.DEFAULT_TARGETDURATION;
	private static final double BATCH_SECONDS = SEGMENTS_PER_BATCH * SECONDS;
	private static final int MAX_IDLE_BATCHES = 16;
	private static final long STALL_NANOS = TimeUnit.MINUTES.toNanos(2);
	private static final long IDLE_NANOS = TimeUnit.MINUTES.toNanos(2);
	private static final List<Batch> BATCHES = new ArrayList<>();

	static {
		var cleaner = Executors.newSingleThreadScheduledExecutor(task -> {
			Thread thread = new Thread(task, "HLS segment cleanup");
			thread.setDaemon(true);
			return thread;
		});
		cleaner.scheduleWithFixedDelay(() -> expire(false), 30, 30, TimeUnit.SECONDS);
		Runtime.getRuntime().addShutdownHook(new Thread(() -> expire(true), "HLS shutdown"));
	}

	private HlsTranscodeCache() {
	}

	private record Profile(Object resource, Renderer renderer, long modified, List<String> command, double first, double end, boolean subtitles, boolean seekInOutput) { }

	static InputStream open(StoreItem item, MediaInfo media, OutputParams params, List<String> command) throws IOException {
		var rendition = params.getHlsConfiguration();
		boolean subtitles = rendition.isSubtitle() && rendition.video.resolutionWidth < 0 && rendition.audioStream < 0;
		double end = media.getDurationInSeconds();
		var split = item.getSplitRange();
		if (split != null && split.isEndLimitAvailable()) {
			end = Math.min(end, split.getEndOrZero());
		}
		double start = subtitles ? (split == null ? 0 : split.getStartOrZero()) : params.getTimeSeek();
		if (!subtitles && params.getTimeEnd() > 0 && params.getTimeEnd() < start + SECONDS) {
			end = Math.min(end, params.getTimeEnd());
		}
		if (!Double.isFinite(start) || !Double.isFinite(end) || start < 0 || start >= end) {
			throw new IOException("HLS request is outside the media duration");
		}
		// Requests for any segment in the same window must select the same worker, even out of order.
		double first = start;
		if (!subtitles && start % SECONDS == 0) {
			double lower = split == null ? 0 : split.getStartOrZero();
			first = Math.max(start - start % BATCH_SECONDS, Math.ceil(lower / SECONDS) * SECONDS);
		}
		if (!subtitles) {
			end = Math.min(end, first - first % BATCH_SECONDS + BATCH_SECONDS);
		}
		Object id = item.getResourceId();
		if (id == null || params.getStdIn() != null) {
			id = item;
		}
		// The TS demuxer can seek past the preceding keyframe. Pushed sources cannot seek at all.
		boolean seekInOutput = params.getStdIn() != null || media.isMpegTS();
		Profile profile = new Profile(id, params.getMediaRenderer(), item.getLastModified(), List.copyOf(command), first, end, subtitles, seekInOutput);
		return new SegmentStream(profile, params, start);
	}

	private static synchronized Batch acquire(Profile profile, OutputParams params) throws IOException {
		for (Batch batch : BATCHES) {
			if (batch.profile.equals(profile) && !batch.failed()) {
				batch.readers++;
				return batch;
			}
		}
		expire(false);
		Batch batch = new Batch(profile, params);
		BATCHES.add(batch);
		batch.readers++;
		return batch;
	}

	private static synchronized void release(Batch batch) {
		batch.readers--;
		batch.lastUse = System.nanoTime();
	}

	private static synchronized void expire(boolean shutdown) {
		long now = System.nanoTime();
		int idle = 0;
		for (int i = BATCHES.size() - 1; i >= 0; i--) {
			Batch batch = BATCHES.get(i);
			if (!shutdown && batch.readers > 0) {
				continue;
			}
			idle++;
			if (shutdown || idle > MAX_IDLE_BATCHES || now - batch.lastUse >= IDLE_NANOS || batch.failed()) {
				if (batch.process.isAlive()) {
					batch.process.stopProcess();
				}
				batch.invalid = true;
				try {
					batch.process.join(1000);
					if (!batch.process.isAlive()) {
						FileUtils.deleteDirectory(batch.directory.toFile());
						BATCHES.remove(i);
					}
				} catch (IOException e) {
					LOGGER.debug("Could not remove HLS segments from {}", batch.directory, e);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return;
				}
			}
		}
	}

	private static final class Batch {
		final Profile profile;
		final int count;
		final Path directory;
		final ProcessWrapperImpl process;
		int readers;
		long lastUse = System.nanoTime();
		volatile boolean invalid;

		Batch(Profile profile, OutputParams params) throws IOException {
			this.profile = profile;
			double duration = profile.end - profile.first;
			count = profile.subtitles ? 1 : (int) Math.ceil(duration / SECONDS);
			directory = Files.createTempDirectory(profile.renderer.getUmsConfiguration().getTempFolder().toPath(), "hls-");
			try {
				var args = command();
				params.setLog(true);
				process = new ProcessWrapperImpl(args.toArray(String[]::new), params);
				process.runInNewThread();
			} catch (RuntimeException e) {
				FileUtils.deleteDirectory(directory.toFile());
				throw e;
			}
		}

		private List<String> command() {
			double first = profile.first;
			double duration = profile.end - first;
			var args = new ArrayList<>(profile.command);
			args.addAll(List.of("-progress", directory.resolve("progress.log").toString()));
			if (first > 0) {
				if (!profile.seekInOutput || profile.subtitles) {
					// Resolved web media may have separate video and audio inputs.
					for (int i = args.size() - 1; i >= 0; i--) {
						if ("-i".equals(args.get(i))) {
							args.addAll(i, List.of("-ss", Double.toString(first)));
						}
					}
				} else {
					// Keep absolute frame timestamps across independently encoded windows.
					if (args.contains("-c:a")) {
						args.addAll(List.of("-af", "atrim=start=" + first));
					}
					if (!args.contains("-vn")) {
						String trim = "trim=start=" + first;
						int graph = args.indexOf("-filter_complex");
						if (graph >= 0) {
							args.set(graph + 1, args.get(graph + 1) + "," + trim);
						} else {
							int filter = args.indexOf("-vf");
							if (filter >= 0) {
								args.set(filter + 1, args.get(filter + 1) + "," + trim);
							} else {
								args.addAll(List.of("-vf", trim));
							}
						}
					}
				}
			}
			// Bound the output on its original timeline, including delayed encoder frames.
			args.addAll(List.of("-to", Double.toString(profile.end)));
			if (profile.subtitles) {
				args.addAll(List.of("-f", "webvtt", file(0).toString()));
			} else {
				if (args.contains("-c:a")) {
					// Exclude audio encoder priming and padding outside this window.
					args.addAll(List.of("-bsf:a", "noise=drop='lt(pts*tb," + first + ")+gte(pts*tb," + profile.end + ")'"));
				}
				if (!args.contains("-vn")) {
					// Use the same batch-relative schedule as the segment muxer so frame rounding cannot accumulate.
					args.addAll(List.of("-force_key_frames", "expr:gte(t,n_forced*" + SECONDS + ")"));
				}
				// Explicit cut points keep the final audio encoder padding in the last segment.
				args.addAll(List.of("-f", "segment", "-segment_format", "mpegts", "-avoid_negative_ts", "disabled",
					"-segment_format_options", "mpegts_copyts=1:avoid_negative_ts=disabled:mpegts_flags=+initial_discontinuity"));
				if (count > 1) {
					var cuts = new ArrayList<String>();
					for (int i = 1; i < count; i++) {
						cuts.add(Double.toString(i * SECONDS));
					}
					args.addAll(List.of("-segment_times", String.join(",", cuts)));
				} else {
					args.addAll(List.of("-segment_time", Double.toString(duration + SECONDS)));
				}
				args.add(directory.toString().replace("%", "%%") + "/%d.ts");
			}
			return args;
		}

		boolean failed() {
			return invalid || process.isDestroyed() || (!process.isAlive() && !process.isSuccess());
		}

		Path file(int index) {
			return directory.resolve(profile.subtitles ? "subtitles.vtt" : index + ".ts");
		}

		InputStream read(double start, BooleanSupplier cancelled) throws IOException {
			int index = (int) ((start - profile.first) / SECONDS);
			long deadline = System.nanoTime() + STALL_NANOS;
			long lastProgress = 0;
			// The segment muxer closes one file before it opens the next.
			while (process.isAlive() && (index + 1 == count || !Files.exists(file(index + 1)))) {
				if (cancelled.getAsBoolean()) {
					throw new IOException("HLS segment stream was closed");
				}
				if (System.nanoTime() - deadline >= 0) {
					// Long seeks and slow encoders can legitimately run for several minutes.
					Path log = directory.resolve("progress.log");
					long progress = Files.exists(log) ? Files.size(log) : 0;
					if (progress == lastProgress) {
						process.stopProcess();
						throw new IOException("FFmpeg stopped reporting progress for the HLS segment");
					}
					lastProgress = progress;
					deadline = System.nanoTime() + STALL_NANOS;
				}
				try {
					process.join(50);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new InterruptedIOException("Interrupted while waiting for HLS segment");
				}
			}
			if (failed()) {
				throw new IOException("FFmpeg could not produce the requested HLS segment");
			}
			try {
				Path segment = file(index);
				if (Files.size(segment) == 0) {
					throw new IOException("FFmpeg produced an empty HLS segment");
				}
				return Files.newInputStream(segment);
			} catch (IOException e) {
				invalid = true;
				throw e;
			}
		}
	}

	/** Start reading outside StoreItem's lock so audio and video may be requested together. */
	private static final class SegmentStream extends InputStream {
		private final Profile profile;
		private final OutputParams params;
		private final double start;
		private Batch batch;
		private InputStream input;
		private volatile boolean closed;

		SegmentStream(Profile profile, OutputParams params, double start) {
			this.profile = profile;
			this.params = params;
			this.start = start;
		}

		private synchronized InputStream stream() throws IOException {
			if (closed) {
				throw new IOException("HLS segment stream is closed");
			}
			if (input == null) {
				batch = acquire(profile, params);
				try {
					input = batch.read(start, () -> closed);
				} catch (IOException | RuntimeException e) {
					close();
					throw e;
				}
			}
			return input;
		}

		@Override
		public int read() throws IOException {
			return finishAtEnd(stream().read());
		}

		@Override
		public int read(byte[] data, int offset, int length) throws IOException {
			Objects.checkFromIndexSize(offset, length, data.length);
			return length == 0 ? 0 : finishAtEnd(stream().read(data, offset, length));
		}

		private int finishAtEnd(int result) throws IOException {
			if (result == -1) {
				releaseInput();
			}
			return result;
		}

		@Override
		public synchronized int available() throws IOException {
			return input == null ? 0 : input.available();
		}

		@Override
		public void close() throws IOException {
			closed = true;
			releaseInput();
		}

		private synchronized void releaseInput() throws IOException {
			if (batch != null) {
				try {
					if (input != null) {
						input.close();
					}
				} finally {
					release(batch);
					batch = null;
					input = InputStream.nullInputStream();
				}
			}
		}
	}
}
