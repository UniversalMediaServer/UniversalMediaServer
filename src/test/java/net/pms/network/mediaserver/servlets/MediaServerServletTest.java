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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.IcyMetadataSource;
import net.pms.store.item.RealFile;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.http.HttpTester;
import org.eclipse.jetty.server.LocalConnector;
import org.eclipse.jetty.server.Server;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaServerServletTest {
	private static final Server SERVER = new Server();
	private static final LocalConnector CONNECTOR = new LocalConnector(SERVER);
	private static UmsConfiguration previousConfiguration;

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
			return getInputStream();
		}
	}

	@BeforeAll
	static void startServer(@TempDir Path tempDir) throws Exception {
		previousConfiguration = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		Renderer renderer = new Renderer((String) null);
		Path file = Files.writeString(tempDir.resolve("movie.mp4"), "abcde");
		RealFile item = new RealFile(renderer, file.toFile());
		item.setMediaInfo(new MediaInfo());
		RealFile liveAudio = new LiveAudio(renderer, Files.writeString(tempDir.resolve("radio.mp3"), "radio"));

		// Supply the resolved resource without registering a UPnP renderer.
		ServletContextHandler context = new ServletContextHandler();
		context.addServlet(new ServletHolder(new HttpServlet() {
			@Override
			protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
				RealFile source = "/radio.mp3".equals(req.getPathInfo()) ? liveAudio : item;
				MediaServerServlet.sendMediaResponse(req, resp, renderer, source, source.getName());
			}
		}), "/ums/*");
		SERVER.addConnector(CONNECTOR);
		SERVER.setHandler(context);
		SERVER.start();
	}

	@AfterAll
	static void stopServer() throws Exception {
		try {
			SERVER.stop();
		} finally {
			PMS.setConfiguration(previousConfiguration);
		}
	}

	@Test
	void servesSingleByteRanges() throws Exception {
		assertResponse("bytes=0-0", 206, "bytes 0-0/5", "a");
		assertResponse("bytes=2-2", 206, "bytes 2-2/5", "c");
		assertResponse("bytes=4-", 206, "bytes 4-4/5", "e");
		assertResponse("bytes=-1", 206, "bytes 4-4/5", "e");
	}

	@Test
	void servesSingleByteRangeHeadersForHead() throws Exception {
		String request = "HEAD /ums/movie.mp4 HTTP/1.1\r\nHost: localhost\r\nRange: bytes=0-0\r\n\r\n";
		HttpTester.Response response = HttpTester.parseHeadResponse(CONNECTOR.getResponse(request, 5, TimeUnit.SECONDS));
		assertEquals(206, response.getStatus());
		assertEquals("bytes 0-0/5", response.get("Content-Range"));
		assertEquals("1", response.get("Content-Length"));
	}

	@Test
	void ignoresByteRangesForLiveIcyStreams() throws Exception {
		String request = "GET /ums/radio.mp3 HTTP/1.1\r\nHost: localhost\r\nRange: bytes=0-0\r\nIcy-MetaData: 1\r\n\r\n";
		HttpTester.Response response = HttpTester.parseResponse(CONNECTOR.getResponse(request, 5, TimeUnit.SECONDS));
		assertEquals(200, response.getStatus());
		assertEquals("none", response.get("Accept-Ranges"));
		assertNull(response.get("Content-Range"));
		assertEquals(Integer.toString(IcyMetadataSource.DEFAULT_ICY_METAINT), response.get("icy-metaint"));
		assertEquals("radio", response.getContent());
	}

	@Test
	void servesLargerRangesUpToTheEndOfTheFile() throws Exception {
		assertResponse("bytes=1-3", 206, "bytes 1-3/5", "bcd");
		assertResponse("bytes=3-9", 206, "bytes 3-4/5", "de");
	}

	@Test
	void servesFullFileWithoutAUsableRange() throws Exception {
		assertResponse(null, 200, null, "abcde");
		assertResponse("bytes=3-1", 200, null, "abcde");
		assertResponse("bytes=5-", 200, null, "abcde");
	}

	private static void assertResponse(String range, int status, String contentRange, String body) throws Exception {
		String header = range == null ? "" : "Range: " + range + "\r\n";
		String request = "GET /ums/movie.mp4 HTTP/1.1\r\nHost: localhost\r\n" + header + "\r\n";
		HttpTester.Response response = HttpTester.parseResponse(CONNECTOR.getResponse(request));
		assertEquals(status, response.getStatus(), range);
		assertEquals(contentRange, response.get("Content-Range"), range);
		assertEquals(String.valueOf(body.length()), response.get("Content-Length"), range);
		assertEquals(body, response.getContent(), range);
	}
}
