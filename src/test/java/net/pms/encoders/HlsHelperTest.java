package net.pms.encoders;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.media.video.MediaVideo;
import net.pms.renderers.Renderer;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HlsHelperTest {
	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	@Test
	void audioRenditionChannelsAttributeIsQuoted() throws Exception {
		var config = new UmsConfiguration(false);
		var renderer =
				new Renderer((String) null) {
					@Override
					public UmsConfiguration getUmsConfiguration() {
						return config;
					}
				};
		var item = new RealFile(renderer, new File("sample.mkv"));
		var media = new MediaInfo();
		var video = new MediaVideo();
		video.setWidth(1280);
		video.setHeight(720);
		media.addVideoTrack(video);
		var audio = new MediaAudio();
		audio.setId(0);
		media.addAudioTrack(audio);
		item.setMediaInfo(media);
		item.setTranscodingSettings(
				new TranscodingSettings(new FFmpegHlsVideo(), EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")));

		String playlist = HlsHelper.getHLSm3u8(item, renderer, "/");
		assertTrue(playlist.contains("#EXT-X-MEDIA:TYPE=AUDIO"), playlist);
		assertTrue(playlist.contains(",CHANNELS=\"2\","), playlist);
	}
}
