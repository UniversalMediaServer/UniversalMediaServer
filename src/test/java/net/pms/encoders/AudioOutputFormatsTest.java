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
package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.io.File;
import net.pms.PMS;
import net.pms.configuration.RendererConfiguration;
import net.pms.configuration.UmsConfiguration;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AudioOutputFormatsTest {

	private UmsConfiguration previous;

	@BeforeEach
	void configure() throws Exception {
		previous = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@AfterEach
	void restore() {
		PMS.setConfiguration(previous);
	}

	@Test
	void rendererAudioFormatsHaveCorrectMimeTypes() throws Exception {
		Renderer renderer = new Renderer((String) null);
		RealFile item = new RealFile(renderer, new File("song.wav"));
		FFmpegAudio engine = new FFmpegAudio();
		for (String name : new String[]{"OGG", "FLAC"}) {
			RendererConfiguration profile = new RendererConfiguration();
			profile.getConfiguration().setProperty("TranscodeAudio", name);
			EncodingFormat format = EncodingFormat.AUDIO.get(name);
			assertEquals(format, profile.getTranscodingFormats().getLast());
			assertEquals(name.equals("OGG") ? "audio/ogg" : "audio/flac", new TranscodingSettings(engine, format).getMimeType(item));
		}
	}

	@Test
	void legacyAudioEnginesDoNotClaimUnsupportedOutputs() {
		for (String name : new String[]{"OGG", "FLAC"}) {
			EncodingFormat format = EncodingFormat.AUDIO.get(name);
			assertFalse(new VideoLanAudioStreaming().isCompatible(format));
			assertFalse(new TsMuxeRAudio().isCompatible(format));
		}
	}
}
