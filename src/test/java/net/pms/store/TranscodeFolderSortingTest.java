package net.pms.store;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.util.List;
import net.pms.PMS;
import net.pms.configuration.UmsConfiguration;
import net.pms.renderers.Renderer;
import net.pms.store.container.FileTranscodeVirtualFolder;
import net.pms.store.container.TranscodeVirtualFolder;
import net.pms.store.item.RealFile;
import org.junit.jupiter.api.Test;

class TranscodeFolderSortingTest {

	@Test
	void firstBrowseSortsByTitle() throws Exception {
		assertEquals(List.of("Episode 1", "Episode 10", "Episode 2"), browse(0));
	}

	@Test
	void firstBrowseSortsNumbersNaturally() throws Exception {
		assertEquals(List.of("Episode 1", "Episode 2", "Episode 10"), browse(4));
	}

	@Test
	void firstBrowsePreservesInsertionOrderWhenSortingIsDisabled() throws Exception {
		assertEquals(List.of("Episode 10", "Episode 2", "Episode 1"), browse(6));
	}

	private static List<String> browse(int method) throws Exception {
		UmsConfiguration previous = PMS.getConfiguration();
		try {
			UmsConfiguration config = new UmsConfiguration(false);
			config.setSortMethod(method);
			config.setHideExtensions(true);
			PMS.setConfiguration(config);
			Renderer renderer = new Renderer((String) null);
			TranscodeVirtualFolder folder = new TranscodeVirtualFolder(renderer, config);
			folder.setChildrenSorted(true);
			for (String name : List.of("Episode 10", "Episode 2", "Episode 1")) {
				RealFile file = new RealFile(renderer, new File(name + ".mkv"));
				folder.addChildInternal(new FileTranscodeVirtualFolder(renderer, file));
			}

			folder.discoverChildren();

			return folder.getChildren().stream().map(StoreResource::getName).toList();
		} finally {
			PMS.setConfiguration(previous);
		}
	}
}
