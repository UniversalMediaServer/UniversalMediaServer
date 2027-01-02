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
package net.pms.network.mediaserver.jupnp.transport.impl;

import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.jetty.io.EofException;
import org.jupnp.model.message.Connection;
import org.jupnp.model.message.StreamRequestMessage;
import org.jupnp.model.message.StreamResponseMessage;
import org.jupnp.model.message.UpnpRequest;
import org.jupnp.model.message.UpnpResponse;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class JakartaServletUpnpStreamTest {
	@Test
	void disconnectAfterResponseCommitDoesNotAttemptAnErrorResponse() {
		verify(new EofException("Connection aborted"), true, false);
	}

	@Test
	void disconnectBeforeResponseCommitDoesNotAttemptAnErrorResponse() {
		verify(new EofException("Connection aborted"), false, false);
	}

	@Test
	void disconnectWhileReadingStillCompletesTheExchange() {
		verify(new EofException("Connection aborted"), false, true);
	}

	@Test
	void ordinaryIoFailureStillReportsAnErrorAndReturns500() {
		verify(new IOException("Failed to read request"), false, true);
	}

	@Test
	void plainEofWhileReadingDoesNotAttemptAnErrorResponse() {
		verify(new EOFException("Early EOF"), false, true);
	}

	@Test
	void runtimeFailureStillReportsAnErrorAndReturns500() {
		verify(new IllegalArgumentException("Invalid request"), false, true);
	}

	@Test
	void ordinaryIoFailureAfterCommitStillReportsAnError() {
		verify(new IOException("Failed to write response"), true, false);
	}

	private static void verify(Exception failure, boolean committed, boolean failReading) {
		Logger logger = (Logger) LoggerFactory.getLogger(JakartaServletUpnpStream.class);
		Level oldLevel = logger.getLevel();
		var events = new ListAppender<ILoggingEvent>();
		events.start();
		logger.addAppender(events);
		logger.setLevel(Level.DEBUG);
		try {
			var stream = new FailingStream(failure, committed, failReading);
			assertDoesNotThrow(stream::run);
			assertEquals(1, stream.completed);
			assertEquals(List.of(failure), stream.failures);
			if (failure instanceof EOFException) {
				assertTrue(stream.statuses.isEmpty());
				assertEquals(1, events.list.size());
				assertEquals(Level.DEBUG, events.list.get(0).getLevel());
			} else {
				assertEquals(committed ? List.of() : List.of(500), stream.statuses);
				assertTrue(events.list.stream().anyMatch(event -> event.getLevel() == Level.ERROR));
			}
		} finally {
			logger.detachAppender(events);
			events.stop();
			logger.setLevel(oldLevel);
		}
	}

	private static final class FailingStream extends JakartaServletUpnpStream {
		private final Exception failure;
		private final boolean failReading;
		private final HttpServletResponse response;
		final List<Integer> statuses = new ArrayList<>();
		final List<Throwable> failures = new ArrayList<>();
		int completed;

		FailingStream(Exception failure, boolean committed, boolean failReading) {
			super(null);
			this.failure = failure;
			this.failReading = failReading;
			response = (HttpServletResponse) Proxy.newProxyInstance(
				HttpServletResponse.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class},
				(proxy, method, args) -> switch (method.getName()) {
					case "isCommitted" -> committed;
					case "setStatus" -> {
						statuses.add((Integer) args[0]);
						yield null;
					}
					default -> throw new AssertionError(method.getName());
				});
		}

		@Override
		protected StreamRequestMessage readRequestMessage() throws IOException {
			if (failReading) {
				throwFailure();
			}
			return new StreamRequestMessage(UpnpRequest.Method.GET, URI.create("/description.xml"));
		}

		@Override
		public StreamResponseMessage process(StreamRequestMessage request) {
			return new StreamResponseMessage(UpnpResponse.Status.OK);
		}

		@Override
		protected void writeResponseMessage(StreamResponseMessage message) throws IOException {
			throwFailure();
		}

		private void throwFailure() throws IOException {
			if (failure instanceof IOException io) {
				throw io;
			}
			throw (RuntimeException) failure;
		}

		@Override
		protected void responseException(Throwable failure) {
			failures.add(failure);
		}

		@Override
		protected Connection createConnection() {
			return null;
		}

		@Override
		protected HttpServletRequest getRequest() {
			return null;
		}

		@Override
		protected HttpServletResponse getResponse() {
			return response;
		}

		@Override
		protected void complete() {
			completed++;
		}
	}
}
