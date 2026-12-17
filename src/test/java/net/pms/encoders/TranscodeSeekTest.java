package net.pms.encoders;

import java.io.File;
import java.io.InputStream;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.io.InternalJavaProcessImpl;
import net.pms.io.OutputParams;
import net.pms.io.ProcessWrapper;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.StoreItem;
import net.pms.store.item.RealFile;
import net.pms.util.TimeRange;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TranscodeSeekTest {
	private static class TestProcess extends InternalJavaProcessImpl {
		private final InputStream stream = InputStream.nullInputStream();
		private final CountDownLatch stopped = new CountDownLatch(1);
		private int unavailableReads;

		TestProcess() {
			super(null);
		}

		@Override
		public InputStream getInputStream(long seek) {
			if (unavailableReads > 0) {
				unavailableReads--;
				return null;
			}
			return stream;
		}

		@Override
		public boolean isDestroyed() {
			return stopped.getCount() == 0;
		}

		@Override
		public void stopProcess() {
			stopped.countDown();
		}
	}

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	private static StoreItem itemWithProcesses(TestProcess... processes) throws Exception {
		var remaining = Arrays.asList(processes).iterator();
		var engine = new FFMpegVideo() {
			@Override
			public ProcessWrapper launchTranscode(StoreItem item, MediaInfo media, OutputParams params) {
				params.setWaitBeforeStart(0);
				return remaining.next();
			}
		};
		var item = new RealFile(new Renderer((String) null), new File("video.mp4"));
		var media = new MediaInfo();
		media.setDuration(60.0);
		media.setMediaParser("test");
		item.setMediaInfo(media);
		item.setTranscodingSettings(new TranscodingSettings(engine, EncodingFormat.getVideoEncodingFormat("MPEGTS-MPEG2-AC3")));
		return item;
	}

	@Test
	void returnsReadyStreamsOnSuccessiveSeeksAndReusesTheLastOne() throws Exception {
		var processes = new TestProcess[5];
		Arrays.setAll(processes, i -> new TestProcess());
		var item = itemWithProcesses(processes);
		assertSame(processes[0].stream, item.getInputStream(new TimeRange(0.0, null)));
		// Four ready replacements would take at least four seconds with a fixed delay per seek.
		assertTimeout(Duration.ofSeconds(3), () -> {
			for (int i = 1; i < processes.length; i++) {
				assertSame(processes[i].stream, item.getInputStream(new TimeRange((double) i, null)));
			}
		});
		assertSame(processes[4].stream, item.getInputStream(new TimeRange(4.0, null)));
		for (int i = 0; i < processes.length - 1; i++) {
			assertTrue(processes[i].stopped.await(2, TimeUnit.SECONDS));
		}
		assertFalse(processes[4].isDestroyed());
	}

	@Test
	void waitsForAReplacementStreamThatIsNotReadyOnReturnFromLaunch() throws Exception {
		var first = new TestProcess();
		var replacement = new TestProcess();
		replacement.unavailableReads = 1;
		var item = itemWithProcesses(first, replacement);
		assertSame(first.stream, item.getInputStream(new TimeRange(0.0, null)));
		assertSame(replacement.stream, item.getInputStream(new TimeRange(2.0, null)));
	}

	@Test
	void retriesTheSameSeekAfterLaunchReturnsNull() throws Exception {
		var first = new TestProcess();
		var replacement = new TestProcess();
		var item = itemWithProcesses(first, null, replacement);
		assertSame(first.stream, item.getInputStream(new TimeRange(0.0, null)));
		assertNull(item.getInputStream(new TimeRange(2.0, null)));
		assertSame(replacement.stream, item.getInputStream(new TimeRange(2.0, null)));
		assertSame(replacement.stream, item.getInputStream(new TimeRange(2.0, null)));
	}
}
