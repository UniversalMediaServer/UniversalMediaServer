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
package net.pms.network;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.AsyncContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HttpServletHelperTest {
	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@Test
	void completesSuccessfulCopyAndClosesStreams() {
		copy(false, false, false);
	}

	@Test
	void toleratesRequestCompletedWhileCopying() {
		copy(true, false, false);
	}

	@Test
	void disconnectStillClosesInputWhenRequestIsAlreadyComplete() {
		copy(true, true, false);
	}

	@Test
	void audioDiagnosticsStillFinishWhenTheRequestHasAlreadyCompleted() {
		copy(true, true, true);
	}

	private static void copy(boolean alreadyComplete, boolean disconnect, boolean audio) {
		var completed = new AtomicInteger();
		var inputClosed = new AtomicBoolean();
		var outputClosed = new AtomicBoolean();
		HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
			HttpServletRequest.class.getClassLoader(), new Class<?>[] {HttpServletRequest.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "getRemoteAddr" -> "127.0.0.1";
				case "getRemotePort" -> 1234;
				case "getMethod" -> "GET";
				case "getHeader" -> null;
				default -> throw new AssertionError(method.getName());
			});
		HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
			HttpServletResponse.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "getContentType" -> audio ? "audio/mpeg" : "video/mp2t";
				case "getStatus" -> 200;
				case "getHeader" -> null;
				default -> throw new AssertionError(method.getName());
			});
		AsyncContext context = (AsyncContext) Proxy.newProxyInstance(
			AsyncContext.class.getClassLoader(), new Class<?>[] {AsyncContext.class}, (proxy, method, args) -> {
				switch (method.getName()) {
					case "getRequest" -> {
						return request;
					}
					case "getResponse" -> {
						return response;
					}
					case "getTimeout" -> {
						return 30000L;
					}
					case "start" -> ((Runnable) args[0]).run();
					case "addListener" -> { }
					case "complete" -> {
						completed.incrementAndGet();
						if (alreadyComplete) {
							throw new IllegalStateException("AsyncContext completed and/or Request lifecycle recycled");
						}
					}
					default -> throw new AssertionError(method.getName());
				}
				return null;
			});
		byte[] data = new byte[] {1, 2, 3};
		var in = new ByteArrayInputStream(data) {
			@Override
			public void close() {
				inputClosed.set(true);
			}
		};
		var out = new ByteArrayOutputStream() {
			@Override
			public void flush() throws IOException {
				if (disconnect) {
					throw new IOException("Client disconnected");
				}
			}

			@Override
			public void close() {
				outputClosed.set(true);
			}
		};
		assertDoesNotThrow(() -> HttpServletHelper.copyStreamAsync(in, out, context));
		assertArrayEquals(data, out.toByteArray());
		assertTrue(inputClosed.get());
		assertTrue(outputClosed.get());
		assertEquals(1, completed.get());
	}
}
