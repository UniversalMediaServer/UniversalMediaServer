package net.pms.network.mediaserver.jupnp.support.contentdirectory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;
import javax.xml.parsers.DocumentBuilderFactory;
import net.pms.PMS;
import net.pms.configuration.RendererConfiguration;
import net.pms.configuration.RendererConfigurations;
import net.pms.configuration.UmsConfiguration;
import net.pms.dlna.DidlHelper;
import net.pms.encoders.TranscodingSettings;
import net.pms.external.audioaddict.Platform;
import net.pms.formats.Format;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.video.MediaVideo;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.Result;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.StoreResourceHelper;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.store.MediaInfoStore;
import net.pms.store.MediaStore;
import net.pms.store.StoreContainer;
import net.pms.store.container.PlaylistFolder;
import net.pms.store.container.audioaddict.AudioAddictEvents;
import net.pms.store.container.audioaddict.AudioAddictRadioStream;
import net.pms.store.item.WebAudioStream;
import net.pms.store.item.WebVideoStream;
import org.jupnp.model.message.Connection;
import org.jupnp.model.message.UpnpHeaders;
import org.jupnp.model.profile.RemoteClientInfo;
import org.jupnp.model.types.UnsignedIntegerFourBytes;
import org.jupnp.support.contentdirectory.ContentDirectoryException;
import org.jupnp.support.model.SearchResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

class BrowseRendererProfileTest {

	private static final String SONY_HEADER = "av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KDL-55HX800\"; mv=\"1.7\";";
	private UmsConfiguration previous;
	private UmsConfiguration configuration;
	private InetAddress address;
	private Map<InetAddress, List<Renderer>> associations;
	private List<Renderer> previousAssociations;

	@BeforeEach
	void configure() throws Exception {
		previous = PMS.getConfiguration();
		configuration = new UmsConfiguration(false);
		configuration.setAuthenticationEnabled(false);
		configuration.setResume(false);
		configuration.getConfiguration().setProperty("code_enable", false);
		PMS.setConfiguration(configuration);
		RendererConfigurations.loadRendererConfigurations();
		address = InetAddress.getByName("127.0.0.247");
		Field field = ConnectedRenderers.class.getDeclaredField("ADDRESS_RENDERER_ASSOCIATION");
		field.setAccessible(true);
		@SuppressWarnings("unchecked")
		Map<InetAddress, List<Renderer>> known = (Map<InetAddress, List<Renderer>>) field.get(null);
		associations = known;
		previousAssociations = associations.put(address, new ArrayList<>());
	}

	@AfterEach
	void restore() {
		if (associations != null) {
			if (previousAssociations == null) {
				associations.remove(address);
			} else {
				associations.put(address, previousAssociations);
			}
		}
		PMS.setConfiguration(previous);
	}

	@Test
	void sonyUsesItsOwnProfileWithoutAuthentication() throws Exception {
		Renderer sony = associateSony(false);
		assertSame(sony, UmsContentDirectoryService.getBrowseRenderer(sonyRequest()));
	}

	@Test
	void unknownControllerDoesNotInheritTheDeviceAtTheSameAddress() throws Exception {
		Renderer sony = associateSony(false);
		assertSame(ControlPoint.getRenderer(), UmsContentDirectoryService.getBrowseRenderer(request("Unknown Renderer")));
		assertEquals("Sony Bravia HX", sony.getConfName());
	}

	@Test
	void controllersKeepTheNeutralCatalogEvenWhenTheyHaveAProfile() throws Exception {
		Renderer sony = associateSony(false);
		assertSame(ControlPoint.getRenderer(), UmsContentDirectoryService.getBrowseRenderer(request("nextcp/2.0")));
		assertSame(ControlPoint.getRenderer(), UmsContentDirectoryService.getBrowseRenderer(request("BubbleUPnP UPnP/1.1")));
		assertEquals("Sony Bravia HX", sony.getConfName());
	}

	@Test
	void authenticatedRequestsStillEnforceTheDeviceAllowList() throws Exception {
		configuration.setAuthenticationEnabled(true);
		associateSony(true);
		assertNull(UmsContentDirectoryService.getBrowseRenderer(sonyRequest()));
	}

	@Test
	void authenticatedAllowedDeviceStillUsesItsOwnProfile() throws Exception {
		configuration.setAuthenticationEnabled(true);
		Renderer sony = associateSony(false);
		assertSame(sony, UmsContentDirectoryService.getBrowseRenderer(sonyRequest()));
	}

	@Test
	void neutralCatalogRetainsStreamsWithoutSelectingAnEngineOrAdvertisingADlnaProfile() throws Exception {
		Renderer neutral = ControlPoint.getRenderer();
		neutral.getUmsConfiguration().setResume(false);
		neutral.getUmsConfiguration().setShowRecentlyPlayedFolder(true);
		neutral.getUmsConfiguration().setShowTranscodeFolder(true);
		neutral.getUmsConfiguration().getConfiguration().setProperty("code_enable", false);
		String url = "http://127.0.0.1/neutral-" + UUID.randomUUID() + ".m2ts";
		MediaInfoStore.storeMediaInfo(url, parsedStream());
		try {
			StoreContainer catalog = new StoreContainer(neutral, "catalog", null);
			WebVideoStream stream = stream(neutral, url);
			// A recently played item must not bring a previous device's settings into the catalog.
			stream.setTranscodingSettings(new TranscodingSettings(null, null));
			catalog.addChild(stream);
			assertEquals(List.of(stream), catalog.getChildren());
			assertFalse(stream.isTranscoded());
			assertNull(stream.resolveTranscodingSettings());
			assertTrue(neutral.getTranscodingFormats().isEmpty());
			assertFalse(catalog.supportsTranscodeFolder());
			assertFalse(stream.supportsTranscodeFolder());
			for (String xml : descriptions(stream)) {
				assertEquals("http-get:*:video/mpeg:DLNA.ORG_CI=0", videoProtocolInfo(xml));
				assertFalse(xml.contains("_transcoded_to"));
			}
		} finally {
			MediaInfoStore.removeMediaEntryFromCache(url);
			neutral.getUmsConfiguration().setShowRecentlyPlayedFolder(false);
		}
	}

	@Test
	void sonyBrowseDescriptionAppliesItsDlnaCorrectionsBeforePlayback() throws Exception {
		Renderer sony = associateSony(false);
		sony.getUmsConfiguration().getConfiguration().setProperty("code_enable", false);
		sony.getUmsConfiguration().setResume(false);
		String url = "http://127.0.0.1/sony-" + UUID.randomUUID() + ".m2ts";
		MediaInfoStore.storeMediaInfo(url, parsedStream());
		try {
			Renderer selected = UmsContentDirectoryService.getBrowseRenderer(sonyRequest());
			WebVideoStream stream = stream(selected, url);
			StoreContainer folder = new StoreContainer(selected, "streams", null);
			folder.addChild(stream);
			assertTrue(folder.getChildren().contains(stream));
			assertFalse(stream.isTranscoded());
			for (String xml : descriptions(stream)) {
				assertTrue(xml.contains("DLNA.ORG_PN=AVC_TS_HD_60_AC3"), xml);
				assertFalse(xml.contains("MPEG_PS_PAL"), xml);
				assertFalse(xml.contains("_transcoded_to"), xml);
			}
		} finally {
			MediaInfoStore.removeMediaEntryFromCache(url);
		}
	}

	@Test
	void deviceTreeResolvesAColdStreamBeforeChoosingItsBrowseFormat() throws Exception {
		Renderer sony = associateSony(false);
		sony.getUmsConfiguration().getConfiguration().setProperty("code_enable", false);
		sony.getUmsConfiguration().setResume(false);
		WebVideoStream stream = new WebVideoStream(sony, "cold stream", "http://127.0.0.1/cold.m2ts", null) {
			@Override
			public synchronized void resolve() {
				setMediaInfo(parsedStream());
			}
		};
		StoreContainer folder = new StoreContainer(sony, "streams", null);
		folder.addChild(stream);
		assertNotNull(stream.getMediaInfo());
		assertTrue(stream.getMediaInfo().isMediaParsed());
		assertFalse(stream.isTranscoded());
	}

	@Test
	void searchesPlayableBroadcastsAndPagesTheMatches() throws Exception {
		Renderer renderer = ControlPoint.getRenderer();
		renderer.getUmsConfiguration().setResume(false);
		renderer.getUmsConfiguration().getConfiguration().setProperty("code_enable", false);
		MediaStore store = renderer.getMediaStore();
		PlaylistFolder playlist = new PlaylistFolder(renderer, "Radio test", "radio-search-test.m3u", Format.AUDIO);
		playlist.setDiscovered(true);
		store.addChild(playlist);
		AudioAddictEvents events = new AudioAddictEvents(renderer, Platform.DI_FM) {
			@Override
			public synchronized void discoverChildren() {
				throw new AssertionError("Broadcast search must not load on-demand content");
			}
		};
		store.addChild(events);
		UmsContentDirectoryService service = new UmsContentDirectoryService();
		Field timer = UmsContentDirectoryService.class.getDeclaredField("systemUpdateIdTimer");
		timer.setAccessible(true);
		try {
			AudioAddictRadioStream jazz = new AudioAddictRadioStream(renderer, "Jazz Live", "http://127.0.0.1/jazz.mp3", null, Platform.RADIO_TUNES, 1);
			AudioAddictRadioStream duplicate = new AudioAddictRadioStream(renderer, "Jazz Live", "http://127.0.0.1/jazz.mp3", null, Platform.RADIO_TUNES, 1);
			WebAudioStream other = new WebAudioStream(renderer, "Smooth Jazz", "http://127.0.0.1/smooth.mp3", null);
			WebAudioStream recording = new WebAudioStream(renderer, "Recorded Jazz", "http://127.0.0.1/recording.mp3", null);
			for (WebAudioStream stream : List.of(jazz, duplicate, other, recording)) {
				MediaInfo media = new MediaInfo();
				media.setMimeType("audio/mpeg");
				media.setMediaParser("STATIC");
				MediaAudio audio = new MediaAudio();
				audio.setCodec("mp3");
				media.addAudioTrack(audio);
				if (stream == recording) {
					media.setSize(8192);
					media.setDuration(24.0);
				}
				stream.setMediaInfo(media);
				playlist.addChild(stream);
			}

			String criteria = "(upnp:class derivedfrom \"object.item.audioItem.audioBroadcast\" and dc:title contains \"jAzZ\")";
			SearchResult first = service.search(playlist.getResourceId(), criteria, "*", new UnsignedIntegerFourBytes(0),
					new UnsignedIntegerFourBytes(1), "+dc:title", request("nextcp/2.0"));
			assertEquals(2, first.getTotalMatchesLong());
			assertEquals(1, first.getCountLong());
			assertTrue(first.getResult().contains("object.item.audioItem.audioBroadcast"), first.getResult());
			assertTrue(first.getResult().contains("Jazz Live"), first.getResult());
			assertTrue(first.getResult().contains("/" + jazz.getResourceId() + "/"), first.getResult());
			assertFalse(first.getResult().contains("Smooth Jazz"), first.getResult());

			SearchResult rest = service.search(playlist.getResourceId(), criteria, "*", new UnsignedIntegerFourBytes(1),
					new UnsignedIntegerFourBytes(0), "+dc:title", request("nextcp/2.0"));
			assertEquals(2, rest.getTotalMatchesLong());
			assertEquals(1, rest.getCountLong());
			assertTrue(rest.getResult().contains("Smooth Jazz"), rest.getResult());
			assertFalse(rest.getResult().contains("Recorded Jazz"), rest.getResult());

			String byTitle = "(dc:title = \"Jazz Live\") and (upnp:class = \"object.item.audioItem.audioBroadcast\")";
			SearchResult exact = service.search("0", byTitle, "*", new UnsignedIntegerFourBytes(0),
					new UnsignedIntegerFourBytes(0), "", request("nextcp/2.0"));
			assertEquals(1, exact.getTotalMatchesLong());

			SearchResult onDemand = service.search(events.getResourceId(), byTitle, "*", new UnsignedIntegerFourBytes(0),
					new UnsignedIntegerFourBytes(0), "", request("nextcp/2.0"));
			assertEquals(0, onDemand.getTotalMatchesLong());

			SearchResult beyond = service.search(playlist.getResourceId(), criteria, "*", new UnsignedIntegerFourBytes(10),
					new UnsignedIntegerFourBytes(0), "", request("nextcp/2.0"));
			assertEquals(0, beyond.getCountLong());
			assertEquals(2, beyond.getTotalMatchesLong());

			ContentDirectoryException unsupported = assertThrows(ContentDirectoryException.class, () -> service.search(
					playlist.getResourceId(), criteria.replace(" and ", " or "), "*", new UnsignedIntegerFourBytes(0),
					new UnsignedIntegerFourBytes(0), "", request("nextcp/2.0")));
			assertEquals(708, unsupported.getErrorCode());
		} finally {
			((Timer) timer.get(service)).cancel();
			store.removeChild(events);
			store.removeChild(playlist);
		}
	}

	private Renderer associateSony(boolean denied) throws Exception {
		RendererConfiguration profile = RendererConfigurations.getEnabledRenderersConfigurations().stream()
			.filter(candidate -> "Sony Bravia HX".equals(candidate.getConfName()))
			.findFirst().orElseThrow();
		Object old = profile.getConfiguration().getProperty("DLNAProfileChanges");
		profile.getConfiguration().setProperty("DLNAProfileChanges",
			"MPEG_PS_NTSC=AVC_TS_HD_60_AC3|MPEG_PS_PAL=AVC_TS_HD_60_AC3|AVC_TS_NA=AVC_TS_HD_60_AC3");
		Renderer renderer;
		try {
			renderer = new Renderer(profile, address) {
				@Override
				public boolean isAllowed() {
					return !denied;
				}
			};
		} finally {
			if (old == null) {
				profile.getConfiguration().clearProperty("DLNAProfileChanges");
			} else {
				profile.getConfiguration().setProperty("DLNAProfileChanges", old);
			}
		}
		ConnectedRenderers.addRendererAssociation(address, renderer);
		return renderer;
	}

	private RemoteClientInfo sonyRequest() {
		RemoteClientInfo request = request("UPnP/1.0");
		request.getRequestHeaders().add("X-AV-Client-Info", SONY_HEADER);
		return request;
	}

	private RemoteClientInfo request(String userAgent) {
		UpnpHeaders headers = new UpnpHeaders();
		headers.add("User-Agent", userAgent);
		return new RemoteClientInfo(new Connection() {
			@Override
			public boolean isOpen() {
				return true;
			}

			@Override
			public InetAddress getRemoteAddress() {
				return address;
			}

			@Override
			public InetAddress getLocalAddress() {
				return address;
			}
		}, headers);
	}

	private static WebVideoStream stream(Renderer renderer, String url) {
		return new WebVideoStream(renderer, "test10", url, null) {
			@Override
			public String getMediaURL() {
				return "http://localhost/media/test10";
			}
		};
	}

	private static MediaInfo parsedStream() {
		MediaInfo media = new MediaInfo();
		media.setContainer("mpegts");
		media.setMimeType("video/mpeg");
		MediaVideo video = new MediaVideo();
		video.setCodec("h264");
		video.setWidth(1280);
		video.setHeight(720);
		video.setFrameRate(60D);
		media.addVideoTrack(video);
		MediaAudio audio = new MediaAudio();
		audio.setCodec("ac3");
		media.addAudioTrack(audio);
		media.setMediaParser("WEBSTREAM");
		return media;
	}

	private static List<String> descriptions(WebVideoStream stream) {
		return List.of(
			DidlHelper.getDidlResults(List.of(stream)),
			new Result().addItem(StoreResourceHelper.getItem(stream, "*")).toString()
		);
	}

	private static String videoProtocolInfo(String xml) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		var document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
		var resources = document.getElementsByTagNameNS("urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/", "res");
		for (int i = 0; i < resources.getLength(); i++) {
			String protocolInfo = ((Element) resources.item(i)).getAttribute("protocolInfo");
			if (protocolInfo.startsWith("http-get:*:video/")) {
				return protocolInfo;
			}
		}
		throw new AssertionError("No video resource in " + xml);
	}
}
