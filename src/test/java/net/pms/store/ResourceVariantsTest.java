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

import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.xml.parsers.DocumentBuilderFactory;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.configuration.RendererConfiguration;
import net.pms.encoders.EncodingFormat;
import net.pms.encoders.ResourceVariantHls;
import net.pms.external.audioaddict.AudioAddictTrackDto;
import net.pms.formats.Format;
import net.pms.media.video.MediaVideo;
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
import net.pms.store.container.audioaddict.AudioAddictFileStream;
import net.pms.store.item.FeedItem;
import net.pms.store.item.RealFile;
import net.pms.store.item.WebAudioStream;
import net.pms.store.item.WebVideoStream;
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
	void bothDidlGeneratorsAdvertiseOnlyOriginalWhenTranscodingIsDisabled() throws Exception {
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
			assertEquals(1, mediaResources.size(), xml);
			Element original = mediaResources.get(0);
			assertEquals("http-get:*:audio/flac:DLNA.ORG_CI=0", original.getAttribute("protocolInfo"));
			assertEquals("12345", original.getAttribute("size"));
			assertTrue(original.getTextContent().contains("/variant/original/"));
			assertFalse(original.getAttribute("protocolInfo").contains("DLNA.ORG_PN="));
		}
	}

	@Test
	void browsingAudioAddictDoesNotProbeTheOrigin() throws Exception {
		AtomicInteger probes = new AtomicInteger();
		HttpServer origin = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		origin.createContext("/episode.mp3", exchange -> {
			try (exchange) {
				if ("bytes=0-1".equals(exchange.getRequestHeaders().getFirst("Range"))) {
					probes.incrementAndGet();
					exchange.getResponseHeaders().set("Content-Range", "bytes 0-1/12345");
					exchange.sendResponseHeaders(206, 2);
					exchange.getResponseBody().write(new byte[2]);
				} else {
					exchange.sendResponseHeaders(400, -1);
				}
			}
		});
		origin.start();
		try {
			AudioAddictTrackDto track = new AudioAddictTrackDto();
			track.title = "An episode";
			track.contentUrl = "http://127.0.0.1:" + origin.getAddress().getPort() + "/episode.mp3";
			var episode = AudioAddictFileStream.from(ControlPoint.getRenderer(), track);
			episode.setId("124");
			assertTrue(episode.isValid());
			assertTrue(ResourceVariants.appliesTo(episode));
			for (String xml : List.of(
				DidlHelper.getDidlResults(List.of(episode)),
				new Result().addItem(StoreResourceHelper.getItem(episode, "*")).toString()
			)) {
				assertTrue(xml.contains("/variant/original/"), xml);
				assertFalse(xml.contains(" size="), xml);
			}
			assertEquals(0, probes.get());

			var playback = ResourceVariants.bind(episode, new Renderer((String) null), ResourceVariant.ORIGINAL);
			assertEquals(12345, playback.length());
			assertFalse(playback.isUnboundedLiveStream());
			assertEquals(12345L, ResourceVariants.resources(episode).getFirst().getSize().longValue());
			assertEquals(1, probes.get());
		} finally {
			origin.stop(0);
		}
	}

	@Test
	void bothDidlGeneratorsAdvertiseImportOnlyWhenWritesAreEnabled() throws Exception {
		var config = ControlPoint.getRenderer().getUmsConfiguration();
		boolean previousCds = config.isUpnpCdsWrite();
		boolean previousAnonymous = config.isAnonymousDevicesWrite();
		try {
			for (boolean allowed : List.of(false, true)) {
				config.setUpnpCdsWrite(allowed);
				config.setAnonymousDevicesWrite(allowed);
				for (String xml : List.of(DidlHelper.getDidlResults(List.of(source)),
						new Result().addItem(StoreResourceHelper.getItem(source, "*")).toString())) {
					var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
					var resources = document.getElementsByTagName("res");
					for (int i = 0; i < resources.getLength(); i++) {
						Element resource = (Element) resources.item(i);
						if (resource.getTextContent().contains("/variant/original/")) {
							assertEquals(allowed, resource.getAttribute("importUri").contains("/import?id=123"), xml);
						}
					}
				}
			}
		} finally {
			config.setUpnpCdsWrite(previousCds);
			config.setAnonymousDevicesWrite(previousAnonymous);
		}
	}

	@Test
	void fixedTranscodingDeclaresConversionEvenWhenMimeTypeMatchesOriginal() {
		assertEquals("http-get:*:audio/flac:DLNA.ORG_CI=0",
			ResourceVariants.protocolInfo(source, ResourceVariant.ORIGINAL).toString());
		assertEquals("http-get:*:audio/flac:DLNA.ORG_CI=1",
			ResourceVariants.protocolInfo(source, ResourceVariant.FLAC).toString());
	}

	@Test
	void directYouTubeDoesNotAdvertiseAdaptiveTrackSizeOrSeekability() throws Exception {
		var stream = new WebVideoStream(ControlPoint.getRenderer(), "A video", "https://www.youtube.com/shorts/example", null);
		assertTrue(stream.isValid());
		stream.setId("123");
		MediaInfo media = new MediaInfo();
		media.setMediaParser("WEBSTREAM");
		media.setMimeType("video/mp4; codecs=avc1");
		media.setSize(20986107);
		media.setDuration(69.799);
		stream.setMediaInfo(media);
		for (String xml : List.of(DidlHelper.getDidlResults(List.of(stream)),
			new Result().addItem(StoreResourceHelper.getItem(stream, "*")).toString())) {
			var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
			var resource = (Element) document.getElementsByTagName("res").item(0);
			assertEquals("http-get:*:video/mp4:*", resource.getAttribute("protocolInfo"));
			assertFalse(resource.hasAttribute("size"));
			assertFalse(resource.hasAttribute("bitrate"));
			assertTrue(resource.getTextContent().contains("/ums/media/"));
		}
	}

	@Test
	void transcodedYoutubeFeedHasAnUnknownLengthBeforePlayback() throws Exception {
		var renderer = new Renderer((String) null) {
			@Override
			public boolean isChunkedTransfer() {
				return true;
			}
		};
		var item = new FeedItem(renderer, "A video", "https://www.youtube.com/shorts/example", null, new MediaInfo(), Format.VIDEO) {
			@Override
			public boolean isTranscoded() {
				return true;
			}
		};
		assertTrue(item.isValid());
		assertEquals(StoreResource.TRANS_SIZE, item.length());
		assertTrue(item.isChunkedTranscode(renderer));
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
		assertThrows(IllegalArgumentException.class, () -> ResourceVariants.bind(source, target, null));
	}

	@Test
	void variantUrlsRoundTripAndRejectUnknownVariants() {
		for (ResourceVariant variant : ResourceVariant.values()) {
			MediaServerRequest request = new MediaServerRequest(ResourceVariants.url(source, variant));
			assertEquals("123", request.getResourceId());
			assertEquals(variant, ResourceVariants.fromPath(request.getOptionalPath()));
		}
		assertTrue(ResourceVariants.isVariantPath("variant/auto/music.flac"));
		assertNull(ResourceVariants.fromPath("variant/auto/music.flac"));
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
	void everyRecognizedRendererOutputHasAFixedRepresentation() {
		for (EncodingFormat format : EncodingFormat.AUDIO.values()) {
			assertTrue(ResourceVariant.fromEncodingFormat(format).isConverted(), format.toString());
		}
		for (EncodingFormat format : EncodingFormat.VIDEO.values()) {
			assertTrue(ResourceVariant.fromEncodingFormat(format).isConverted(), format.toString());
		}
		assertEquals(ResourceVariant.H264_AAC_HLS,
			ResourceVariant.fromEncodingFormat(EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")));
		assertEquals(ResourceVariant.H264_AC3_HLS,
			ResourceVariant.fromEncodingFormat(EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AC3")));
		assertNull(ResourceVariant.fromEncodingFormat(new EncodingFormat("unknown", "custom", "custom")));
	}

	@Test
	void configuredTargetsAreMergedDeduplicatedAndRefreshed() {
		RendererConfiguration first = new RendererConfiguration();
		RendererConfiguration second = new RendererConfiguration();
		first.getConfiguration().setProperty("TranscodeVideo", "MP4-H265-AC3,WMV,WMV");
		second.getConfiguration().setProperty("TranscodeVideo", "HLS-MPEGTS-H264-AAC,HLS-MPEGTS-H264-AC3,WMV");
		first.getConfiguration().setProperty("TranscodeAudio", "OGG");
		second.getConfiguration().setProperty("TranscodeAudio", "FLAC");
		var requested = ResourceVariants.requestedVariants(List.of(first, second));
		assertTrue(requested.containsAll(List.of(ResourceVariant.H265_AC3_MP4, ResourceVariant.WMV,
			ResourceVariant.H264_AAC_HLS, ResourceVariant.H264_AC3_HLS, ResourceVariant.OGG, ResourceVariant.FLAC)));
		assertEquals(1, requested.stream().filter(variant -> variant == ResourceVariant.WMV).count());
		first.getConfiguration().setProperty("TranscodeVideo", "MP4-H264-AAC");
		second.getConfiguration().setProperty("TranscodeVideo", "MPEGTS-H265-AAC");
		requested = ResourceVariants.requestedVariants(List.of(first, second));
		assertTrue(requested.contains(ResourceVariant.H264_AAC_MP4));
		assertTrue(requested.contains(ResourceVariant.H265_AAC_TS));
		assertFalse(requested.contains(ResourceVariant.WMV));
		assertFalse(requested.contains(ResourceVariant.H264_AAC_HLS));
	}

	@Test
	void fixedHlsCoversTheWholeDurationAndRejectsInvalidSegments() {
		source.getMediaInfo().addVideoTrack(new MediaVideo());
		source.getMediaInfo().setDuration(12.5);
		String playlist = ResourceVariantHls.playlist(source);
		assertTrue(playlist.contains("#EXTINF:6.000000,\nsegment-0.ts"));
		assertTrue(playlist.contains("#EXTINF:6.000000,\nsegment-1.ts"));
		assertTrue(playlist.contains("#EXTINF:0.500000,\nsegment-2.ts"));
		assertTrue(playlist.endsWith("#EXT-X-ENDLIST\n"));
		assertEquals(new ResourceVariantHls.Segment(12, 0.5), ResourceVariantHls.segment(source, "segment-2.ts"));
		assertNull(ResourceVariantHls.segment(source, "segment-3.ts"));
		assertNull(ResourceVariantHls.segment(source, "segment--1.ts"));
		assertNull(ResourceVariantHls.segment(source, "../segment-0.ts"));
		assertNull(ResourceVariantHls.segment(source, "segment-999999999999999.ts"));
		source.getMediaInfo().setDuration(Double.POSITIVE_INFINITY);
		assertFalse(ResourceVariantHls.supports(source));
		source.getMediaInfo().setDuration(0D);
		assertFalse(ResourceVariantHls.supports(source));
	}

	@Test
	void flacDoesNotResampleOrDownmixTheSource() {
		List<String> options = ResourceVariant.FLAC.getOutputOptions();
		assertFalse(options.contains("-ar"));
		assertFalse(options.contains("-ac"));
		assertTrue(options.contains("flac"));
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
