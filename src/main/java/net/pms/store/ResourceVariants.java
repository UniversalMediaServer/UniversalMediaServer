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
package net.pms.store;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import net.pms.configuration.RendererConfiguration;
import net.pms.configuration.RendererConfigurations;
import net.pms.dlna.protocolinfo.DLNAOrgConversionIndicator;
import net.pms.encoders.EncodingFormat;
import net.pms.encoders.Engine;
import net.pms.encoders.EngineFactory;
import net.pms.encoders.EngineId;
import net.pms.encoders.ResourceVariantHls;
import net.pms.encoders.ResourceVariantTranscoder;
import net.pms.encoders.StandardEngineId;
import net.pms.media.MediaInfo;
import net.pms.media.audio.MediaAudio;
import net.pms.network.mediaserver.jupnp.support.contentdirectory.result.namespace.didl_lite.Res;
import net.pms.renderers.ConnectedRenderers;
import net.pms.renderers.Renderer;
import net.pms.renderers.devices.ControlPoint;
import net.pms.store.item.RealFile;
import net.pms.store.item.ResourceVariantItem;
import net.pms.store.item.WebStream;
import net.pms.util.UMSUtils;
import org.apache.commons.lang3.StringUtils;
import org.jupnp.support.model.Protocol;
import org.jupnp.support.model.ProtocolInfo;

/**
 * Shared catalog representations. No playback decision is stored on the shared source item.
 */
public final class ResourceVariants {

	public static final String PATH_PREFIX = "variant/";

	private ResourceVariants() {
	}

	public static boolean isVariantPath(String path) {
		return path != null && (path.equals("variant") || path.startsWith(PATH_PREFIX));
	}

	public static ResourceVariant fromPath(String path) {
		if (!isVariantPath(path)) {
			return null;
		}
		String[] parts = path.split("/", 3);
		return parts.length == 3 && !parts[2].isEmpty() ? ResourceVariant.fromId(parts[1]) : null;
	}

	private static boolean supportedSource(StoreItem item) {
		return (item instanceof RealFile || item instanceof WebStream) && item.getFormat() != null &&
			(item.getFormat().isAudio() || item.getFormat().isVideo()) && !item.isInsideTranscodeFolder() &&
			!UMSUtils.isYouTubeURL(item.getSystemName());
	}

	public static boolean appliesTo(StoreItem item) {
		return item.getDefaultRenderer() instanceof ControlPoint && supportedSource(item);
	}

	public static List<ResourceVariant> available(StoreItem item) {
		List<ResourceVariant> variants = new ArrayList<>();
		variants.add(ResourceVariant.ORIGINAL);
		MediaInfo media = item.getMediaInfo();
		if (media != null && media.isMediaParsed() && !item.getDefaultRenderer().getUmsConfiguration().isDisableTranscoding()) {
			Engine engine = engineFor(item);
			if (engine != null) {
				List<RendererConfiguration> profiles = RendererConfigurations.getEnabledRenderersConfigurations();
				if (RendererConfigurations.getDefaultConf() != null) {
					profiles.add(RendererConfigurations.getDefaultConf());
				}
				profiles.addAll(ConnectedRenderers.getConnectedRenderers());
				for (ResourceVariant variant : requestedVariants(profiles)) {
					if (variant.isVideo() == media.isVideo() && (media.isVideo() || media.isAudio()) &&
						(!variant.isHls() || ResourceVariantHls.supports(item)) && ResourceVariantTranscoder.supports(engine, variant)) {
						variants.add(variant);
					}
				}
			}
		}
		return List.copyOf(variants);
	}

	/**
	 * Profiles contribute output descriptions, never a playback renderer or its mutable settings.
	 */
	static EnumSet<ResourceVariant> requestedVariants(Collection<? extends RendererConfiguration> profiles) {
		EnumSet<ResourceVariant> variants = EnumSet.of(ResourceVariant.MP3, ResourceVariant.WAV, ResourceVariant.LPCM,
			ResourceVariant.OGG, ResourceVariant.FLAC,
			ResourceVariant.H264_AAC_TS, ResourceVariant.H264_AC3_TS, ResourceVariant.MPEG2_AC3_PS);
		for (RendererConfiguration profile : profiles) {
			for (EncodingFormat format : profile.getTranscodingFormats()) {
				ResourceVariant variant = ResourceVariant.fromEncodingFormat(format);
				if (variant != null) {
					variants.add(variant);
				}
			}
		}
		return variants;
	}

	private static Engine engineFor(StoreItem source) {
		boolean video = source.getMediaInfo() != null && source.getMediaInfo().isVideo();
		EngineId engineId = StandardEngineId.FFMPEG_AUDIO;
		if (video) {
			engineId = source instanceof WebStream ? StandardEngineId.FFMPEG_WEB_VIDEO : StandardEngineId.FFMPEG_VIDEO;
		}
		Engine engine = EngineFactory.getActiveEngine(engineId);
		return engine != null && engine.isCompatible(source) ? engine : null;
	}

	public static String sourceMimeType(StoreItem source) {
		String mime = source.getMediaInfo() != null ? source.getMediaInfo().getMimeType() : null;
		if (StringUtils.isBlank(mime) && source.getFormat() != null) {
			mime = source.getFormat().mimeType();
		}
		return StringUtils.isBlank(mime) || mime.contains("/transcode") ? "application/octet-stream" : mime;
	}

	public static String url(StoreItem source, ResourceVariant variant) {
		String extension = variant.getExtension() == null ? "" : "." + variant.getExtension();
		return source.getMediaURL(PATH_PREFIX + variant.getId() + "/") + extension;
	}

	static ProtocolInfo protocolInfo(StoreItem source, ResourceVariant variant) {
		String mime = variant == ResourceVariant.ORIGINAL ? sourceMimeType(source) : variant.getMimeType();
		var conversion = DLNAOrgConversionIndicator.FACTORY.getConversionIndicator(variant.isConverted());
		String additionalInfo = conversion.getNameString() + "=" + conversion.getValue();
		return new ProtocolInfo(Protocol.HTTP_GET, ProtocolInfo.WILDCARD, mime, additionalInfo);
	}

	public static List<Res> resources(StoreItem source) {
		List<Res> result = new ArrayList<>();
		MediaInfo media = source.getMediaInfo();
		for (ResourceVariant variant : available(source)) {
			Res res = new Res(URI.create(url(source, variant)));
			res.setProtocolInfo(protocolInfo(source, variant));
			if (!source.isUnboundedLiveStream() && media != null && media.getDurationInSeconds() > 0) {
				res.setDuration(media.getDurationString());
			}
			if (variant == ResourceVariant.ORIGINAL) {
				long length = source.lengthForBrowse();
				if (!source.isUnboundedLiveStream() && length >= 0 && length != StoreResource.TRANS_SIZE) {
					res.setSize(length);
				}
			} else if (variant.isConverted() && (!variant.isVideo() || media != null && media.hasAudio())) {
				if (variant == ResourceVariant.FLAC) {
					MediaAudio audio = media != null ? media.getDefaultAudioTrack() : null;
					if (audio != null && audio.getSampleRate() > 0) {
						res.setSampleFrequency(audio.getSampleRate());
					}
					if (audio != null && audio.getNumberOfChannels() > 0) {
						res.setNrAudioChannels(audio.getNumberOfChannels());
					}
				} else {
					res.setSampleFrequency(48000);
					res.setNrAudioChannels(2);
				}
			}
			result.add(res);
		}
		return result;
	}

	public static ResourceVariantItem bind(StoreItem source, Renderer target, ResourceVariant variant) throws IOException {
		if (!supportedSource(source) || variant == null) {
			throw new IllegalArgumentException("Not a fixed source representation");
		}
		Engine engine = null;
		if (variant.isConverted()) {
			source.syncResolve();
			engine = engineFor(source);
			if (!available(source).contains(variant) || !ResourceVariantTranscoder.supports(engine, variant)) {
				throw new IOException("The requested representation is unavailable");
			}
		}
		return new ResourceVariantItem(source, target, variant, engine);
	}
}
