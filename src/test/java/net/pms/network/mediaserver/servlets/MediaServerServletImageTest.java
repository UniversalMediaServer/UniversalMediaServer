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

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.pms.media.MediaInfo;
import net.pms.parsers.ParserTest;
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

class MediaServerServletImageTest {
	private static final Server SERVER = new Server();
	private static final LocalConnector CONNECTOR = new LocalConnector(SERVER);
	private static File file;
	private static byte[] image;

	@BeforeAll
	static void startServer() throws Exception {
		ParserTest.setUpClass();
		file = ParserTest.getTestFile("image-jpeg.jpg");
		Renderer renderer = new Renderer((String) null);
		MediaInfo mediaInfo = new MediaInfo();
		mediaInfo.setImageCount(1);
		RealFile item = new RealFile(renderer, file);
		item.setMediaInfo(mediaInfo);

		ServletContextHandler context = new ServletContextHandler();
		context.addServlet(new ServletHolder(new HttpServlet() {
			@Override
			protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
				MediaServerServlet.sendMediaResponse(req, resp, renderer, item, "PNG_LRG_image.png");
			}
		}), "/*");
		SERVER.addConnector(CONNECTOR);
		SERVER.setHandler(context);
		SERVER.start();
		image = request(null).getContentBytes();
	}

	@AfterAll
	static void stopServer() throws Exception {
		SERVER.stop();
	}

	@Test
	void convertedImageIsLargerThanTheFile() {
		assertTrue(image.length > file.length());
	}

	@Test
	void openEndedRangeReturnsTheWholeConvertedImage() throws Exception {
		assertRange("bytes=0-", 0, image.length - 1);
	}

	@Test
	void rangeAfterTheEndOfTheFileIsServed() throws Exception {
		int start = (int) file.length() + 10;
		assertRange("bytes=" + start + "-", start, image.length - 1);
	}

	@Test
	void rangeStopsAtTheRequestedByte() throws Exception {
		assertRange("bytes=10-99", 10, 99);
	}

	@Test
	void singleByteRangesReturnOneByte() throws Exception {
		assertRange("bytes=0-0", 0, 0);
		assertRange("bytes=10-10", 10, 10);
	}

	@Test
	void suffixRangeCountsFromTheEndOfTheConvertedImage() throws Exception {
		assertRange("bytes=-20", image.length - 20, image.length - 1);
	}

	@Test
	void wholeImageIsSentWithoutAUsableRange() throws Exception {
		for (String range : new String[] {null, "bytes=" + image.length + "-"}) {
			HttpTester.Response response = request(range);
			assertEquals(200, response.getStatus());
			assertNull(response.get("Content-Range"));
			assertArrayEquals(image, response.getContentBytes());
		}
	}

	private static void assertRange(String range, int start, int end) throws Exception {
		HttpTester.Response response = request(range);
		assertEquals(206, response.getStatus());
		assertEquals("bytes " + start + "-" + end + "/" + image.length, response.get("Content-Range"));
		assertEquals(String.valueOf(end - start + 1), response.get("Content-Length"));
		assertArrayEquals(Arrays.copyOfRange(image, start, end + 1), response.getContentBytes());
	}

	private static HttpTester.Response request(String range) throws Exception {
		String header = range == null ? "" : "Range: " + range + "\r\n";
		ByteBuffer request = ByteBuffer.wrap(("GET / HTTP/1.1\r\nHost: localhost\r\n" + header + "\r\n").getBytes());
		return HttpTester.parseResponse(CONNECTOR.getResponse(request));
	}
}
