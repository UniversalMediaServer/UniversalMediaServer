package net.pms.network.mediaserver.servlets;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.AsyncContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.pms.formats.v2.SubtitleType;
import net.pms.media.MediaInfo;
import net.pms.media.subtitle.MediaSubtitle;
import net.pms.parsers.ParserTest;
import net.pms.renderers.Renderer;
import net.pms.store.StoreResource;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaServerServletSubtitleRangeTest {

	private static final byte[] SUBTITLES = "1\n00:00:01,000 --> 00:00:02,000\nFirst caption\n".getBytes(StandardCharsets.US_ASCII);
	private static final int LENGTH = SUBTITLES.length;

	@TempDir
	File tempDir;

	@BeforeAll
	static void configure() {
		ParserTest.setUpClass();
	}

	@Test
	void noRangeSendsTheWholeFile() throws Exception {
		Response response = request(null, false);
		assertEquals(200, response.status);
		assertNull(response.headers.get("Content-Range"));
		assertEquals(LENGTH, response.contentLength);
		assertArrayEquals(SUBTITLES, response.body.toByteArray());
	}

	@Test
	void singleRangeSendsOnlyTheRequestedBytes() throws Exception {
		assertPartial(request("bytes=0-9", false), 0, 9);
		assertPartial(request("bytes=10-19", false), 10, 19);
		assertPartial(request("bytes=0-0", false), 0, 0);
		assertPartial(request("bytes=10-", false), 10, LENGTH - 1);
		assertPartial(request("bytes=-8", false), LENGTH - 8, LENGTH - 1);
		assertPartial(request("bytes=10-100000", false), 10, LENGTH - 1);
	}

	@Test
	void rangeAppliesToTheSubtitlesWithTagsRemoved() throws Exception {
		assertPartial(request("bytes=10-19", true), 10, 19);
	}

	@Test
	void unsatisfiableRangeIsRejected() throws Exception {
		Response response = request("bytes=100000-", false);
		assertEquals(416, response.status);
		assertEquals("bytes */" + LENGTH, response.headers.get("Content-Range"));
		assertEquals(0, response.body.size());
	}

	@Test
	void unsupportedOrMalformedRangeSendsTheWholeFile() throws Exception {
		for (String range : new String[] {"bytes=0-1,4-5", "bytes=9-2", "bytes=abc", "items=0-1"}) {
			Response response = request(range, false);
			assertEquals(200, response.status, range);
			assertNull(response.headers.get("Content-Range"), range);
			assertArrayEquals(SUBTITLES, response.body.toByteArray(), range);
		}
	}

	private static void assertPartial(Response response, int start, int end) {
		assertEquals(206, response.status);
		assertEquals("bytes " + start + "-" + end + "/" + LENGTH, response.headers.get("Content-Range"));
		assertEquals(end - start + 1, response.contentLength);
		assertArrayEquals(Arrays.copyOfRange(SUBTITLES, start, end + 1), response.body.toByteArray());
	}

	private Response request(String range, boolean removeTags) throws Exception {
		File file = new File(tempDir, "movie.srt");
		Files.write(file.toPath(), SUBTITLES);
		Renderer renderer = new Renderer((String) null) {
			@Override
			public boolean isRemoveTagsFromSRTsubs() {
				return removeTags;
			}
		};
		MediaSubtitle subtitle = new MediaSubtitle();
		subtitle.setType(SubtitleType.SUBRIP);
		subtitle.setExternalFileOnly(file);
		RealFile item = new RealFile(renderer, new File(tempDir, "movie.mkv"));
		item.setMediaInfo(new MediaInfo());
		item.setMediaSubtitle(subtitle);

		Response response = new Response();
		AsyncContext async = fake(AsyncContext.class, (method, args) -> {
			if ("start".equals(method)) {
				((Runnable) args[0]).run();
			}
			return null;
		});
		HttpServletRequest req = fake(HttpServletRequest.class, (method, args) -> switch (method) {
			case "getMethod" -> "GET";
			case "getHeader" -> "Range".equals(args[0]) ? range : null;
			case "startAsync" -> async;
			default -> null;
		});
		ServletOutputStream output = new ServletOutputStream() {
			@Override
			public void write(int b) {
				response.body.write(b);
			}

			@Override
			public boolean isReady() {
				return true;
			}

			@Override
			public void setWriteListener(WriteListener listener) {
				// not used
			}
		};
		HttpServletResponse resp = fake(HttpServletResponse.class, (method, args) -> {
			switch (method) {
				case "setStatus" -> response.status = (int) args[0];
				case "setHeader" -> response.headers.put((String) args[0], (String) args[1]);
				case "setContentLength", "setContentLengthLong" -> response.contentLength = ((Number) args[0]).longValue();
				case "getOutputStream" -> {
					return output;
				}
				default -> {
					// not used
				}
			}
			return null;
		});

		Method send = MediaServerServlet.class.getDeclaredMethod("sendSubtitlesResponse",
			HttpServletRequest.class, HttpServletResponse.class, Renderer.class, StoreResource.class);
		send.setAccessible(true);
		send.invoke(null, req, resp, renderer, item);
		return response;
	}

	private interface Call {
		Object apply(String method, Object[] args);
	}

	private static <T> T fake(Class<T> type, Call call) {
		return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
			(proxy, method, args) -> {
				Object result = call.apply(method.getName(), args);
				if (result == null && method.getReturnType() == boolean.class) {
					return false;
				}
				if (result == null && method.getReturnType() == int.class) {
					return 0;
				}
				return result;
			}));
	}

	private static class Response {
		private final ByteArrayOutputStream body = new ByteArrayOutputStream();
		private final Map<String, String> headers = new HashMap<>();
		private int status;
		private long contentLength;
	}
}
