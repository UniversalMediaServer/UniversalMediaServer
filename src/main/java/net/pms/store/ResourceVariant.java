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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.pms.encoders.EncodingFormat;

/**
 * Output representations advertised by the neutral catalog, independent of a playback device.
 */
public enum ResourceVariant {
	ORIGINAL("original", null, null, null, null, null, null),
	MP3("mp3", "audio/mpeg", "mp3", "libmp3lame", null, "mp3", EncodingFormat.AUDIO.get("MP3")),
	WAV("wav", "audio/wav", "wav", "pcm_s16le", null, "wav", EncodingFormat.AUDIO.get("WAV")),
	LPCM("lpcm", "audio/L16;rate=48000;channels=2", "pcm", "pcm_s16be", null, "s16be", EncodingFormat.AUDIO.get("LPCM")),
	H264_AAC_TS("h264-aac-ts", "video/mp2t", "ts", "aac", "libx264", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H264-AAC")),
	H264_AC3_TS("h264-ac3-ts", "video/mp2t", "ts", "ac3", "libx264", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H264-AC3")),
	MPEG2_AC3_PS("mpeg2-ac3-ps", "video/mpeg", "mpg", "ac3", "mpeg2video", "mpeg", EncodingFormat.VIDEO.get("MPEGPS-MPEG2-AC3")),
	AUTO("auto", "*", null, null, null, null, null);

	private final String id;
	private final String mimeType;
	private final String extension;
	private final String audioEncoder;
	private final String videoEncoder;
	private final String muxer;
	private final EncodingFormat encodingFormat;

	ResourceVariant(String id, String mimeType, String extension, String audioEncoder, String videoEncoder,
		String muxer, EncodingFormat encodingFormat) {
		this.id = id;
		this.mimeType = mimeType;
		this.extension = extension;
		this.audioEncoder = audioEncoder;
		this.videoEncoder = videoEncoder;
		this.muxer = muxer;
		this.encodingFormat = encodingFormat;
	}

	public String getId() {
		return id;
	}

	public String getMimeType() {
		return mimeType;
	}

	public String getExtension() {
		return extension;
	}

	public String getAudioEncoder() {
		return audioEncoder;
	}

	public String getVideoEncoder() {
		return videoEncoder;
	}

	public String getMuxer() {
		return muxer;
	}

	public EncodingFormat getEncodingFormat() {
		return encodingFormat;
	}

	public boolean isConverted() {
		return encodingFormat != null;
	}

	public boolean isVideo() {
		return videoEncoder != null;
	}

	public static ResourceVariant fromId(String id) {
		return Arrays.stream(values()).filter(variant -> variant.id.equals(id)).findFirst().orElse(null);
	}

	/**
	 * Fixed encoders and muxer; renderer overrides must never change this representation.
	 */
	public List<String> getOutputOptions() {
		if (!isConverted()) {
			return List.of();
		}
		List<String> options = new ArrayList<>();
		if (isVideo()) {
			options.addAll(List.of("-map", "0:v:0", "-map", "0:a:0?", "-c:v", videoEncoder,
				"-vf", "scale=w='min(1280,iw)':h='min(720,ih)':force_original_aspect_ratio=decrease:force_divisible_by=2",
				"-pix_fmt", "yuv420p"));
			if ("libx264".equals(videoEncoder)) {
				options.addAll(List.of("-preset", "veryfast", "-crf", "20"));
			} else {
				options.addAll(List.of("-b:v", "4000k", "-maxrate", "8000k", "-bufsize", "4000k"));
			}
		} else {
			options.addAll(List.of("-map", "0:a:0", "-vn"));
		}
		options.addAll(List.of("-sn", "-dn", "-c:a", audioEncoder, "-ar", "48000", "-ac", "2"));
		if (this == MP3) {
			options.addAll(List.of("-b:a", "320k"));
		} else if (isVideo()) {
			options.addAll(List.of("-b:a", "192k"));
		}
		options.addAll(List.of("-f", muxer, "pipe:1"));
		return List.copyOf(options);
	}
}
