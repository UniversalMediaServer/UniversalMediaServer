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
package net.pms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class MessagesTest {
	private static final String BUNDLE = "resources.i18n.messages";

	@Test
	void defaultAndNotesAreSharedByDesktopAndWeb() {
		String key = "DisablesAutomaticDetection";
		String notes = "Disables automatic detection";
		String tooltip = "<html><strong>Default:</strong> Disabled<br><strong>Notes:</strong> " + notes + "</html>";
		assertEquals(notes, ResourceBundle.getBundle(BUNDLE, Locale.ROOT).getString(key));
		assertEquals(tooltip, Messages.getRootString(key));
		assertEquals(tooltip, Messages.getStringsAsJsonObject(Locale.US).get(key).getAsString());
	}

	@Test
	void existingHtmlTranslationsAreNotWrappedTwice() {
		String key = "DisablesAutomaticDetection";
		String translation = ResourceBundle.getBundle(BUNDLE, Locale.FRENCH).getString(key);
		String tooltip = Messages.getString(key, Locale.FRENCH);
		assertTrue(tooltip.contains(translation));
		assertEquals(0, tooltip.lastIndexOf("<html>"));
		assertEquals(tooltip, Messages.getStringsAsJsonObject(Locale.FRENCH).get(key).getAsString());
	}
}
