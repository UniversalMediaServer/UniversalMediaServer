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
import jakarta.servlet.AsyncContext;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.encoders.HlsHelper;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import net.pms.util.Range;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.http.HttpTester;
import org.eclipse.jetty.server.LocalConnector;
import org.eclipse.jetty.server.Server;
import org.junit.jupiter.api.Test;

class MediaServerServletHlsSubtitleTest {
	@Test
	void slowFullTrackSubtitleExtractionMustSurviveServletTimeout() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
		Renderer renderer = new Renderer((String) null);
		RealFile item = new RealFile(renderer, new File("film.mkv")) {
			@Override
			public InputStream getInputStream(Range range, HlsHelper.HlsConfiguration conf) {
				return new ByteArrayInputStream("WEBVTT\n\n".getBytes(StandardCharsets.UTF_8)) {
					private boolean delayed;

					@Override
					public synchronized int read(byte[] b, int off, int len) {
						if (!delayed) {
							delayed = true;
							try {
								Thread.sleep(800);
							} catch (InterruptedException e) {
								Thread.currentThread().interrupt();
							}
						}
						return super.read(b, off, len);
					}
				};
			}
		};
		Server server = new Server();
		LocalConnector connector = new LocalConnector(server);
		server.addConnector(connector);
		ServletContextHandler context = new ServletContextHandler();
		ServletHolder holder = new ServletHolder(new HttpServlet() {
			@Override
			protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
				HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
					@Override
					public AsyncContext startAsync() {
						AsyncContext async = super.startAsync();
						async.setTimeout(100);
						return async;
					}
				};
				MediaServerServlet.sendMediaResponse(wrapped, response, renderer, item, "hls/NONE_NONE_0/0.vtt");
			}
		});
		holder.setAsyncSupported(true);
		context.addServlet(holder, "/*");
		server.setHandler(context);
		server.start();
		try {
			String request = "GET /subtitle HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n";
			var response = HttpTester.parseResponse(connector.getResponse(StandardCharsets.US_ASCII.encode(request), 5, TimeUnit.SECONDS));
			assertEquals(200, response.getStatus(), "Full-track extraction should disable the default async timeout");
			assertEquals("WEBVTT\n\n", response.getContent());
		} finally {
			server.stop();
		}
	}
}
