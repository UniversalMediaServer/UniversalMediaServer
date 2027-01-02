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
package net.pms.network.mediaserver.servlets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.IcyMetadataSource;
import net.pms.store.StoreResource;
import net.pms.store.item.RealFile;
import net.pms.util.ByteRange;
import net.pms.util.Range;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.http.HttpTester;
import org.eclipse.jetty.server.LocalConnector;
import org.eclipse.jetty.server.Server;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaServerServletRangeTest {
	private static final byte[] VIDEO = new byte[] {0x47, 1, 2, 3, 4, 5};
	private static Server server;
	private static LocalConnector connector;
	private static UmsConfiguration previousConfiguration;
	private static final AtomicInteger SOURCE_OPENS = new AtomicInteger();

	private static final class LiveAudio extends RealFile implements IcyMetadataSource {
		LiveAudio(Renderer renderer, Path file) {
			super(renderer, file.toFile());
		}

		@Override
		public long length() {
			return TRANS_SIZE;
		}

		@Override
		public boolean isUnboundedLiveStream() {
			return true;
		}

		@Override
		public InputStream getIcyInputStream(int metaInt) {
			SOURCE_OPENS.incrementAndGet();
			return getInputStream();
		}
	}

	@BeforeAll
	static void startServer(@TempDir Path tempDir) throws Exception {
		previousConfiguration = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		Renderer renderer = new Renderer((String) null);
		Renderer chunkedRenderer = new Renderer((String) null) {
			@Override
			public boolean isChunkedTransfer() {
				return true;
			}
		};
		RealFile radio = new LiveAudio(renderer, Files.writeString(tempDir.resolve("radio.mp3"), "radio"));
		RealFile large = new RealFile(renderer, new File("large.mp4")) {
			@Override
			public long length() {
				return 2_300_228_360L;
			}

			@Override
			public InputStream getInputStream(Range range) {
				SOURCE_OPENS.incrementAndGet();
				assertEquals(2_300_228_359L, range.asByteRange().getStartOrZero());
				return new ByteArrayInputStream(VIDEO);
			}
		};
		RealFile transcode = stream(renderer, false, false);
		RealFile bufferedSource = stream(chunkedRenderer, true, false);
		RealFile live = stream(renderer, true, true);
		Path path = Files.write(tempDir.resolve("movie.mp4"), VIDEO);
		RealFile file = new RealFile(renderer, path.toFile()) {
			@Override
			public InputStream getInputStream() {
				SOURCE_OPENS.incrementAndGet();
				return super.getInputStream();
			}
		};
		file.setMediaInfo(new MediaInfo());
		server = new Server();
		connector = new LocalConnector(server);
		server.addConnector(connector);
		ServletContextHandler context = new ServletContextHandler();
		ServletHolder servlet = new ServletHolder(new HttpServlet() {
			@Override
			protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
				RealFile item = switch (req.getRequestURI()) {
					case "/file" -> file;
					case "/large" -> large;
					case "/radio" -> radio;
					case "/buffered" -> bufferedSource;
					case "/live" -> live;
					default -> transcode;
				};
				Renderer requestRenderer = item == bufferedSource ? chunkedRenderer : renderer;
				MediaServerServlet.sendMediaResponse(req, resp, requestRenderer, item, item.getName());
			}
		});
		servlet.setAsyncSupported(true);
		context.addServlet(servlet, "/*");
		server.setHandler(context);
		server.start();
	}

	private static RealFile stream(Renderer renderer, boolean emptyBuffer, boolean live) {
		return new RealFile(renderer, new File("video.ts")) {
			@Override
			public long length() {
				return StoreResource.TRANS_SIZE;
			}

			@Override
			public String getMimeType() {
				return "video/MP2T";
			}

			@Override
			public boolean isUnboundedLiveStream() {
				return live;
			}

			@Override
			public InputStream getInputStream(Range range) {
				SOURCE_OPENS.incrementAndGet();
				int offset = range instanceof ByteRange bytes ? Math.toIntExact(bytes.getStart()) : 0;
				return new ByteArrayInputStream(VIDEO, offset, VIDEO.length - offset) {
					@Override
					public int available() {
						// A live stream may produce bytes after available() returns zero.
						return emptyBuffer ? 0 : super.available();
					}
				};
			}
		};
	}

	@AfterAll
	static void stopServer() throws Exception {
		try {
			if (server != null) {
				server.stop();
			}
		} finally {
			PMS.setConfiguration(previousConfiguration);
		}
	}

	private static HttpTester.Response get(String path, String range) throws Exception {
		return request("GET", path, range);
	}

	private static HttpTester.Response request(String method, String path, String range) throws Exception {
		SOURCE_OPENS.set(0);
		String rangeHeader = range == null ? "" : "Range: bytes=" + range + "\r\n";
		String icy = "/radio".equals(path) ? "Icy-MetaData: 1\r\n" : "";
		String request = method + " " + path + " HTTP/1.1\r\nHost: localhost\r\n" + rangeHeader + icy + "Connection: close\r\n\r\n";
		String raw = connector.getResponse(request, 10, TimeUnit.SECONDS);
		if ("HEAD".equals(method)) {
			assertTrue(raw.endsWith("\r\n\r\n"));
			assertEquals(0, SOURCE_OPENS.get());
			return HttpTester.parseHeadResponse(raw);
		}
		assertEquals(1, SOURCE_OPENS.get());
		return HttpTester.parseResponse(raw);
	}

	@Test
	void wholeTranscodeHasNoInventedRangeOrLength() throws Exception {
		for (String range : new String[]{null, "0-", "-1", "0-" + (StoreResource.TRANS_SIZE - 1)}) {
			HttpTester.Response response = get("/transcode", range);
			assertEquals(200, response.getStatus(), range);
			assertNull(response.get("Content-Range"), range);
			assertNull(response.get("Content-Length"), range);
			assertArrayEquals(VIDEO, response.getContentBytes(), range);
		}
	}

	@Test
	void liveStreamIgnoresByteRangesAndOpensItsSourceOnlyOnce() throws Exception {
		for (String range : new String[]{null, "0-0", "2-3", "1000-"}) {
			HttpTester.Response response = get("/live", range);
			assertLiveHeaders(response);
			assertArrayEquals(VIDEO, response.getContentBytes(), range);
		}
		assertLiveHeaders(request("HEAD", "/live", "2-3"));
	}

	@Test
	void ignoresByteRangesForLiveIcyStreams() throws Exception {
		for (String method : new String[]{"HEAD", "GET"}) {
			HttpTester.Response response = request(method, "/radio", "0-0");
			assertLiveHeaders(response);
			assertEquals(Integer.toString(IcyMetadataSource.DEFAULT_ICY_METAINT), response.get("icy-metaint"));
			if ("GET".equals(method)) {
				assertEquals("radio", response.getContent());
			}
		}
	}

	private static void assertLiveHeaders(HttpTester.Response response) {
		assertEquals(200, response.getStatus());
		assertNull(response.get("Content-Range"));
		assertNull(response.get("Content-Length"));
		assertEquals("none", response.get("Accept-Ranges"));
		assertEquals("close", response.get("Connection"));
	}

	@Test
	void boundedProbesLimitTheBodyEvenWhenAvailableIsZero() throws Exception {
		// The buffered source uses a chunked renderer but is still byte-seekable.
		// MediaServerVariantResponseTest covers isChunkedTranscode(renderer) == true.
		for (String path : new String[]{"/transcode", "/buffered"}) {
			assertRange(path, "0-0", 0, 0, "*");
			assertRange(path, "2-2", 2, 2, "*");
			assertRange(path, "1-3", 1, 3, "*");
		}
		HttpTester.Response whole = get("/buffered", "0-");
		assertEquals(200, whole.getStatus());
		assertNull(whole.get("Content-Range"));
		assertNull(whole.get("Content-Length"));
		assertArrayEquals(VIDEO, whole.getContentBytes());
	}

	@Test
	void lastByteProbeAboveTwoGiBUsesLongOffsets() throws Exception {
		HttpTester.Response response = get("/large", "2300228359-");
		assertEquals(206, response.getStatus());
		assertEquals("bytes 2300228359-2300228359/2300228360", response.get("Content-Range"));
		assertEquals("1", response.get("Content-Length"));
		assertArrayEquals(new byte[]{VIDEO[0]}, response.getContentBytes());
	}

	@Test
	void knownLengthFileServesSingleByteRanges() throws Exception {
		assertFileRange("0-0", 0, 0);
		assertFileRange("2-2", 2, 2);
		assertFileRange("5-5", 5, 5);
		assertFileRange("5-", 5, 5);
		assertFileRange("-1", 5, 5);
	}

	@Test
	void knownLengthFileServesLargerRanges() throws Exception {
		assertFileRange("0-", 0, 5);
		assertFileRange("1-3", 1, 3);
		assertFileRange("3-9", 3, 5);
	}

	@Test
	void knownLengthFileWithoutUsableRangeReturnsTheWholeFile() throws Exception {
		for (String range : new String[]{null, "3-1", "6-", "-0", "bad", "9223372036854775808-"}) {
			HttpTester.Response response = get("/file", range);
			assertEquals(200, response.getStatus(), range);
			assertNull(response.get("Content-Range"), range);
			assertEquals(String.valueOf(VIDEO.length), response.get("Content-Length"), range);
			assertArrayEquals(VIDEO, response.getContentBytes(), range);
		}
	}

	private static void assertFileRange(String range, int start, int end) throws Exception {
		assertRange("/file", range, start, end, String.valueOf(VIDEO.length));
	}

	private static void assertRange(String path, String range, int start, int end, String total) throws Exception {
		for (String method : new String[]{"HEAD", "GET"}) {
			HttpTester.Response response = request(method, path, range);
			assertEquals(206, response.getStatus(), range);
			assertEquals("bytes " + start + "-" + end + "/" + total, response.get("Content-Range"), range);
			assertEquals(String.valueOf(end - start + 1), response.get("Content-Length"), range);
			if ("GET".equals(method)) {
				assertArrayEquals(Arrays.copyOfRange(VIDEO, start, end + 1), response.getContentBytes(), range);
			}
		}
	}
}
