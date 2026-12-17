package net.pms.encoders;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.pms.PMS;
import net.pms.configuration.FormatConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.io.OutputParams;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import net.pms.util.ProcessUtil;
import net.pms.util.ProgramExecutableType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class HlsTranscodeCacheTest {
	private static final List<String> VIDEO = List.of("-an", "-c:v", "libx264", "-metadata", "title=video");
	private static final List<String> AUDIO = List.of("-vn", "-c:a", "aac", "-map", "0:a:1", "-metadata", "title=audio");

	@TempDir
	Path temp;
	private RealFile item;
	private Renderer renderer;
	private UmsConfiguration config;
	private List<String> command;

	@BeforeEach
	void setup() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		config = new UmsConfiguration(false) {
			@Override
			public File getTempFolder() {
				return temp.toFile();
			}
		};
		PMS.setConfiguration(config);
		renderer = new Renderer((String) null) {
			@Override
			public UmsConfiguration getUmsConfiguration() {
				return config;
			}
		};
		item = new RealFile(renderer, temp.resolve("film.mkv").toFile());
		var media = new MediaInfo();
		media.setDuration(55.375);
		item.setMediaInfo(media);
		Path classes = Path.of(SegmentWriter.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		String java = ProcessHandle.current().info().command().orElseThrow();
		command = List.of(java, "-cp", classes.toString(), SegmentWriter.class.getName(), temp.toString(), "-i", "film.mkv");
	}

	private InputStream open(int segment) throws IOException {
		return open(segment, "LD_NONE", List.of());
	}

	private InputStream open(int segment, String rendition, List<String> options) throws IOException {
		var params = new OutputParams(config);
		params.setMediaRenderer(renderer);
		params.setHlsConfiguration(HlsHelper.getByKey(rendition));
		params.setTimeSeek(segment * HlsHelper.DEFAULT_TARGETDURATION);
		params.setTimeEnd((segment + 1) * HlsHelper.DEFAULT_TARGETDURATION);
		var args = new ArrayList<>(command);
		args.addAll(options);
		return HlsTranscodeCache.open(item, item.getMediaInfo(), params, args);
	}

	private static String contents(InputStream stream) throws IOException {
		try (stream) {
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private static List<String> readTogether(InputStream first, InputStream second) throws Exception {
		try (var pool = Executors.newFixedThreadPool(2)) {
			var ready = new CountDownLatch(2);
			var gate = new CountDownLatch(1);
			var requests = new ArrayList<Future<String>>();
			for (InputStream stream : List.of(first, second)) {
				requests.add(pool.submit(() -> {
					ready.countDown();
					gate.await();
					return contents(stream);
				}));
			}
			assertTrue(ready.await(10, TimeUnit.SECONDS));
			gate.countDown();
			return List.of(requests.get(0).get(15, TimeUnit.SECONDS), requests.get(1).get(15, TimeUnit.SECONDS));
		}
	}

	private String read(int segment) throws IOException {
		try (InputStream stream = open(segment)) {
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	@Test
	void sharesAWorkerAcrossConcurrentRequestsAndSeeks() throws Exception {
		var pool = Executors.newFixedThreadPool(3);
		try {
			List<Callable<String>> requests = List.of(() -> read(2), () -> read(0), () -> read(2));
			var results = pool.invokeAll(requests);
			assertEquals("12.0", results.get(0).get());
			assertEquals("0.0", results.get(1).get());
			assertEquals("12.0", results.get(2).get());
		} finally {
			pool.shutdownNow();
		}
		assertEquals("18.0", read(3));
		assertEquals("54.0", read(9));
		assertEquals("48.0", read(8));
		assertEquals("6.0", read(1));
		assertEquals(List.of("0.0", "48.0"), Files.readAllLines(temp.resolve("starts")));
	}

	@Test
	void retriesWhenAnEncoderExitsBeforeProducingTheSegment() throws Exception {
		Files.createFile(temp.resolve("fail-once"));
		assertThrows(IOException.class, () -> read(1));
		assertEquals("6.0", read(1));
		assertEquals(List.of("0.0", "0.0"), Files.readAllLines(temp.resolve("starts")));
	}

	@Test
	void seeksAfterOpeningTransportStreamsToPreserveTheFirstKeyframe() throws Exception {
		item.getMediaInfo().setContainer(FormatConfiguration.MPEGTS);
		assertEquals("54.0", read(9));
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertFalse(args.contains("-ss"));
		assertEquals("trim=start=48.0", args.get(args.indexOf("-vf") + 1));
	}

	@Test
	void outputSeekPreservesExistingVideoFilters() throws Exception {
		item.getMediaInfo().setContainer(FormatConfiguration.MPEGTS);
		command = new ArrayList<>(command);
		command.addAll(List.of("-vf", "scale=640:360"));
		assertEquals("54.0", read(9));
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertEquals("scale=640:360,trim=start=48.0", args.get(args.indexOf("-vf") + 1));
		assertEquals(args.indexOf("-vf"), args.lastIndexOf("-vf"));
	}

	@Test
	void servesTheFinalSegmentAtFractionalFrameRates() throws IOException {
		assertFinalSegment(1080, 3);
	}

	@Test
	void servesTheFinalSegmentAtFractionalFrameRatesAfterSeeking() throws IOException {
		assertFinalSegment(2519, 7);
	}

	private void assertFinalSegment(int frameCount, int lastSegment) throws IOException {
		var paths = config.getFFmpegPaths();
		Path ffmpeg = paths.getDefaultPath();
		if (ffmpeg == null || !Files.isExecutable(ffmpeg)) {
			ffmpeg = paths.getPath(ProgramExecutableType.INSTALLED);
		}
		assumeTrue(ffmpeg != null && Files.isExecutable(ffmpeg), "FFmpeg is required for segment encoding");
		Path input = temp.resolve("fractional-frame-rate.mp4");
		String log = ProcessUtil.runWithTimeout(15000, ffmpeg.toString(), "-v", "error", "-nostdin",
			"-f", "lavfi", "-i", "testsrc2=size=160x90:rate=60000/1001", "-frames:v", Integer.toString(frameCount),
			"-c:v", "libx264", "-preset", "fast", "-g", "240", "-threads", "2", input.toString());
		assertTrue(Files.isRegularFile(input) && Files.size(input) > 0, log);
		item.getMediaInfo().setDuration(frameCount * 1001.0 / 60000);
		command = List.of(ffmpeg.toString(), "-v", "error", "-i", input.toString(), "-an", "-copyts", "-start_at_zero",
			"-c:v", "libx264", "-preset", "superfast", "-threads", "2");

		try (InputStream stream = open(lastSegment)) {
			assertEquals(0x47, stream.read());
		}
	}

	@Test
	void closingAnUnreadStreamDoesNotLaunchAProcess() throws Exception {
		var stream = open(0);
		assertEquals(0, stream.read(new byte[0]));
		stream.close();
		assertThrows(IOException.class, stream::read);
		assertFalse(Files.exists(temp.resolve("starts")));
	}

	@Test
	void sharesOneProcessForSeparateAudioAndVideoAndReusesBothOutputs() throws Exception {
		assertEquals(List.of("audio:0.0", "video:0.0"), readTogether(
			open(0, "NONE_AAC-LC_1", AUDIO), open(0, "LD_NONE", VIDEO)));
		assertEquals("video:18.0", contents(open(3, "LD_NONE", VIDEO)));
		assertEquals("audio:12.0", contents(open(2, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(List.of("0.0"), Files.readAllLines(temp.resolve("starts")));
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertEquals(1, args.stream().filter("-i"::equals).count());
		assertEquals(2, args.stream().filter("-f"::equals).count());
		assertTrue(args.indexOf("title=video") < args.indexOf("title=audio"));
	}

	@Test
	void retriesAfterPreparingSharedOutputsFails() throws Exception {
		try (var audio = open(0, "NONE_AAC-LC_1", AUDIO);
			var video = open(0, "LD_NONE", VIDEO)) {
			try (var directories = Files.list(temp)) {
				Path batch = directories.filter(path -> path.getFileName().toString().startsWith("hls-")).findFirst().orElseThrow();
				Files.createFile(batch.resolve("stream-0"));
			}
			assertThrows(IOException.class, video::read);
			assertEquals("video:0.0", contents(open(0, "LD_NONE", VIDEO)));
			assertThrows(IOException.class, audio::read);
		}
		assertEquals(List.of("0.0"), Files.readAllLines(temp.resolve("starts")));
	}

	@Test
	void registersBothOutputsBeforeEitherStreamIsRead() throws Exception {
		try (var audio = open(0, "NONE_AAC-LC_1", AUDIO);
			var video = open(0, "LD_NONE", VIDEO)) {
			assertEquals("video:0.0", contents(video));
			assertEquals("audio:0.0", contents(audio));
		}
		assertEquals(1, Files.readAllLines(temp.resolve("starts")).size());
	}

	@Test
	void omitsAnOutputCancelledBeforeTheWorkerStarts() throws Exception {
		try (var audio = open(0, "NONE_AAC-LC_1", AUDIO);
			var video = open(0, "LD_NONE", VIDEO)) {
			audio.close();
			assertEquals("video:0.0", contents(video));
		}
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertFalse(args.contains("title=audio"));
		assertEquals(1, args.stream().filter("-f"::equals).count());
	}

	@Test
	void retriesBothOutputsAfterASharedWorkerFails() throws Exception {
		Files.createFile(temp.resolve("fail-once"));
		assertThrows(ExecutionException.class, () -> readTogether(
			open(0, "LD_NONE", VIDEO), open(0, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(List.of("video:0.0", "audio:0.0"), readTogether(
			open(0, "LD_NONE", VIDEO), open(0, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(List.of("0.0", "0.0"), Files.readAllLines(temp.resolve("starts")));
	}

	@Test
	void preservesAMuxedRenditionAlongsideAlternativeAudio() throws Exception {
		var muxed = List.of("-map", "0:V", "-map", "0:a:0", "-c:v", "libx264", "-c:a", "aac", "-metadata", "title=muxed");
		assertEquals(List.of("audio:0.0", "muxed:0.0"), readTogether(
			open(0, "NONE_AAC-LC_1", AUDIO), open(0, "LD_AAC-LC_0", muxed)));
		assertEquals(1, Files.readAllLines(temp.resolve("starts")).size());
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertEquals(2, args.stream().filter("-c:a"::equals).count());
		assertEquals(2, args.stream().filter("-bsf:a"::equals).count());
		assertTrue(args.indexOf("title=muxed") < args.indexOf("title=audio"));
	}

	@Test
	void sharesOutOfOrderRequestsWithinASeekWindow() throws Exception {
		assertEquals(List.of("video:30.0", "audio:24.0"), readTogether(
			open(5, "LD_NONE", VIDEO), open(4, "NONE_AAC-LC_1", AUDIO)));
		assertEquals("audio:42.0", contents(open(7, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(List.of("24.0"), Files.readAllLines(temp.resolve("starts")));
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertEquals(1, args.stream().filter("-ss"::equals).count());
		assertEquals(2, args.stream().filter("48.0"::equals).count());
	}

	@Test
	void preservesSeparateOutputFiltersWhenSeekingInTransportStreams() throws Exception {
		item.getMediaInfo().setContainer(FormatConfiguration.MPEGTS);
		var video = new ArrayList<>(VIDEO);
		video.addAll(List.of("-filter_complex", "scale=640:360"));
		assertEquals(List.of("audio:30.0", "video:24.0"), readTogether(
			open(5, "NONE_AAC-LC_1", AUDIO), open(4, "LD_NONE", video)));
		var args = Files.readAllLines(temp.resolve("arguments"));
		assertFalse(args.contains("-ss"));
		assertEquals("scale=640:360,trim=start=24.0", args.get(args.indexOf("-filter_complex") + 1));
		assertEquals("atrim=start=24.0", args.get(args.indexOf("-af") + 1));
		assertEquals(1, args.stream().filter("-force_key_frames"::equals).count());
		assertEquals(1, args.stream().filter("-bsf:a"::equals).count());
	}

	@Test
	void lateAudioSelectionDoesNotRestartTheCachedVideo() throws Exception {
		assertEquals("video:0.0", contents(open(0, "LD_NONE", VIDEO)));
		assertEquals("audio:0.0", contents(open(0, "NONE_AAC-LC_1", AUDIO)));
		assertEquals("video:12.0", contents(open(2, "LD_NONE", VIDEO)));
		assertEquals(2, Files.readAllLines(temp.resolve("starts")).size());
	}

	@Test
	void differentVideoQualitiesKeepIndependentOutputs() throws Exception {
		var highDefinition = List.of("-an", "-c:v", "libx264", "-s:v", "1280x720", "-metadata", "title=hd");
		assertEquals(List.of("video:0.0", "hd:0.0"), readTogether(
			open(0, "LD_NONE", VIDEO), open(0, "HD_NONE", highDefinition)));
		assertEquals(2, Files.readAllLines(temp.resolve("starts")).size());
	}

	@Test
	void keepsDifferentInputOptionsAndTimeWindowsApart() throws Exception {
		var first = open(0, "LD_NONE", VIDEO);
		command = new ArrayList<>(command);
		command.addAll(command.indexOf("-i"), List.of("-headers", "User-Agent: another-client"));
		assertEquals(List.of("video:0.0", "audio:0.0"), readTogether(first, open(0, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(2, Files.readAllLines(temp.resolve("starts")).size());
		assertEquals(List.of("video:24.0", "audio:48.0"), readTogether(
			open(4, "LD_NONE", VIDEO), open(8, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(4, Files.readAllLines(temp.resolve("starts")).size());
	}

	@Test
	void closingOneReaderDoesNotStopTheOtherOutput() throws Exception {
		Path hold = Files.createFile(temp.resolve("hold"));
		try (var audio = open(0, "NONE_AAC-LC_1", AUDIO);
			var video = open(3, "LD_NONE", VIDEO);
			var pool = Executors.newFixedThreadPool(2)) {
			var audioRead = pool.submit(() -> assertThrows(IOException.class, audio::readAllBytes));
			var videoRead = pool.submit(() -> contents(video));
			long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
			while (!Files.exists(temp.resolve("running")) && System.nanoTime() < deadline) {
				Thread.sleep(10);
			}
			assertTrue(Files.exists(temp.resolve("running")));
			audio.close();
			audioRead.get(10, TimeUnit.SECONDS);
			Files.delete(hold);
			assertEquals("video:18.0", videoRead.get(10, TimeUnit.SECONDS));
		}
		assertEquals("audio:0.0", contents(open(0, "NONE_AAC-LC_1", AUDIO)));
		assertEquals(1, Files.readAllLines(temp.resolve("starts")).size());
	}

	// Exercise the real process and filesystem lifecycle on any OS without requiring FFmpeg.
	public static class SegmentWriter {
		public static void main(String[] arguments) throws Exception {
			var args = Arrays.asList(arguments);
			Path temp = Path.of(args.get(0));
			double start = args.contains("-ss") ? Double.parseDouble(args.get(args.indexOf("-ss") + 1)) : 0;
			if (args.contains("-vf")) {
				String filter = args.get(args.indexOf("-vf") + 1);
				int trim = filter.lastIndexOf("trim=start=");
				if (trim >= 0) {
					start = Double.parseDouble(filter.substring(trim + "trim=start=".length()));
				}
			}
			try (var channel = FileChannel.open(temp.resolve("writer.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
				var lock = channel.lock()) {
				Files.write(temp.resolve("arguments"), args);
				Files.writeString(temp.resolve("starts"), start + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			}
			if (Files.deleteIfExists(temp.resolve("fail-once"))) {
				return;
			}
			Files.writeString(temp.resolve("running"), "ready");
			long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
			while (Files.exists(temp.resolve("hold")) && System.nanoTime() < deadline) {
				Thread.sleep(10);
			}
			int previous = 0;
			for (int position = 0; position < args.size(); position++) {
				if (!args.get(position).endsWith("/%d.ts")) {
					continue;
				}
				List<String> output = args.subList(previous, position);
				previous = position + 1;
				int count = output.contains("-segment_times") ? 1 + output.get(output.indexOf("-segment_times") + 1).split(",").length : 1;
				String title = output.contains("-metadata") ? output.get(output.indexOf("-metadata") + 1).substring("title=".length()) + ":" : "";
				double outputStart = start;
				for (String filter : List.of("-vf", "-filter_complex", "-af")) {
					if (output.contains(filter)) {
						String value = output.get(output.indexOf(filter) + 1);
						int trim = value.lastIndexOf("trim=start=");
						if (trim >= 0) {
							outputStart = Double.parseDouble(value.substring(trim + "trim=start=".length()));
						}
					}
				}
				Path dir = Path.of(args.get(position)).getParent();
				for (int i = 0; i < count; i++) {
					Files.writeString(dir.resolve(i + ".ts"), title + (outputStart + 6 * i));
				}
			}
		}
	}
}
