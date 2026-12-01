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
import java.util.Objects;
import net.pms.encoders.EncodingFormat;

/**
 * Output representations advertised by the neutral catalog, independent of a playback device.
 */
public enum ResourceVariant {
	ORIGINAL("original", null, null, null, null, null, null),
	MP3("mp3", "audio/mpeg", "mp3", "libmp3lame", null, "mp3", EncodingFormat.AUDIO.get("MP3")),
	WAV("wav", "audio/wav", "wav", "pcm_s16le", null, "wav", EncodingFormat.AUDIO.get("WAV")),
	LPCM("lpcm", "audio/L16;rate=48000;channels=2", "pcm", "pcm_s16be", null, "s16be", EncodingFormat.AUDIO.get("LPCM")),
	OGG("ogg", "audio/ogg", "ogg", "libvorbis", null, "ogg", EncodingFormat.AUDIO.get("OGG")),
	FLAC("flac", "audio/flac", "flac", "flac", null, "flac", EncodingFormat.AUDIO.get("FLAC")),
	H264_AAC_TS("h264-aac-ts", "video/mp2t", "ts", "aac", "libx264", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H264-AAC")),
	H264_AC3_TS("h264-ac3-ts", "video/mp2t", "ts", "ac3", "libx264", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H264-AC3")),
	MPEG2_AC3_PS("mpeg2-ac3-ps", "video/mpeg", "mpg", "ac3", "mpeg2video", "mpeg", EncodingFormat.VIDEO.get("MPEGPS-MPEG2-AC3")),
	H264_AAC_MP4("h264-aac-mp4", "video/mp4", "mp4", "aac", "libx264", "mp4", EncodingFormat.VIDEO.get("MP4-H264-AAC")),
	H265_AC3_MP4("h265-ac3-mp4", "video/mp4", "mp4", "ac3", "libx265", "mp4", EncodingFormat.VIDEO.get("MP4-H265-AC3")),
	H265_AAC_TS("h265-aac-ts", "video/mp2t", "ts", "aac", "libx265", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H265-AAC")),
	H265_AC3_TS("h265-ac3-ts", "video/mp2t", "ts", "ac3", "libx265", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-H265-AC3")),
	MPEG2_AC3_TS("mpeg2-ac3-ts", "video/mp2t", "ts", "ac3", "mpeg2video", "mpegts", EncodingFormat.VIDEO.get("MPEGTS-MPEG2-AC3")),
	WMV("wmv", "video/x-ms-wmv", "wmv", "wmav2", "wmv2", "asf", EncodingFormat.VIDEO.get("WMV")),
	H264_AAC_HLS("hls-h264-aac", "application/vnd.apple.mpegurl", "m3u8", "aac", "libx264", "mpegts",
		EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AAC")),
	H264_AC3_HLS("hls-h264-ac3", "application/vnd.apple.mpegurl", "m3u8", "ac3", "libx264", "mpegts",
		EncodingFormat.VIDEO.get("HLS-MPEGTS-H264-AC3")),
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

	public boolean isHls() {
		return encodingFormat != null && encodingFormat.isTranscodeToHLS();
	}

	/**
	 * Match the actual output, including its container. HLS names are not unique in EncodingFormat.
	 */
	public static ResourceVariant fromEncodingFormat(EncodingFormat format) {
		if (format == null) {
			return null;
		}
		return Arrays.stream(values()).filter(variant -> variant.encodingFormat != null &&
			Objects.equals(variant.encodingFormat.getTranscodingContainer(), format.getTranscodingContainer()) &&
			Objects.equals(variant.encodingFormat.getTranscodingVideoCodec(), format.getTranscodingVideoCodec()) &&
			Objects.equals(variant.encodingFormat.getTranscodingAudioCodec(), format.getTranscodingAudioCodec()))
			.findFirst().orElse(null);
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
			} else if ("libx265".equals(videoEncoder)) {
				options.addAll(List.of("-preset", "veryfast", "-crf", "24"));
			} else {
				options.addAll(List.of("-b:v", "4000k", "-maxrate", "8000k", "-bufsize", "4000k"));
			}
		} else {
			options.addAll(List.of("-map", "0:a:0", "-vn"));
		}
		options.addAll(List.of("-sn", "-dn", "-c:a", audioEncoder));
		if (this == FLAC) {
			// Preserve the source sample rate and channels for a lossless audio representation.
			options.addAll(List.of("-compression_level", "5"));
		} else {
			options.addAll(List.of("-ar", "48000", "-ac", "2"));
		}
		if (this == MP3) {
			options.addAll(List.of("-b:a", "320k"));
		} else if (this == OGG) {
			options.addAll(List.of("-q:a", "5"));
		} else if (isVideo()) {
			options.addAll(List.of("-b:a", "192k"));
		}
		if ("mp4".equals(muxer)) {
			// stdout is not seekable, so MP4 must contain streamable fragments.
			String initialization = encodingFormat.isTranscodeToAC3() ? "delay_moov" : "empty_moov";
			options.addAll(List.of("-movflags", "+frag_keyframe+" + initialization + "+default_base_moof"));
			if ("libx265".equals(videoEncoder)) {
				options.addAll(List.of("-tag:v", "hvc1"));
			}
		}
		options.addAll(List.of("-f", muxer, "pipe:1"));
		return List.copyOf(options);
	}
}
