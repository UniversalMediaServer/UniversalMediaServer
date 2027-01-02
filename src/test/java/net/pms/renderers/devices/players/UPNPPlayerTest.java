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
package net.pms.renderers.devices.players;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.formats.MKV;
import net.pms.media.MediaInfo;
import net.pms.media.video.MediaVideo;
import net.pms.network.mediaserver.MediaServer;
import net.pms.network.mediaserver.jupnp.UmsUpnpService;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.JUPnPDeviceHelper;
import net.pms.renderers.Renderer;
import net.pms.store.MediaStore;
import net.pms.store.StoreResource;
import net.pms.store.item.RealFile;
import net.pms.util.XmlUtils;
import org.jupnp.binding.annotations.*;
import org.jupnp.model.DefaultServiceManager;
import org.jupnp.model.action.ActionException;
import org.jupnp.model.meta.DeviceDetails;
import org.jupnp.model.meta.DeviceIdentity;
import org.jupnp.model.meta.LocalDevice;
import org.jupnp.model.meta.LocalService;
import org.jupnp.model.types.UDADeviceType;
import org.jupnp.model.types.UDN;
import org.jupnp.model.types.UnsignedIntegerFourBytes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

class UPNPPlayerTest {

	private static final String DEVICE_ID = "didl-player-test";
	private static final String URI = "http://example.test/film.mkv";
	private static final String TITLE = "Žluťoučký & <film> \"test\" &lt;literal&gt;";
	private static final String DIDL_NS = "urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/";
	private static final String DC_NS = "http://purl.org/dc/elements/1.1/";
	private UmsConfiguration previousConfiguration;
	private UmsUpnpService previousService;
	private Renderer previousRenderer;
	private Renderer renderer;
	private RealFile resource;
	private UPNPPlayer player;
	private Transport transport;
	private boolean pushMetadata = true;

	@BeforeEach
	void setup() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		previousConfiguration = PMS.getConfiguration();
		UmsConfiguration configuration = new UmsConfiguration(false);
		configuration.setUuid("ba6e3a9c-10b8-4da9-9b2b-6e9df1ff419a");
		PMS.setConfiguration(configuration);
		previousService = MediaServer.upnpService;
		// Local UPnP actions execute synchronously without starting a network service.
		MediaServer.upnpService = new UmsUpnpService();
		renderer = new Renderer((String) null) {
			private MediaStore store;

			@Override
			public synchronized MediaStore getMediaStore() {
				if (store == null) {
					store = new MediaStore(this) {
						@Override
						public StoreResource getValidResource(String uri, String name) {
							return resource;
						}
					};
				}
				return store;
			}

			@Override
			public boolean isPushMetadata() {
				return pushMetadata;
			}
		};
		previousRenderer = ConnectedRenderers.addUuidRenderer(DEVICE_ID, renderer);
		resource = new RealFile(renderer, new File("film.mkv")) {
			@Override
			public String getDisplayName(boolean withSuffix) {
				return TITLE;
			}
		};
		resource.setFormat(new MKV());
		MediaInfo media = new MediaInfo();
		media.addVideoTrack(new MediaVideo());
		resource.setMediaInfo(media);
		LocalService<Transport> service = new AnnotationLocalServiceBinder().read(Transport.class);
		service.setManager(new DefaultServiceManager<>(service, Transport.class));
		transport = service.getManager().getImplementation();
		player = new UPNPPlayer(renderer);
		player.dev = new LocalDevice(new DeviceIdentity(new UDN(DEVICE_ID)),
			new UDADeviceType("MediaRenderer"), new DeviceDetails("Test renderer"), service);
	}

	@AfterEach
	@SuppressWarnings("unchecked")
	void tearDown() throws Exception {
		SwingUtilities.invokeAndWait(() -> { });
		MediaServer.upnpService = previousService;
		PMS.setConfiguration(previousConfiguration);
		// Restore the static device association without scheduling renderer deletion.
		var field = ConnectedRenderers.class.getDeclaredField("UUID_RENDERER_ASSOCIATION");
		field.setAccessible(true);
		Map<String, Renderer> renderers = (Map<String, Renderer>) field.get(null);
		if (previousRenderer == null) {
			renderers.remove(DEVICE_ID);
		} else {
			renderers.put(DEVICE_ID, previousRenderer);
		}
	}

	@Test
	void generatedMetadataIsACompleteDocumentAndPreservesEscaping() throws Exception {
		player.pressPlay(URI, null);
		assertEquals(List.of("SetAVTransportURI", "Play"), transport.actions);
		assertDidl(transport.metadata);
		assertEquals(resource.getMediaURL("", true), transport.uri);
	}

	@Test
	void siblingPlaylistItemsHaveCompleteMetadata() throws Exception {
		player.addAll(-1, List.of(resource), 0);
		SwingUtilities.invokeAndWait(() -> { });
		assertDidl(player.getPlaylist().getElementAt(0).getMetadata());
		player.pressPlay(null, null);
		assertDidl(transport.metadata);
	}

	@Test
	void repairedPlaylistItemsHaveCompleteMetadata() throws Exception {
		PlaylistItem item = new PlaylistItem(resource.getMediaURL("", true), TITLE, "obsolete");
		assertTrue(StoreResource.isResourceUrl(item.getUri()));
		assertTrue(Playlist.isValid(item, renderer));
		assertDidl(item.getMetadata());
	}

	@Test
	void suppliedMetadataIsNotUnescapedAgain() throws Exception {
		String metadata = "<DIDL-Lite xmlns=\"" + DIDL_NS + "\" xmlns:dc=\"" + DC_NS + "\">" +
			"<item id=\"1\" parentID=\"0\" restricted=\"1\"><dc:title>A &amp; B &lt;film&gt;</dc:title>" +
			"<res>http://example.test/film?a=1&amp;b=2</res></item></DIDL-Lite>";
		assertTrue(player.setURI(URI, metadata));
		assertEquals(metadata, transport.metadata);
		Document document = parse(transport.metadata);
		assertEquals("A & B <film>", document.getElementsByTagNameNS(DC_NS, "title").item(0).getTextContent());
		assertEquals("http://example.test/film?a=1&b=2", document.getElementsByTagNameNS(DIDL_NS, "res").item(0).getTextContent());
	}

	@Test
	void rejectedUriDoesNotSendPlayAndCanBeRetried() {
		transport.reject = true;
		player.pressPlay(URI, null);
		assertEquals(List.of("SetAVTransportURI"), transport.actions);
		assertTrue(player.getState().isStopped());
		transport.reject = false;
		player.pressPlay(URI, null);
		assertEquals(List.of("SetAVTransportURI", "SetAVTransportURI", "Play"), transport.actions);
	}

	@Test
	void setUriReportsRejection() {
		transport.reject = true;
		assertFalse(player.setURI(URI, null));
	}

	@Test
	void unresolvedUriDoesNotSendAnyAction() {
		resource = null;
		player.pressPlay(URI, null);
		assertTrue(transport.actions.isEmpty());
	}

	@Test
	void missingDeviceDoesNotSendPlay() {
		player.dev = null;
		player.pressPlay(URI, null);
		assertTrue(transport.actions.isEmpty());
		assertFalse(player.setURI(URI, null));
	}

	@Test
	void missingTransportServiceIsReportedAsFailure() throws Exception {
		LocalDevice device = new LocalDevice(new DeviceIdentity(new UDN(DEVICE_ID)),
			new UDADeviceType("MediaRenderer"), new DeviceDetails("No transport"), (LocalService) null);
		assertFalse(JUPnPDeviceHelper.setAVTransportURI(device, URI, null));
	}

	@Test
	void disabledMetadataStillAllowsPlayback() {
		pushMetadata = false;
		player.pressPlay(URI, null);
		assertEquals(List.of("SetAVTransportURI", "Play"), transport.actions);
		assertTrue(transport.metadata == null || transport.metadata.isEmpty());
	}

	@Test
	void resumingPausedPlaybackDoesNotSetUriAgain() {
		player.getState().setPlayback(PlayerState.PAUSED);
		player.pressPlay(null, null);
		assertEquals(List.of("Play"), transport.actions);
	}

	@Test
	void playingTheCurrentUriDoesNotSetItAgain() {
		player.getState().setUri(URI);
		player.pressPlay(URI, null);
		assertEquals(List.of("Play"), transport.actions);
	}

	private static Document parse(String metadata) throws Exception {
		var factory = XmlUtils.xxeDisabledDocumentBuilderFactory();
		factory.setNamespaceAware(true);
		return factory.newDocumentBuilder().parse(new InputSource(new StringReader(metadata)));
	}

	private static void assertDidl(String metadata) throws Exception {
		Document document = parse(metadata);
		assertEquals("DIDL-Lite", document.getDocumentElement().getLocalName());
		assertEquals(DIDL_NS, document.getDocumentElement().getNamespaceURI());
		assertEquals(1, document.getElementsByTagNameNS(DIDL_NS, "item").getLength());
		assertEquals(TITLE, document.getElementsByTagNameNS(DC_NS, "title").item(0).getTextContent());
		assertEquals(1, document.getElementsByTagNameNS("urn:schemas-upnp-org:metadata-1-0/upnp/", "class").getLength());
		assertEquals("http://www.sec.co.kr/", document.getDocumentElement().lookupNamespaceURI("sec"));
		assertEquals("http://www.pv.com/pvns/", document.getDocumentElement().lookupNamespaceURI("pv"));
	}

	@UpnpService(serviceId = @UpnpServiceId("AVTransport"), serviceType = @UpnpServiceType(value = "AVTransport", version = 1))
	@UpnpStateVariables({
		@UpnpStateVariable(name = "A_ARG_TYPE_InstanceID", datatype = "ui4", sendEvents = false),
		@UpnpStateVariable(name = "AVTransportURI", datatype = "string", sendEvents = false),
		@UpnpStateVariable(name = "AVTransportURIMetaData", datatype = "string", sendEvents = false),
		@UpnpStateVariable(name = "TransportPlaySpeed", datatype = "string", sendEvents = false)
	})
	public static class Transport {
		private final List<String> actions = new ArrayList<>();
		private boolean reject;
		private String uri;
		private String metadata;

		@UpnpAction
		public void setAVTransportURI(
			@UpnpInputArgument(name = "InstanceID", stateVariable = "A_ARG_TYPE_InstanceID") UnsignedIntegerFourBytes instanceId,
			@UpnpInputArgument(name = "CurrentURI", stateVariable = "AVTransportURI") String currentUri,
			@UpnpInputArgument(name = "CurrentURIMetaData", stateVariable = "AVTransportURIMetaData") String currentMetadata
		) throws ActionException {
			actions.add("SetAVTransportURI");
			if (reject) {
				throw new ActionException(402, "Invalid Args");
			}
			uri = currentUri;
			metadata = currentMetadata;
		}

		@UpnpAction
		public void play(
			@UpnpInputArgument(name = "InstanceID", stateVariable = "A_ARG_TYPE_InstanceID") UnsignedIntegerFourBytes instanceId,
			@UpnpInputArgument(name = "Speed", stateVariable = "TransportPlaySpeed") String speed
		) {
			actions.add("Play");
		}
	}
}
