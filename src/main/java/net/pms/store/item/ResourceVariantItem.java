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
package net.pms.store.item;

import java.io.IOException;
import java.io.InputStream;
import net.pms.encoders.Engine;
import net.pms.encoders.HlsHelper;
import net.pms.encoders.ResourceVariantHls;
import net.pms.encoders.ResourceVariantTranscoder;
import net.pms.encoders.TranscodingSettings;
import net.pms.io.SizeLimitInputStream;
import net.pms.media.MediaInfo;
import net.pms.renderers.Renderer;
import net.pms.store.IcyMetadataSource;
import net.pms.store.ResourceVariant;
import net.pms.store.ResourceVariants;
import net.pms.store.StoreItem;
import net.pms.util.ByteRange;
import net.pms.util.Range;

/**
 * Request-local playback state for a fixed variant; the catalog source is never
 * reconfigured.
 */
public final class ResourceVariantItem extends StoreItem implements IcyMetadataSource {

	private final StoreItem source;
	private final ResourceVariant variant;
	private final Engine engine;
	private final String mimeType;

	public ResourceVariantItem(StoreItem source, Renderer target, ResourceVariant variant, Engine engine) throws IOException {
		super(target, source.getType());
		this.source = source;
		this.variant = variant;
		this.engine = engine;
		mimeType = variant == ResourceVariant.ORIGINAL ? ResourceVariants.sourceMimeType(source) : variant.getMimeType();
		setId(source.getId());
		setParent(source.getParent());
		setFormat(source.getFormat());
		try {
			setMediaInfo(source.getMediaInfo() == null ? new MediaInfo() : source.getMediaInfo().clone());
		} catch (CloneNotSupportedException e) {
			throw new IOException("Cannot copy source metadata", e);
		}
		if (variant.isConverted()) {
			setTranscodingSettings(new TranscodingSettings(engine, variant.getEncodingFormat()));
		}
	}

	public ResourceVariant getVariant() {
		return variant;
	}

	@Override
	public String getName() {
		return source.getName();
	}

	@Override
	public String getSystemName() {
		return source.getSystemName();
	}

	@Override
	public long length() {
		return variant.isConverted() ? TRANS_SIZE : source.length();
	}

	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public String getMimeType() {
		return mimeType;
	}

	@Override
	public String getRendererMimeType() {
		return mimeType;
	}

	@Override
	public boolean isUnboundedLiveStream() {
		return source.isUnboundedLiveStream();
	}

	@Override
	public boolean isAudioBroadcast() {
		return source.isAudioBroadcast();
	}

	@Override
	public String getMediaURL() {
		return ResourceVariants.url(source, variant);
	}

	@Override
	public TranscodingSettings resolveTranscodingSettings() {
		return getTranscodingSettings();
	}

	@Override
	public InputStream getInputStream() throws IOException {
		if (variant.isHls()) {
			throw new IOException("HLS must be requested as a playlist or segment");
		}
		return variant.isConverted() ? ResourceVariantTranscoder.open(this, engine, variant) : source.getInputStream();
	}

	public InputStream getHlsSegmentInputStream(ResourceVariantHls.Segment segment) throws IOException {
		if (!variant.isHls() || segment == null) {
			throw new IOException("Not a fixed HLS segment");
		}
		return ResourceVariantTranscoder.open(this, engine, variant, segment);
	}

	@Override
	public InputStream getInputStream(Range range, HlsHelper.HlsConfiguration hlsConfiguration) throws IOException {
		if (variant.isConverted()) {
			return getInputStream();
		}
		InputStream input = getInputStream();
		if (input != null && range instanceof ByteRange bytes) {
			try {
				input.skipNBytes(bytes.getStartOrZero());
				return bytes.isEndLimitAvailable() ?
					new SizeLimitInputStream(input, bytes.getEnd() - bytes.getStartOrZero() + 1) : input;
			} catch (IOException e) {
				input.close();
				throw e;
			}
		}
		return input;
	}

	@Override
	public boolean isIcyMetadataEnabled() {
		return variant == ResourceVariant.ORIGINAL && source instanceof IcyMetadataSource icy && icy.isIcyMetadataEnabled();
	}

	@Override
	public int getIcyMetaInt() {
		return source instanceof IcyMetadataSource icy ? icy.getIcyMetaInt() : DEFAULT_ICY_METAINT;
	}

	@Override
	public InputStream getIcyInputStream(int metaInt) {
		return isIcyMetadataEnabled() && source instanceof IcyMetadataSource icy ? icy.getIcyInputStream(metaInt) : null;
	}
}
