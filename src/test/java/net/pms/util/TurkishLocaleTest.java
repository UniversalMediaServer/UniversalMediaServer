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
package net.pms.util;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.pms.PMS;
import net.pms.configuration.RendererConfigurations;
import net.pms.configuration.UmsConfiguration;
import net.pms.formats.v2.SubtitleType;
import net.pms.media.codec.video.H264;
import net.pms.media.video.MediaVideo;
import net.pms.media.video.MediaVideo.Mode3D;
import net.pms.network.mediaserver.handlers.MediaTypeHandler;
import net.pms.renderers.Renderer;
import net.pms.store.DbIdMediaType;
import net.pms.store.container.DVDISOFile;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * UMS makes the chosen language the default locale. In Turkish, "I" and "i" are
 * not the upper and lower case of the same letter, so file extensions, renderer
 * names and other identifiers must not change case with the default locale.
 */
class TurkishLocaleTest {
	private static Locale defaultLocale;

	@TempDir
	Path temp;

	@BeforeAll
	static void initialize() throws Exception {
		defaultLocale = Locale.getDefault();
		PMS.get();
		PMS.setConfiguration(new UmsConfiguration(false));
		RendererConfigurations.loadRendererConfigurations();
	}

	@BeforeEach
	void setTurkish() {
		Locale.setDefault(Locale.forLanguageTag("tr-TR"));
	}

	@AfterEach
	void restoreLocale() {
		Locale.setDefault(defaultLocale);
	}

	@Test
	void recognizesRenderersByName() {
		assertTrue(RendererConfigurations.getRendererConfigurationByName("PlayStation 3").isPS3());
		assertTrue(RendererConfigurations.getRendererConfigurationByName("PlayStation 4").isPS4());
		assertTrue(RendererConfigurations.getRendererConfigurationByName("Sony Bravia").isBRAVIA());
		assertTrue(RendererConfigurations.getRendererConfigurationByName("Kodi").isXBMC());
	}

	@Test
	void findsTheTypeOfASearch() {
		assertEquals(DbIdMediaType.TYPE_AUDIO, requestType("object.item.audioItem"));
		assertEquals(DbIdMediaType.TYPE_VIDEO, requestType("object.item.videoItem"));
		assertEquals(DbIdMediaType.TYPE_IMAGE, requestType("object.item.imageItem"));
	}

	private static DbIdMediaType requestType(String upnpClass) {
		return new MediaTypeHandler("upnp:class derivedfrom \"" + upnpClass + "\"").getRequestType();
	}

	@Test
	void recognizesUppercaseFileExtensions() throws Exception {
		assertTrue(FileUtil.isFileRelevant(new File("MOVIE.ISO"), PMS.getConfiguration()));
		assertEquals(SubtitleType.VOBSUB, SubtitleType.valueOfFileExtension("IDX"));

		File iso = Files.createFile(temp.resolve("MOVIE.ISO")).toFile();
		Renderer renderer = RendererConfigurations.getDefaultRenderer();
		assertInstanceOf(DVDISOFile.class, renderer.getMediaStore().createResourceFromFile(iso));
	}

	@Test
	void readsMediaInfoValues() {
		MediaVideo video = new MediaVideo();
		video.setMultiViewLayout("Row Interleaved (left eye first)");
		assertEquals(Mode3D.IRL, video.get3DLayout());
		assertFalse(video.multiViewIsAnaglyph());
		assertEquals("2C00", H264.getAvcProfileHex("CAVLC 4:4:4 Intra"));
	}
}
