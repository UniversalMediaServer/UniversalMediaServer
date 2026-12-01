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
package net.pms.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.dlna.DidlHelper;
import net.pms.formats.audio.FLAC;
import net.pms.image.ImageInfo;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.network.mediaserver.MediaServerRequest;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.Result;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.StoreResourceHelper;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.store.item.RealFile;
import net.pms.store.item.WebAudioStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

class ResourceVariantsTest {

	private UmsConfiguration previous;
	private boolean previousDisabled;
	private RealFile source;

	@BeforeEach
	void configure() throws Exception {
		previous = PMS.getConfiguration();
		PMS.setConfiguration(new UmsConfiguration(false));
		Renderer neutral = ControlPoint.getRenderer();
		previousDisabled = neutral.getUmsConfiguration().isDisableTranscoding();
		neutral.getUmsConfiguration().setDisableTranscoding(true);
		source = new RealFile(neutral, new File("Music & audio.flac")) {
			@Override
			public long length() {
				return 12345;
			}

			@Override
			public ImageInfo getThumbnailImageInfo() {
				return null;
			}
		};
		source.setId("123");
		source.setFormat(new FLAC());
		MediaInfo media = new MediaInfo();
		media.setMediaParser("TEST");
		media.setMimeType("audio/flac");
		media.setDuration(12D);
		MediaAudio audio = new MediaAudio();
		audio.setCodec("flac");
		media.addAudioTrack(audio);
		source.setMediaInfo(media);
	}

	@AfterEach
	void restore() {
		ControlPoint.getRenderer().getUmsConfiguration().setDisableTranscoding(previousDisabled);
		PMS.setConfiguration(previous);
	}

	@Test
	void bothDidlGeneratorsAdvertiseOriginalAndAutoWithoutInventingAnOutputProfile() throws Exception {
		List<String> descriptions = List.of(
			DidlHelper.getDidlResults(List.of(source)),
			new Result().addItem(StoreResourceHelper.getItem(source, "*")).toString()
		);
		for (String xml : descriptions) {
			var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
			var resources = document.getElementsByTagName("res");
			var mediaResources = new java.util.ArrayList<Element>();
			for (int i = 0; i < resources.getLength(); i++) {
				Element resource = (Element) resources.item(i);
				if (resource.getTextContent().contains("/variant/")) {
					mediaResources.add(resource);
				}
			}
			assertEquals(2, mediaResources.size(), xml);
			Element original = mediaResources.get(0);
			assertEquals("http-get:*:audio/flac:*", original.getAttribute("protocolInfo"));
			assertEquals("12345", original.getAttribute("size"));
			assertTrue(original.getTextContent().contains("/variant/original/"));
			Element auto = mediaResources.get(1);
			assertEquals("http-get:*:*:*", auto.getAttribute("protocolInfo"));
			assertTrue(auto.getTextContent().contains("/variant/auto/"));
			assertFalse(auto.hasAttribute("size"));
			assertFalse(auto.hasAttribute("sampleFrequency"));
			assertFalse(original.getAttribute("protocolInfo").contains("DLNA.ORG_PN="));
		}
	}

	@Test
	void fixedBindingKeepsRendererAndMetadataLocalToRequest() throws Exception {
		Renderer target = new Renderer((String) null);
		var first = ResourceVariants.bind(source, target, ResourceVariant.ORIGINAL);
		var second = ResourceVariants.bind(source, target, ResourceVariant.ORIGINAL);
		assertEquals(target, first.getDefaultRenderer());
		assertNotSame(source.getMediaInfo(), first.getMediaInfo());
		assertNotSame(first.getMediaInfo(), second.getMediaInfo());
		assertNull(source.getTranscodingSettings());
		assertEquals(ControlPoint.getRenderer(), source.getDefaultRenderer());
		assertThrows(IOException.class, () -> ResourceVariants.bind(source, target, ResourceVariant.MP3));
		assertThrows(IllegalArgumentException.class, () -> ResourceVariants.bind(source, target, ResourceVariant.AUTO));
	}

	@Test
	void variantUrlsRoundTripAndUnknownVariantsNeverBecomeAuto() {
		for (ResourceVariant variant : ResourceVariant.values()) {
			MediaServerRequest request = new MediaServerRequest(ResourceVariants.url(source, variant));
			assertEquals("123", request.getResourceId());
			assertEquals(variant, ResourceVariants.fromPath(request.getOptionalPath()));
		}
		assertNull(ResourceVariants.fromPath("variant/not-a-format/music.flac"));
		assertNull(ResourceVariants.fromPath("variant/mp3"));
		assertNull(ResourceVariants.fromPath("variant/mp3/"));
		assertNull(ResourceVariants.fromPath("filename.mp3"));
		assertEquals("", new MediaServerRequest("/ums/media/uuid/123").getOptionalPath());
	}

	@Test
	void realDeviceBrowseKeepsItsOwnResources() throws Exception {
		assertTrue(ResourceVariants.appliesTo(source));
		var deviceSource = new RealFile(new Renderer((String) null), new File("song.flac"));
		deviceSource.setFormat(new FLAC());
		assertFalse(ResourceVariants.appliesTo(deviceSource));
	}

	@Test
	void liveOriginalDoesNotAdvertiseFiniteLengthOrDuration() {
		var live = new WebAudioStream(ControlPoint.getRenderer(), "radio", "http://localhost/radio", null) {
			@Override
			public boolean isUnboundedLiveStream() {
				return true;
			}
		};
		live.setFormat(new FLAC());
		live.setMediaInfo(source.getMediaInfo());
		for (var resource : ResourceVariants.resources(live)) {
			assertNull(resource.getSize());
			assertNull(resource.getDuration());
		}
	}
}
