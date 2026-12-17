package net.pms.encoders;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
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
		var params = new OutputParams(config);
		params.setMediaRenderer(renderer);
		params.setHlsConfiguration(HlsHelper.getByKey("LD_NONE"));
		params.setTimeSeek(segment * HlsHelper.DEFAULT_TARGETDURATION);
		params.setTimeEnd((segment + 1) * HlsHelper.DEFAULT_TARGETDURATION);
		return HlsTranscodeCache.open(item, item.getMediaInfo(), params, command);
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

	// Exercise the real process and filesystem lifecycle on any OS without requiring FFmpeg.
	public static class SegmentWriter {
		public static void main(String[] arguments) throws IOException {
			var args = Arrays.asList(arguments);
			Path temp = Path.of(args.get(0));
			Files.write(temp.resolve("arguments"), args);
			double start = args.contains("-ss") ? Double.parseDouble(args.get(args.indexOf("-ss") + 1)) : 0;
			if (args.contains("-vf")) {
				String filter = args.get(args.indexOf("-vf") + 1);
				int trim = filter.lastIndexOf("trim=start=");
				if (trim >= 0) {
					start = Double.parseDouble(filter.substring(trim + "trim=start=".length()));
				}
			}
			Files.writeString(temp.resolve("starts"), start + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			if (Files.deleteIfExists(temp.resolve("fail-once"))) {
				return;
			}
			int count = args.contains("-segment_times") ? 1 + args.get(args.indexOf("-segment_times") + 1).split(",").length : 1;
			Path dir = Path.of(args.get(args.size() - 1)).getParent();
			for (int i = 0; i < count; i++) {
				Files.writeString(dir.resolve(i + ".ts"), String.valueOf(start + 6 * i));
			}
		}
	}
}
