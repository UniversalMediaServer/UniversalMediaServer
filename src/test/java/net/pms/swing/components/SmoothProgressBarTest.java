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
package net.pms.swing.components;

import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class SmoothProgressBarTest {

	private static final Duration TIMEOUT = Duration.ofSeconds(5);

	@Test
	public void testSetValueWithinRange() {
		SmoothProgressBar progressBar = new SmoothProgressBar(0, 100);
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(40));
		assertEquals(40, progressBar.getValue());
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(25));
		assertEquals(25, progressBar.getValue());
	}

	@Test
	public void testSetValueAboveMaximum() {
		SmoothProgressBar progressBar = new SmoothProgressBar(0, 100);
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(100_000));
		assertEquals(100, progressBar.getValue());
		progressBar.setValue(90);
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(Integer.MAX_VALUE));
		assertEquals(100, progressBar.getValue());
	}

	@Test
	public void testSetValueBelowMinimum() {
		SmoothProgressBar progressBar = new SmoothProgressBar(0, 100);
		progressBar.setValue(20);
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(-100_000));
		assertEquals(0, progressBar.getValue());
		progressBar.setValue(10);
		assertTimeoutPreemptively(TIMEOUT, () -> progressBar.setValue(Integer.MIN_VALUE));
		assertEquals(0, progressBar.getValue());
	}
}
