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

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import net.pms.configuration.RendererConfiguration;
import net.pms.parsers.ParserTest;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import net.pms.util.Range;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class MediaServerServletHeadTest {
	@BeforeAll
	static void configure() {
		ParserTest.setUpClass();
	}

	private static final class CountingFile extends RealFile {
		private int opened;

		CountingFile(Renderer renderer) {
			super(renderer, new File("probe.mp4"));
		}

		@Override
		public InputStream getInputStream(Range range) throws IOException {
			opened++;
			return new ByteArrayInputStream(new byte[] {1, 2, 3});
		}
	}

	private CountingFile item() throws Exception {
		return new CountingFile(new Renderer(new RendererConfiguration(new File("src/main/external-resources/renderers/Sony-BraviaEX725.conf"))));
	}

	@Test
	void headDoesNotOpenTheStream() throws Exception {
		CountingFile item = item();
		try (InputStream stream = MediaServerServlet.getMediaInputStream(item, Range.create(0L, 0L, null, null), true)) {
			assertNotNull(stream);
			assertEquals(-1, stream.read());
		}
		assertEquals(0, item.opened);
	}

	@Test
	void getOpensTheStream() throws Exception {
		CountingFile item = item();
		try (InputStream stream = MediaServerServlet.getMediaInputStream(item, Range.create(0L, 0L, null, null), false)) {
			assertEquals(3, stream.available());
		}
		assertEquals(1, item.opened);
	}
}
