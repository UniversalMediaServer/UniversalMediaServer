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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilderFactory;
import net.pms.PMS;
import net.pms.configuration.RendererConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.dlna.DidlHelper;
import net.pms.encoders.TranscodingSettings;
import net.pms.formats.Format;
import net.pms.formats.MKV;
import net.pms.formats.audio.MP3;
import net.pms.media.MediaInfo;
import net.pms.media.video.MediaVideo;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.Result;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.StoreResourceHelper;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.store.MediaStore;
import net.pms.store.ResourceVariant;
import net.pms.store.StoreItem;
import net.pms.store.StoreResource;
import net.pms.store.item.RealFile;
import net.pms.store.item.ResourceVariantItem;
import net.pms.util.ByteRange;
import net.pms.util.Range;
import net.pms.util.TimeRange;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

class MediaServerVariantResponseTest {

	private static final byte[] CONTENT = "0123456789".getBytes(StandardCharsets.US_ASCII);
	private UmsConfiguration previous;
	private Server server;
	private URI uri;
	private Renderer renderer;
	private RealFile source;
	private ResourceVariant variant;
	private AtomicInteger opens;

	@BeforeEach
	void start() throws Exception {
		previous = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		renderer = new Renderer((String) null);
		opens = new AtomicInteger();
		source = new RealFile(renderer, new File("example.mp3")) {
			@Override
			public long length() {
				return CONTENT.length;
			}

			@Override
			public InputStream getInputStream() {
				opens.incrementAndGet();
				return new ByteArrayInputStream(CONTENT);
			}
		};
		source.setFormat(new MP3());
		variant = ResourceVariant.ORIGINAL;
		server = new Server();
		ServerConnector connector = new ServerConnector(server);
		connector.setHost("127.0.0.1");
		connector.setPort(0);
		server.addConnector(connector);
		ServletContextHandler context = new ServletContextHandler();
		context.setContextPath("/");
		ServletHolder holder = new ServletHolder(new HttpServlet() {
			@Override
			protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
				String filename = request.getRequestURI().substring(1);
				if (filename.equals("transcoded")) {
					MediaServerServlet.sendMediaResponse(request, response, renderer, source, filename);
				} else {
					ResourceVariantItem item = new ResourceVariantItem(source, renderer, variant, null);
					MediaServerServlet.sendVariantResponse(request, response, renderer, item, filename);
				}
			}
		});
		holder.setAsyncSupported(true);
		context.addServlet(holder, "/*");
		server.setHandler(context);
		server.start();
		uri = URI.create("http://127.0.0.1:" + connector.getLocalPort() + "/variant");
	}

	@AfterEach
	void stop() throws Exception {
		try {
			if (server != null) {
				server.stop();
			}
		} finally {
			PMS.setConfiguration(previous);
		}
	}

	private HttpResponse<byte[]> request(String method, String... headers) throws Exception {
		HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
			.timeout(Duration.ofSeconds(5))
			.method(method, HttpRequest.BodyPublishers.noBody());
		if (headers.length > 0) {
			builder.headers(headers);
		}
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
		}
	}

	@Test
	void originalKeepsBytesAndMimeWithoutChangingSharedState() throws Exception {
		var response = request("GET", "getcontentfeatures.dlna.org", "1");
		assertEquals(200, response.statusCode());
		assertEquals("audio/mpeg", response.headers().firstValue("Content-Type").orElseThrow());
		assertEquals("DLNA.ORG_OP=01;DLNA.ORG_CI=0", response.headers().firstValue("ContentFeatures.DLNA.ORG").orElseThrow());
		assertArrayEquals(CONTENT, response.body());
		assertEquals(1, opens.get());
		assertNull(source.getMediaInfo());
		assertFalse(source.isTranscoded());
	}

	@Test
	void originalFallsBackOnlyWhenProfileRequiresAnAvailableTranscode() throws Exception {
		var compatible = new AtomicBoolean();
		var profiledItem = new AtomicReference<StoreItem>();
		Renderer target = new Renderer((String) null) {
			@Override
			public boolean isCompatible(StoreItem item, Format format) {
				return compatible.get();
			}

			@Override
			public MediaStore getMediaStore() {
				return new MediaStore(this) {
					@Override
					public StoreResource getResource(String objectId) {
						assertEquals("123", objectId);
						return profiledItem.get();
					}
				};
			}
		};
		RealFile original = new RealFile(ControlPoint.getRenderer(), new File("example.mp3"));
		original.setFormat(new MP3());
		RealFile profiled = new RealFile(target, new File("example.mp3"));
		profiled.setFormat(new MP3());
		profiledItem.set(profiled);
		assertNull(MediaServerServlet.originalTranscodeFallback(original, target, "123"));

		profiled.setTranscodingSettings(new TranscodingSettings(null, null));
		assertSame(profiled, MediaServerServlet.originalTranscodeFallback(original, target, "123"));

		compatible.set(true);
		assertNull(MediaServerServlet.originalTranscodeFallback(original, target, "123"));
		assertFalse(original.isTranscoded());
	}

	@Test
	void originalSupportsBoundedAndSuffixRanges() throws Exception {
		var response = request("GET", "Range", "bytes=2-5");
		assertEquals(206, response.statusCode());
		assertEquals("bytes 2-5/10", response.headers().firstValue("Content-Range").orElseThrow());
		assertArrayEquals("2345".getBytes(StandardCharsets.US_ASCII), response.body());
		response = request("GET", "Range", "bytes=-3");
		assertEquals(206, response.statusCode());
		assertArrayEquals("789".getBytes(StandardCharsets.US_ASCII), response.body());
		response = request("GET", "Range", "bytes=0-0");
		assertEquals(206, response.statusCode());
		assertArrayEquals(new byte[]{'0'}, response.body());
	}

	@Test
	void rejectsUnsatisfiableAndMultipleRangesWithoutOpeningSource() throws Exception {
		assertEquals(416, request("GET", "Range", "bytes=100-").statusCode());
		assertEquals(416, request("GET", "Range", "bytes=0-1,4-5").statusCode());
		assertEquals(416, request("GET", "timeseekrange.dlna.org", "npt=5-").statusCode());
		assertEquals(0, opens.get());
	}

	@Test
	void headDoesNotOpenOriginalOrStartAConverter() throws Exception {
		assertEquals("10", request("HEAD").headers().firstValue("Content-Length").orElseThrow());
		variant = ResourceVariant.LPCM;
		var response = request("HEAD", "Range", "bytes=200-", "getcontentfeatures.dlna.org", "1");
		assertEquals(200, response.statusCode());
		assertEquals("audio/L16;rate=48000;channels=2", response.headers().firstValue("Content-Type").orElseThrow());
		assertEquals("none", response.headers().firstValue("Accept-Ranges").orElseThrow());
		assertFalse(response.headers().firstValue("Content-Length").isPresent());
		assertEquals(0, response.body().length);
		assertEquals(0, opens.get());
	}
	@Test
	void hlsPlaylistAndSegmentHeadsNeverStartAnEncoder() throws Exception {
		MediaInfo media = new MediaInfo();
		media.addVideoTrack(new MediaVideo());
		media.setDuration(12.5);
		source.setMediaInfo(media);
		variant = ResourceVariant.H264_AAC_HLS;
		uri = uri.resolve("/stream.m3u8");
		var response = request("GET");
		assertEquals(200, response.statusCode());
		assertEquals("application/vnd.apple.mpegurl", response.headers().firstValue("Content-Type").orElseThrow());
		assertTrue(new String(response.body(), StandardCharsets.UTF_8).contains("segment-2.ts"));
		uri = uri.resolve("/segment-2.ts");
		response = request("HEAD");
		assertEquals(200, response.statusCode());
		assertEquals("video/mp2t", response.headers().firstValue("Content-Type").orElseThrow());
		assertEquals(0, response.body().length);
		uri = uri.resolve("/segment-3.ts");
		assertEquals(404, request("GET").statusCode());
		assertEquals(0, opens.get());
	}

	@Test
	void rejectsTheUnknownLengthSentinelInYouTubeByteRanges() {
		assertEquals(64, MediaServerServlet.directYouTubeRangeLength("bytes 0-63/1024"));
		assertEquals(-1, MediaServerServlet.directYouTubeRangeLength("bytes 0-63/9223372034707292159"));
		assertEquals(-1, MediaServerServlet.directYouTubeRangeLength("bytes 0-1024/1024"));
		assertEquals(-1, MediaServerServlet.directYouTubeRangeLength("bytes 500-400/1024"));
	}

	@Test
	void chunkedTranscodeAdvertisesOnlyTheSupportedSeekOperations() throws Exception {
		renderer = new Renderer(new RendererConfiguration(new File("src/main/external-resources/renderers/VLC-for-desktop.conf")));
		renderer.getConfiguration().setProperty("DLNAOrgPN", false);
		var requestedRange = new AtomicReference<Range>();
		source = new RealFile(renderer, new File("example.mkv")) {
			@Override
			public long length() {
				return TRANS_SIZE;
			}

			@Override
			public String getMimeType() {
				return "video/mpeg";
			}

			@Override
			protected String getEngineName() {
				return "Test";
			}

			@Override
			public boolean isTimeSeekable() {
				return true;
			}

			@Override
			public InputStream getInputStream(Range range) {
				opens.incrementAndGet();
				requestedRange.set(range);
				if (range instanceof ByteRange bytes) {
					int start = Math.toIntExact(bytes.getStartOrZero());
					return new ByteArrayInputStream(CONTENT, start, CONTENT.length - start);
				}
				return new ByteArrayInputStream(CONTENT);
			}
		};
		source.setId("123");
		source.setFormat(new MKV());
		MediaInfo media = new MediaInfo();
		media.addVideoTrack(new MediaVideo());
		media.setDuration(12.5);
		source.setMediaInfo(media);
		source.setTranscodingSettings(new TranscodingSettings(null, null));
		assertEquals(StoreResource.TRANS_SIZE, source.length());
		uri = uri.resolve("/transcoded");
		assertDidlResource("*", "");
		var ranges = List.of("bytes=0-", "bytes=0-0", "bytes=1-3", "bytes=4611686018427187904-");
		for (String requested : ranges) {
			var head = request("HEAD", "Range", requested);
			assertEquals(200, head.statusCode());
			assertEquals("video/mpeg", head.headers().firstValue("Content-Type").orElseThrow());
			assertEquals("none", head.headers().firstValue("Accept-Ranges").orElseThrow());
			assertTrue(head.headers().firstValue("Content-Range").isEmpty());
			assertTrue(head.headers().firstValue("Content-Length").isEmpty());
			assertEquals(0, head.body().length);
			assertEquals(0, opens.get());
		}
		for (String requested : ranges) {
			int previousOpens = opens.get();
			var response = request("GET", "Range", requested, "getcontentfeatures.dlna.org", "1");
			assertEquals(200, response.statusCode());
			assertEquals("none", response.headers().firstValue("Accept-Ranges").orElseThrow());
			assertTrue(response.headers().firstValue("Content-Range").isEmpty());
			assertTrue(response.headers().firstValue("Content-Length").isEmpty());
			assertTrue(response.headers().firstValue("ContentFeatures.DLNA.ORG").orElseThrow().startsWith("DLNA.ORG_OP=00;"));
			assertArrayEquals(CONTENT, response.body());
			assertFalse(requestedRange.get() instanceof ByteRange);
			assertEquals(previousOpens + 1, opens.get());
		}

		media.setMediaParser("TEST");
		renderer.getConfiguration().setProperty("TranscodedVideoFileSize", 12345);
		renderer.getConfiguration().setProperty("SeekByTime", true);
		assertDidlResource("DLNA.ORG_OP=10", "");
		var response = request("GET", "Range", "bytes=0-", "TimeSeekRange.dlna.org", "npt=5-", "getcontentfeatures.dlna.org", "1");
		assertEquals(200, response.statusCode());
		assertTrue(response.headers().firstValue("ContentFeatures.DLNA.ORG").orElseThrow().startsWith("DLNA.ORG_OP=10;"));
		assertEquals(5.0, requestedRange.get().createTimeRange().getStartOrZero());
		assertArrayEquals(CONTENT, response.body());

		renderer.getConfiguration().setProperty("ChunkedTransfer", false);
		assertDidlResource("DLNA.ORG_OP=11", "12345");

		response = request("GET", "Range", "bytes=0-0");
		assertEquals(206, response.statusCode());
		assertEquals("bytes 0-0/*", response.headers().firstValue("Content-Range").orElseThrow());
		assertEquals("1", response.headers().firstValue("Content-Length").orElseThrow());
		assertTrue(requestedRange.get() instanceof ByteRange);
		assertArrayEquals(new byte[]{CONTENT[0]}, response.body());

		response = request("GET", "Range", "bytes=1-3");
		assertEquals(206, response.statusCode());
		assertEquals("bytes 1-3/*", response.headers().firstValue("Content-Range").orElseThrow());
		assertEquals("3", response.headers().firstValue("Content-Length").orElseThrow());
		assertArrayEquals("123".getBytes(StandardCharsets.US_ASCII), response.body());

		renderer.getConfiguration().setProperty("SeekByTime", "exclusive");
		response = request("GET", "Range", "bytes=1-1", "TimeSeekRange.dlna.org", "npt=7-");
		assertEquals(200, response.statusCode());
		assertTrue(response.headers().firstValue("Content-Range").isEmpty());
		assertTrue(response.headers().firstValue("Content-Length").isEmpty());
		assertTrue(response.headers().firstValue("TimeSeekRange.dlna.org").orElseThrow().startsWith("npt=0:00:07"));
		assertEquals(7.0, requestedRange.get().createTimeRange().getStartOrZero());
		assertArrayEquals(CONTENT, response.body());

		renderer.getConfiguration().setProperty("IgnoreTranscodeByteRangeRequests", true);
		source.setSplitRange(new TimeRange(2.0, 4.0));
		response = request("GET", "Range", "bytes=1-3");
		assertEquals(200, response.statusCode());
		assertTrue(response.headers().firstValue("Content-Range").isEmpty());
		assertEquals(2.0, requestedRange.get().createTimeRange().getStartOrZero());
		assertEquals(4.0, requestedRange.get().createTimeRange().getEndOrZero());
		assertArrayEquals(CONTENT, response.body());

		response = request("GET", "Range", "bytes=0-0", "TimeSeekRange.dlna.org", "npt=0-3");
		assertEquals(200, response.statusCode());
		assertTrue(response.headers().firstValue("Content-Range").isEmpty());
		assertEquals(0.0, requestedRange.get().createTimeRange().getStartOrZero());
		assertEquals(3.0, requestedRange.get().createTimeRange().getEndOrZero());
		assertArrayEquals(CONTENT, response.body());
	}

	private void assertDidlResource(String additionalInfo, String size) throws Exception {
		for (String xml : List.of(DidlHelper.getDidlResults(List.of(source)),
			new Result().addItem(StoreResourceHelper.getItem(source, "*")).toString())) {
			var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
			var resource = (Element) document.getElementsByTagName("res").item(0);
			assertEquals("http-get:*:video/mpeg:" + additionalInfo, resource.getAttribute("protocolInfo"));
			assertEquals(size, resource.getAttribute("size"));
		}
	}

}
