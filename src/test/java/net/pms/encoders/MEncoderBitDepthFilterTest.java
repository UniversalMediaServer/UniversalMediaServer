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

import net.pms.media.video.MediaVideo;
import org.junit.jupiter.api.Test;

/**
 * MEncoder must convert video with more than 8 bits per channel to 8-bit
 * before the filters that add bars, or the bars come out green.
 */
class MEncoderBitDepthFilterTest {

	private static final String KEEP_ASPECT_RATIO_FILTERS = "expand=::::0:16/9,scale=1920:1080,softskip";

	@Test
	void tenBitVideoIsConvertedBeforeTheOtherFilters() {
		assertEquals(
			"format=yv12," + KEEP_ASPECT_RATIO_FILTERS,
			MEncoderVideo.getVideoFilterForBitDepth(KEEP_ASPECT_RATIO_FILTERS, videoTrack(10))
		);
	}

	@Test
	void eightBitVideoFiltersAreUnchanged() {
		assertEquals(
			KEEP_ASPECT_RATIO_FILTERS,
			MEncoderVideo.getVideoFilterForBitDepth(KEEP_ASPECT_RATIO_FILTERS, videoTrack(8))
		);
	}

	@Test
	void videoWithUnknownBitDepthFiltersAreUnchanged() {
		assertEquals(
			KEEP_ASPECT_RATIO_FILTERS,
			MEncoderVideo.getVideoFilterForBitDepth(KEEP_ASPECT_RATIO_FILTERS, new MediaVideo())
		);
	}

	private static MediaVideo videoTrack(int bitDepth) {
		MediaVideo video = new MediaVideo();
		video.setWidth(1920);
		video.setHeight(800);
		video.setBitDepth(bitDepth);
		return video;
	}

}
