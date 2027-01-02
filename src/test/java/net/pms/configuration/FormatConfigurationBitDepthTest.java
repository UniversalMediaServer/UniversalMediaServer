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
package net.pms.configuration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import net.pms.PMS;
import net.pms.renderers.Renderer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The "vbd" entry of a Supported line decides which video bit depths that
 * line accepts. Lines without it use SupportedVideoBitDepths.
 */
class FormatConfigurationBitDepthTest {

	private static final String MKV = "video/x-matroska";

	private static UmsConfiguration umsConfiguration;

	@BeforeAll
	static void configure() throws Exception {
		System.setProperty(PMS.PROPERTY_RUNNING_TESTS, "true");
		umsConfiguration = new UmsConfiguration(false);
		PMS.setConfiguration(umsConfiguration);
	}

	@Test
	void vbdAllowsBitDepthMissingFromSupportedVideoBitDepths() throws Exception {
		assertEquals(MKV, match("f:mkv v:h264 vbd:8|10 m:video/x-matroska", "8", 10));
	}

	@Test
	void vbdRejectsBitDepthIncludedInSupportedVideoBitDepths() throws Exception {
		assertNull(match("f:mkv v:h264 vbd:8 m:video/x-matroska", "8,10,12", 10));
	}

	@Test
	void lineWithoutVbdUsesSupportedVideoBitDepths() throws Exception {
		assertNull(match("f:mkv v:h264 m:video/x-matroska", "8", 10));
		assertEquals(MKV, match("f:mkv v:h264 m:video/x-matroska", "8,10", 10));
	}

	@Test
	void lineWithoutVbdAcceptsAnyBitDepthWithoutRenderer() {
		var formatConfiguration = new FormatConfiguration(List.of("f:mkv v:h264 m:video/x-matroska"));
		assertEquals(MKV, formatConfiguration.getMatchedMIMEtype("mkv", "h264", null, 10));
	}

	private static String match(String supportLine, String supportedVideoBitDepths, int videoBitDepth) throws Exception {
		var renderer = new Renderer((String) null) {
			@Override
			public UmsConfiguration getUmsConfiguration() {
				return umsConfiguration;
			}

			@Override
			public String getSupportedVideoBitDepths() {
				return supportedVideoBitDepths;
			}
		};
		return new FormatConfiguration(List.of(supportLine)).getMatchedMIMEtype(
			"mkv",
			"h264",
			null,
			0,
			0,
			0,
			0,
			0,
			0,
			videoBitDepth,
			null,
			null,
			null,
			null,
			false,
			null,
			renderer
		);
	}

}
