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
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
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

	@BeforeAll
	static void startServer(@TempDir Path tempDir) throws Exception {
		previousConfiguration = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		Renderer renderer = new Renderer((String) null);
		Path file = Files.writeString(tempDir.resolve("movie.mp4"), "abcde");
		RealFile item = new RealFile(renderer, file.toFile());
		item.setMediaInfo(new MediaInfo());

		// Supply the resolved resource without registering a UPnP renderer.
		ServletContextHandler context = new ServletContextHandler();
		context.addServlet(new ServletHolder(new HttpServlet() {
			@Override
			protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
				MediaServerServlet.sendMediaResponse(req, resp, renderer, item, item.getName());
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
