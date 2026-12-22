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
package net.pms.network.configuration;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import net.pms.PMS;
import net.pms.TestHelper;
import net.pms.configuration.UmsConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class NetworkConfigurationTest {

	@BeforeAll
	static void setUp() throws Exception {
		TestHelper.setLoggingOff();
		PMS.get();
		PMS.setConfiguration(new UmsConfiguration(false));
	}

	/**
	 * Candidates are names: "route" carries the default route, names starting
	 * with "virtual" are virtual, names starting with "vpn" are point-to-point.
	 */
	private static String choose(String... candidates) {
		return NetworkConfiguration.chooseInterface(
			List.of(candidates),
			name -> name.contains("route"),
			name -> name.startsWith("virtual"),
			name -> name.startsWith("vpn")
		);
	}

	@Test
	void prefersDefaultRouteOverEarlierInterfaces() {
		assertEquals("lan-route", choose("lan", "virtual", "lan-route"));
	}

	@Test
	void prefersDefaultRouteOverRealWhenVirtual() {
		assertEquals("virtual-route", choose("lan", "virtual-route"));
	}

	@Test
	void ignoresDefaultRouteThroughPointToPoint() {
		assertEquals("lan", choose("vpn-route", "lan"));
	}

	@Test
	void withoutDefaultRouteTakesFirstReal() {
		assertEquals("lan1", choose("vpn", "virtual", "lan1", "lan2"));
	}

	@Test
	void withoutRealTakesFirstVirtual() {
		assertEquals("virtual1", choose("vpn", "virtual1", "virtual2"));
	}

	@Test
	void pointToPointOnlyAsLastResort() {
		assertEquals("vpn1", choose("vpn1", "vpn2"));
	}

	@Test
	void noCandidates() {
		assertNull(choose());
	}

}
