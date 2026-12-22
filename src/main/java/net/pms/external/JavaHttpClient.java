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
package net.pms.external;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.CompletionException;
import java.util.Map;
import java.util.function.BiPredicate;
import com.google.errorprone.annotations.concurrent.GuardedBy;
import net.pms.PMS;
import net.pms.dlna.DLNAThumbnail;
import net.pms.image.ImageFormat;
import net.pms.image.ImagesUtil.ScaleType;
import net.pms.util.UnknownFormatException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Surf@ceS
 */
public class JavaHttpClient {

	private static final Logger LOGGER = LoggerFactory.getLogger(JavaHttpClient.class);

	/**
	 * HttpHeaders.of() throws a NullPointerException on a null filter, so the fallback
	 * of returning empty headers used to throw instead - the caller then saw an NPE
	 * without a message where it expected an empty result.
	 */
	private static final BiPredicate<String, String> EMPTY_HEADER_FILTER = (name, value) -> true;

	private static final int DEFAULT_CONNECT_SECONDS = 5;
	private static final int DEFAULT_RESPONSE_SECONDS = 15;

	/**
	 * request identifies as a browser.
	 */
	public static final String BROWSER_USER_AGENT =
		"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

	private static final String IMAGE_ACCEPT = "image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8";

	private JavaHttpClient() {
		throw new UnsupportedOperationException("This class is not meant to be instantiated.");
	}

	private static boolean isTimeoutEnabled() {
		try {
			return PMS.getConfiguration() != null && PMS.getConfiguration().isHttpTimeoutEnabled();
		} catch (Exception e) {
			LOGGER.error("Unable to read HTTP timeout enabled setting. HTTP timeouts will be disabled.", e);
			return false;
		}
	}

	private static int getConnectTimeoutSeconds() {
		try {
			return PMS.getConfiguration() != null ? PMS.getConfiguration().getHttpConnectTimeoutSeconds() : DEFAULT_CONNECT_SECONDS;
		} catch (Exception e) {
			LOGGER.error("Unable to read HTTP connect timeout setting. Using default {} seconds.", DEFAULT_CONNECT_SECONDS, e);
			return DEFAULT_CONNECT_SECONDS;
		}
	}

	private static int getResponseTimeoutSeconds() {
		try {
			return PMS.getConfiguration() != null ? PMS.getConfiguration().getHttpResponseTimeoutSeconds() : DEFAULT_RESPONSE_SECONDS;
		} catch (Exception e) {
			LOGGER.error("Unable to read HTTP response timeout setting. Using default {} seconds.", DEFAULT_RESPONSE_SECONDS, e);
			return DEFAULT_RESPONSE_SECONDS;
		}
	}

	// one shared client : each one keeps a selector thread and an executor pool.
	@GuardedBy("CLIENT_LOCK")
	private static HttpClient client;
	@GuardedBy("CLIENT_LOCK")
	private static int clientConnectSeconds = -1;
	private static final Object CLIENT_LOCK = new Object();


	private static HttpClient getClient() {
		int connectSeconds = isTimeoutEnabled() ? Math.max(1, getConnectTimeoutSeconds()) : 0;
		synchronized (CLIENT_LOCK) {
			if (client == null || clientConnectSeconds != connectSeconds) {
				HttpClient.Builder builder = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS);
				if (connectSeconds > 0) {
					builder.connectTimeout(Duration.ofSeconds(connectSeconds));
				}
				HttpClient previous = client;
				client = builder.build();
				clientConnectSeconds = connectSeconds;
				if (previous != null) {
					previous.shutdown();
				}
			}
			return client;
		}
	}

	private static HttpRequest.Builder addRequestTimeout(HttpRequest.Builder builder) {
		if (isTimeoutEnabled()) {
			int sec = Math.max(1, getResponseTimeoutSeconds());
			builder.timeout(Duration.ofSeconds(sec));
		}
		return builder;
	}

	private static HttpRequest.Builder newHttpRequest(String uri) {
		return addRequestTimeout(HttpRequest.newBuilder()
				.uri(URI.create(uri))
				.header("User-Agent", BROWSER_USER_AGENT));
	}

	private static IOException handleCompletionException(String uri, CompletionException ex) {
		Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
		return new IOException("HTTP request failed for " + uri + ": " + cause.getMessage(), cause);
	}

	/**
	 * Download file from the external server and return the content of it in
	 * the ByteArray.
	 *
	 * @param uri The URI of the external server file.
	 *
	 * @return the content of the downloaded file.
	 *
	 * @throws IOException
	 */
	public static byte[] getBytes(String uri) throws IOException {
		return getBytes(uri, null);
	}

	private static byte[] getBytes(String uri, String accept) throws IOException {
		try {
			HttpRequest.Builder builder = newHttpRequest(uri).GET();
			if (accept != null) {
				builder.header("Accept", accept);
			}
			HttpRequest request = builder.build();
			HttpResponse<byte[]> response = getClient()
					.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray())
					.join();
			int statusCode = response.statusCode();
			if (statusCode != 200) {
				String contentType = response.headers().firstValue("content-type").orElse(null);
				Long contentLength = response.headers().firstValueAsLong("content-length").orElse(0);
				if (contentType != null && contentType.startsWith("text") && contentLength != 0) {
					String body = new String(response.body(), StandardCharsets.UTF_8);
					throw new IOException("HTTP response not OK (" + statusCode + ") for " + uri + ":\n" + body);
				}
				throw new IOException("HTTP response not OK (" + statusCode + ") for " + uri);
			}
			return response.body();
		} catch (CompletionException ex) {
			throw handleCompletionException(uri, ex);
		}
	}

	public static void getFile(File file, String uri, ProgressCallback callback) throws IOException {
		try {
			HttpRequest request = newHttpRequest(uri)
					.GET()
					.build();
			FileBodyHandler responseBodyHandler = new FileBodyHandler(file, uri, callback);
			HttpResponse<Void> response = getClient()
					.sendAsync(request, responseBodyHandler)
					.join();
			int statusCode = response.statusCode();
			if (statusCode != 200) {
				throw new IOException("HTTP response not OK (" + statusCode + ") for " + uri);
			}
		} catch (CompletionException ex) {
			throw handleCompletionException(uri, ex);
		}
	}

	/**
	 * Request http body from uri. Result should be UTF-8.
	 *
	 * @param uri
	 * @return
	 * @throws IOException
	 */
	public static String getStringBody(String uri) throws IOException {
		try {
			HttpRequest request = newHttpRequest(uri)
					.headers("Content-Type", "text/plain;charset=UTF-8")
					.GET()
					.build();
			HttpResponse<String> response = getClient()
					.sendAsync(request, HttpResponse.BodyHandlers.ofString())
					.join();
			int statusCode = response.statusCode();
			if (statusCode != 200) {
				throw new IOException("HTTP response not OK (" + statusCode + ") for " + uri);
			}
			return response.body();
		} catch (IllegalArgumentException ex) {
			throw new IOException("Unable to get string by HTTP:" + ex.getMessage(), ex);
		} catch (CompletionException ex) {
			throw handleCompletionException(uri, ex);
		}
	}

	public static HttpHeaders getHeadersFromInputStreamRequest(String uri) {
		try {
			HttpResponse<InputStream> response = getHttpResponseInputStream(uri);
			response.body().close();
			int statusCode = response.statusCode();
			if (statusCode < 200 || statusCode > 299) {
				LOGGER.debug("GET request for {} was answered with {}, ignoring its headers", uri, statusCode);
				return HttpHeaders.of(Map.of(), EMPTY_HEADER_FILTER);
			}
			return response.headers();
		} catch (IOException | IllegalArgumentException ex) {
			LOGGER.error("Unable to read headers for request (InputStream) {}", uri, ex);
			return HttpHeaders.of(Map.of(), EMPTY_HEADER_FILTER);
		}
	}

	/**
	 * Opens an endless stream (internet radio). Extra request headers are used to negotiate ICY metadata.
	 */
	public static HttpResponse<InputStream> getLiveStreamResponse(String uri, Map<String, String> headers) throws IOException {
		try {
			HttpRequest.Builder builder = HttpRequest.newBuilder()
					.uri(URI.create(uri))
					.header("User-Agent", BROWSER_USER_AGENT);
			headers.forEach(builder::header);
			return getClient()
					.sendAsync(builder.GET().build(), HttpResponse.BodyHandlers.ofInputStream())
					.join();
		} catch (IllegalArgumentException ex) {
			throw new IOException("Unable to open live stream " + uri + ":" + ex.getMessage(), ex);
		} catch (CompletionException ex) {
			throw handleCompletionException(uri, ex);
		}
	}

	public static HttpResponse<InputStream> getHttpResponseInputStream(String uri) throws IOException {
		try {
			HttpRequest request = newHttpRequest(uri)
					.GET()
					.build();
			return getClient()
					.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
					.join();
		} catch (IllegalArgumentException ex) {
			throw new IOException("Unable to GET InputStream for request " + uri + ":" + ex.getMessage(), ex);
		} catch (CompletionException ex) {
			throw handleCompletionException(uri, ex);
		}
	}

	public static DLNAThumbnail getThumbnail(String uri) {
		if (StringUtils.isBlank(uri)) {
			return null;
		}

		try {
			byte[] image = getArtworkBytes(uri);
			return DLNAThumbnail.toThumbnail(image, 640, 480, ScaleType.MAX, ImageFormat.JPEG, false);
		} catch (EOFException e) {
			LOGGER.debug("Unexpected end of image stream", e);
		} catch (UnknownFormatException e) {
			LOGGER.debug("Could not read thumbnail: {}", e.getMessage(), e);
		} catch (IOException e) {
			LOGGER.error("Error reading thumbnail: {}", e.getMessage());
			LOGGER.trace("", e);
		}
		return null;
	}

	/**
	 * Returns the original artwork bytes from an HTTP URL or a data URI.
	 */
	public static byte[] getArtworkBytes(String uri) throws IOException {
		if (!uri.startsWith("data:")) {
			LOGGER.trace("Downloading image from {}", uri);
			try {
				return getBytes(uri, IMAGE_ACCEPT);
			} catch (IllegalArgumentException e) {
				throw new IOException("Invalid artwork URL", e);
			}
		}
		int commaIndex = uri.indexOf(',');
		if (commaIndex < 0) {
			throw new IOException("Invalid artwork data URI");
		}
		String data = uri.substring(commaIndex + 1);
		if (!uri.substring(5, commaIndex).endsWith(";base64")) {
			return data.getBytes(StandardCharsets.UTF_8);
		}
		try {
			return Base64.getDecoder().decode(data);
		} catch (IllegalArgumentException e) {
			throw new IOException("Invalid Base64 artwork", e);
		}
	}

}
