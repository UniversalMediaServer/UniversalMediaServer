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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
	private static final long COLLECT_NANOS = TimeUnit.MILLISECONDS.toNanos(50);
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

	private record Profile(Object resource, Renderer renderer, long modified, List<String> input, double first, double end, boolean subtitles, boolean seekInOutput) { }

	private record Output(List<String> options, boolean video) { }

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
		// Commands are built with all inputs before the output options. Stream selection
		// belongs to each output; compatible renditions can then share the same inputs.
		int inputEnd = command.lastIndexOf("-i") + 2;
		if (inputEnd < 2 || inputEnd > command.size()) {
			throw new IOException("HLS command has no input");
		}
		var input = new ArrayList<>(command.subList(0, inputEnd));
		input.removeIf(option -> "-an".equals(option) || "-vn".equals(option) || "-sn".equals(option));
		var options = new ArrayList<>(command.subList(inputEnd, command.size()));
		for (String global : List.of("-copyts", "-start_at_zero")) {
			if (options.remove(global)) {
				input.add(global);
			}
		}
		Profile profile = new Profile(id, params.getMediaRenderer(), item.getLastModified(), List.copyOf(input), first, end, subtitles, seekInOutput);
		Output output = new Output(List.copyOf(options), rendition.video.resolutionWidth >= 0);
		return new SegmentStream(acquire(profile, output, params), output, start);
	}

	private static synchronized Batch acquire(Profile profile, Output output, OutputParams params) throws IOException {
		for (Batch batch : BATCHES) {
			if (batch.profile.equals(profile) && !batch.failed() && batch.outputs.contains(output)) {
				batch.retain(output);
				return batch;
			}
		}
		for (Batch batch : BATCHES) {
			if (batch.profile.equals(profile) && !batch.failed() && batch.process == null &&
				(!output.video || batch.outputs.stream().noneMatch(Output::video))) {
				// Keep at most one video graph: unlabelled filter outputs must belong
				// to the first video output, never to an audio or another quality.
				batch.retain(output);
				HlsTranscodeCache.class.notifyAll();
				return batch;
			}
		}
		expire(false);
		Batch batch = new Batch(profile, params);
		BATCHES.add(batch);
		batch.retain(output);
		return batch;
	}

	private static synchronized void release(Batch batch, Output output) {
		batch.readers--;
		int remaining = batch.outputReaders.merge(output, -1, Integer::sum);
		if (batch.process == null && remaining == 0) {
			batch.outputs.remove(output);
			batch.outputReaders.remove(output);
			batch.invalid = batch.invalid || batch.outputs.isEmpty();
		}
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
				if (batch.process != null && batch.process.isAlive()) {
					batch.process.stopProcess();
				}
				batch.invalid = true;
				try {
					if (batch.process != null) {
						batch.process.join(1000);
					}
					if (batch.process == null || !batch.process.isAlive()) {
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
		final List<Output> outputs = new ArrayList<>();
		final Map<Output, Integer> outputReaders = new HashMap<>();
		final OutputParams params;
		long collectUntil;
		volatile ProcessWrapperImpl process;
		int readers;
		long lastUse = System.nanoTime();
		volatile boolean invalid;

		Batch(Profile profile, OutputParams params) throws IOException {
			this.profile = profile;
			this.params = params;
			double duration = profile.end - profile.first;
			count = profile.subtitles ? 1 : (int) Math.ceil(duration / SECONDS);
			directory = Files.createTempDirectory(profile.renderer.getUmsConfiguration().getTempFolder().toPath(), "hls-");
		}

		// Called with the cache lock held. Outputs remain fixed once the worker starts.
		void retain(Output output) {
			if (!outputs.contains(output)) {
				outputs.add(output);
			}
			outputReaders.merge(output, 1, Integer::sum);
			readers++;
		}

		private void start(BooleanSupplier cancelled) throws IOException {
			synchronized (HlsTranscodeCache.class) {
				if (collectUntil == 0) {
					collectUntil = System.nanoTime() + COLLECT_NANOS;
				}
				while (process == null && !invalid) {
					if (cancelled.getAsBoolean()) {
						throw new IOException("HLS segment stream was closed");
					}
					long remaining = collectUntil - System.nanoTime();
					if (remaining > 0 && !(outputs.stream().anyMatch(Output::video) && outputs.stream().anyMatch(output -> !output.video))) {
						try {
							TimeUnit.NANOSECONDS.timedWait(HlsTranscodeCache.class, remaining);
						} catch (InterruptedException e) {
							Thread.currentThread().interrupt();
							throw new InterruptedIOException("Interrupted while collecting HLS outputs");
						}
						continue;
					}
					try {
						outputs.sort(Comparator.comparing(Output::video).reversed());
						for (Output output : outputs) {
							Files.createDirectory(file(output, 0).getParent());
						}
						var args = command();
						params.setLog(true);
						process = new ProcessWrapperImpl(args.toArray(String[]::new), params);
						process.runInNewThread();
					} catch (IOException | RuntimeException e) {
						invalid = true;
						throw e;
					}
				}
				if (invalid) {
					throw new IOException("HLS batch is no longer available");
				}
			}
		}

		private List<String> command() {
			double first = profile.first;
			var args = new ArrayList<>(profile.input);
			args.addAll(List.of("-progress", directory.resolve("progress.log").toString()));
			if (first > 0 && (!profile.seekInOutput || profile.subtitles)) {
				// Resolved web media may have separate video and audio inputs.
				for (int i = args.size() - 1; i >= 0; i--) {
					if ("-i".equals(args.get(i))) {
						args.addAll(i, List.of("-ss", Double.toString(first)));
					}
				}
			}
			for (Output output : outputs) {
				args.addAll(outputCommand(output));
			}
			return args;
		}

		private List<String> outputCommand(Output output) {
			double first = profile.first;
			double duration = profile.end - first;
			var args = new ArrayList<>(output.options);
			if (first > 0 && profile.seekInOutput && !profile.subtitles) {
				// Keep absolute frame timestamps across independently encoded windows.
				if (args.contains("-c:a")) {
					args.addAll(List.of("-af", "atrim=start=" + first));
				}
				if (output.video) {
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
			// Bound the output on its original timeline, including delayed encoder frames.
			args.addAll(List.of("-to", Double.toString(profile.end)));
			if (profile.subtitles) {
				args.addAll(List.of("-f", "webvtt", file(output, 0).toString()));
			} else {
				if (args.contains("-c:a")) {
					// Exclude audio encoder priming and padding outside this window.
					args.addAll(List.of("-bsf:a", "noise=drop='lt(pts*tb," + first + ")+gte(pts*tb," + profile.end + ")'"));
				}
				if (output.video) {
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
				args.add(file(output, 0).getParent().toString().replace("%", "%%") + "/%d.ts");
			}
			return args;
		}

		boolean failed() {
			return invalid || process != null && (process.isDestroyed() || (!process.isAlive() && !process.isSuccess()));
		}

		Path file(Output output, int index) {
			return directory.resolve("stream-" + outputs.indexOf(output)).resolve(profile.subtitles ? "subtitles.vtt" : index + ".ts");
		}

		InputStream read(Output output, double start, BooleanSupplier cancelled) throws IOException {
			start(cancelled);
			int index = (int) ((start - profile.first) / SECONDS);
			long deadline = System.nanoTime() + STALL_NANOS;
			long lastProgress = 0;
			// The segment muxer closes one file before it opens the next.
			while (process.isAlive() && (index + 1 == count || !Files.exists(file(output, index + 1)))) {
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
				Path segment = file(output, index);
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
		private final Output output;
		private final double start;
		private Batch batch;
		private InputStream input;
		private volatile boolean closed;

		SegmentStream(Batch batch, Output output, double start) {
			this.batch = batch;
			this.output = output;
			this.start = start;
		}

		private synchronized InputStream stream() throws IOException {
			if (closed) {
				throw new IOException("HLS segment stream is closed");
			}
			if (input == null) {
				try {
					input = batch.read(output, start, () -> closed);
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
						release(batch, output);
					batch = null;
					input = InputStream.nullInputStream();
				}
			}
		}
	}
}
