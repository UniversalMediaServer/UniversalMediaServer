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
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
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
		RealFile transcode = transcode(renderer, false, false);
		RealFile chunkedTranscode = transcode(chunkedRenderer, true, false);
		RealFile live = transcode(renderer, true, true);
		Path path = Files.write(tempDir.resolve("movie.mp4"), VIDEO);
		RealFile file = new RealFile(renderer, path.toFile());
		file.setMediaInfo(new MediaInfo());
		server = new Server();
		connector = new LocalConnector(server);
		server.addConnector(connector);
		ServletContextHandler context = new ServletContextHandler();
		ServletHolder servlet = new ServletHolder(new HttpServlet() {
			@Override
			protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
				RealFile item = switch (req.getRequestURI()) {
					case "/file" -> file;
					case "/chunked-transcode" -> chunkedTranscode;
					case "/live" -> live;
					default -> transcode;
				};
				Renderer requestRenderer = item == chunkedTranscode ? chunkedRenderer : renderer;
				MediaServerServlet.sendMediaResponse(req, resp, requestRenderer, item, item.getName());
			}
		});
		servlet.setAsyncSupported(true);
		context.addServlet(servlet, "/*");
		server.setHandler(context);
		server.start();
	}

	private static RealFile transcode(Renderer renderer, boolean emptyBuffer, boolean live) {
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
		SOURCE_OPENS.set(0);
		String rangeHeader = range == null ? "" : "Range: bytes=" + range + "\r\n";
		String request = "GET " + path + " HTTP/1.1\r\nHost: localhost\r\n" + rangeHeader + "Connection: close\r\n\r\n";
		return HttpTester.parseResponse(connector.getResponse(StandardCharsets.US_ASCII.encode(request), 10, TimeUnit.SECONDS));
	}

	@Test
	void wholeTranscodeHasNoInventedRangeOrLength() throws Exception {
		HttpTester.Response response = get("/transcode", "0-");
		assertEquals(200, response.getStatus());
		assertNull(response.get("Content-Range"));
		assertArrayEquals(VIDEO, response.getContentBytes());
		assertEquals(1, SOURCE_OPENS.get());
	}

	@Test
	void liveStreamIgnoresByteRangesAndOpensItsSourceOnlyOnce() throws Exception {
		for (String range : new String[]{null, "0-0", "2-3", "1000-"}) {
			HttpTester.Response response = get("/live", range);
			assertEquals(200, response.getStatus(), range);
			assertNull(response.get("Content-Range"), range);
			assertNull(response.get("Content-Length"), range);
			assertEquals("none", response.get("Accept-Ranges"), range);
			assertArrayEquals(VIDEO, response.getContentBytes(), range);
			assertEquals(1, SOURCE_OPENS.get(), range);
		}
	}

	@Test
	void boundedProbeReturnsExactlyTheRequestedBytes() throws Exception {
		HttpTester.Response response = get("/transcode", "1-3");
		assertEquals(206, response.getStatus());
		assertEquals("bytes 1-3/*", response.get("Content-Range"));
		assertEquals("3", response.get("Content-Length"));
		assertArrayEquals(Arrays.copyOfRange(VIDEO, 1, 4), response.getContentBytes());
	}

	@Test
	void oneByteProbeIsDistinctFromAFullResponse() throws Exception {
		HttpTester.Response response = get("/transcode", "0-0");
		assertEquals(206, response.getStatus());
		assertEquals("bytes 0-0/*", response.get("Content-Range"));
		assertEquals("1", response.get("Content-Length"));
		assertArrayEquals(new byte[] {VIDEO[0]}, response.getContentBytes());
	}

	@Test
	void headProbeReturnsRangeHeadersWithoutOpeningTheTranscode() throws Exception {
		SOURCE_OPENS.set(0);
		String request = "HEAD /transcode HTTP/1.1\r\nHost: localhost\r\nRange: bytes=0-0\r\nConnection: close\r\n\r\n";
		HttpTester.Response response = HttpTester.parseHeadResponse(connector.getResponse(request, 10, TimeUnit.SECONDS));
		assertEquals(206, response.getStatus());
		assertEquals("bytes 0-0/*", response.get("Content-Range"));
		assertEquals("1", response.get("Content-Length"));
		assertEquals(0, SOURCE_OPENS.get());
	}

	@Test
	void chunkedTranscodeDoesNotUseTheCurrentlyAvailableBytesAsItsLength() throws Exception {
		HttpTester.Response whole = get("/chunked-transcode", "0-");
		assertEquals(200, whole.getStatus());
		assertNull(whole.get("Content-Range"));
		assertArrayEquals(VIDEO, whole.getContentBytes());

		HttpTester.Response bounded = get("/chunked-transcode", "1-3");
		assertEquals(206, bounded.getStatus());
		assertEquals("bytes 1-3/*", bounded.get("Content-Range"));
		assertEquals("3", bounded.get("Content-Length"));
		assertArrayEquals(Arrays.copyOfRange(VIDEO, 1, 4), bounded.getContentBytes());

		HttpTester.Response single = get("/chunked-transcode", "0-0");
		assertEquals(206, single.getStatus());
		assertEquals("bytes 0-0/*", single.get("Content-Range"));
		assertEquals("1", single.get("Content-Length"));
		assertArrayEquals(new byte[] {VIDEO[0]}, single.getContentBytes());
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
		assertFileRange("1-3", 1, 3);
		assertFileRange("3-9", 3, 5);
	}

	@Test
	void knownLengthFileWithoutUsableRangeReturnsTheWholeFile() throws Exception {
		for (String range : new String[] {null, "3-1", "6-"}) {
			HttpTester.Response response = get("/file", range);
			assertEquals(200, response.getStatus(), range);
			assertNull(response.get("Content-Range"), range);
			assertEquals(String.valueOf(VIDEO.length), response.get("Content-Length"), range);
			assertArrayEquals(VIDEO, response.getContentBytes(), range);
		}
	}

	private static void assertFileRange(String range, int start, int end) throws Exception {
		HttpTester.Response response = get("/file", range);
		assertEquals(206, response.getStatus(), range);
		assertEquals("bytes " + start + "-" + end + "/" + VIDEO.length, response.get("Content-Range"), range);
		assertEquals(String.valueOf(end - start + 1), response.get("Content-Length"), range);
		assertArrayEquals(Arrays.copyOfRange(VIDEO, start, end + 1), response.getContentBytes(), range);
	}

	@Test
	void knownLengthFileKeepsItsRangeAndLength() throws Exception {
		HttpTester.Response response = get("/file", "0-");
		assertEquals(206, response.getStatus());
		assertEquals("bytes 0-5/6", response.get("Content-Range"));
		assertEquals("6", response.get("Content-Length"));
		assertArrayEquals(VIDEO, response.getContentBytes());
	}
}
