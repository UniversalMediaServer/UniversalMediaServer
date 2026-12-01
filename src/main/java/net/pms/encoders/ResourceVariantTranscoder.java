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

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.pms.io.OutputParams;
import net.pms.io.ProcessWrapperImpl;
import net.pms.io.SimpleProcessWrapper;
import net.pms.store.ResourceVariant;
import net.pms.store.StoreItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Executes a fixed representation without renderer-specific codec or muxer overrides.
 */
public final class ResourceVariantTranscoder {

	private static final Logger LOGGER = LoggerFactory.getLogger(ResourceVariantTranscoder.class);
	private static final ConcurrentHashMap<Executable, Capabilities> CAPABILITIES = new ConcurrentHashMap<>();

	private record Capabilities(Set<String> encoders, Set<String> muxers) {
	}

	private record Executable(String path, long modified, long size) {
	}

	private ResourceVariantTranscoder() {
	}

	public static boolean supports(Engine engine, ResourceVariant variant) {
		if (variant == null || !variant.isConverted() || engine == null ||
			!engine.isAvailable() || !engine.isEnabled() || engine.getExecutable() == null) {
			return false;
		}
		try {
			Path path = Path.of(engine.getExecutable());
			Executable executable = new Executable(path.toString(), Files.getLastModifiedTime(path).toMillis(), Files.size(path));
			Capabilities capabilities = CAPABILITIES.computeIfAbsent(executable, ResourceVariantTranscoder::readCapabilities);
			return capabilities.muxers().contains(variant.getMuxer()) && capabilities.encoders().contains(variant.getAudioEncoder()) &&
				(!variant.isVideo() || capabilities.encoders().contains(variant.getVideoEncoder()));
		} catch (IOException e) {
			LOGGER.debug("Cannot inspect FFmpeg encoders: {}", e.getMessage());
			return false;
		}
	}

	private static Capabilities readCapabilities(Executable executable) {
		return new Capabilities(readFormats(executable, "-encoders", "[VAS][A-Z.]{5}"), readFormats(executable, "-muxers", "E"));
	}

	private static Set<String> readFormats(Executable executable, String option, String flags) {
		try {
			var result = SimpleProcessWrapper.runProcessListOutput(5000, 1000, executable.path(), "-hide_banner", option);
			if (result.getExitCode() == 0) {
				Set<String> encoders = new HashSet<>();
				for (String line : result.getOutput()) {
					String[] fields = line.trim().split("\\s+", 3);
					if (fields.length > 1 && fields[0].matches(flags) && !"=".equals(fields[1])) {
						encoders.add(fields[1]);
					}
				}
				return Set.copyOf(encoders);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		return Set.of();
	}

	public static List<String> command(String executable, StoreItem source, ResourceVariant variant) {
		return command(executable, source, variant, null);
	}

	public static List<String> command(String executable, StoreItem source, ResourceVariant variant, ResourceVariantHls.Segment segment) {
		List<String> command = new ArrayList<>(List.of(executable, "-nostdin", "-hide_banner", "-loglevel", "warning"));
		if (segment != null) {
			command.addAll(List.of("-ss", Double.toString(segment.start())));
		}
		command.addAll(List.of("-i", source.getFileName()));
		if (segment != null) {
			command.addAll(List.of("-t", Double.toString(segment.duration())));
		}
		command.addAll(variant.getOutputOptions());
		return List.copyOf(command);
	}

	public static InputStream open(StoreItem item, Engine engine, ResourceVariant variant) throws IOException {
		return open(item, engine, variant, null);
	}

	public static InputStream open(StoreItem item, Engine engine, ResourceVariant variant, ResourceVariantHls.Segment segment) throws IOException {
		OutputParams params = new OutputParams(item.getDefaultRenderer().getUmsConfiguration());
		params.setMediaRenderer(item.getDefaultRenderer());
		params.setWaitBeforeStart(0);
		params.setMinBufferSize(0);
		params.setMaxBufferSize(16);
		ProcessWrapperImpl process = new ProcessWrapperImpl(command(engine.getExecutable(), item, variant, segment).toArray(String[]::new), params);
		process.runInNewThread();
		try {
			InputStream input = null;
			for (int attempt = 0; attempt < 50 && input == null; attempt++) {
				input = process.getInputStream(0);
				if (input == null) {
					Thread.sleep(100);
				}
			}
			if (input == null) {
				throw new IOException("FFmpeg did not start the requested representation");
			}
			PushbackInputStream ready = new PushbackInputStream(input);
			int firstByte = ready.read();
			if (firstByte < 0) {
				ready.close();
				throw new IOException("FFmpeg produced no data for the requested representation");
			}
			ready.unread(firstByte);
			return new FilterInputStream(ready) {
				@Override
				public void close() throws IOException {
					try {
						super.close();
					} finally {
						process.stopProcess();
					}
				}
			};
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			process.stopProcess();
			throw new IOException("Interrupted while starting the representation", e);
		} catch (IOException | RuntimeException e) {
			process.stopProcess();
			throw e;
		}
	}
}
