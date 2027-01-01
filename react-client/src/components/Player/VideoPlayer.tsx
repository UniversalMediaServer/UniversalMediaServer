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
import { useEffect, useEffectEvent, useMemo, useRef, useState } from 'react'
import { IconDownload, IconPlayerSkipBack, IconPlayerSkipForward } from '@tabler/icons-react'
import { CompatVideoSkin, Video, VideoPlayer as VideoJsPlayer } from '@videojs/react/video'
import { HlsJsVideo, type HlsJsAdapter } from '@videojs/react/media/hlsjs-video'
import '@videojs/react/video/compat-skin.css'

import { VideoMedia, VideoPlayerOption } from '../../services/player-service'
import { playerApiUrl } from '../../utils'
import { isHlsMimeType, seekWebPlayer } from '../../utils/web-player'
import './web-player.css'

const ChapterMenu = ({ player }: { player: HTMLVideoElement }) => {
  const [chapters, setChapters] = useState<{ start: number, label: string }[]>([])
  const [active, setActive] = useState('')

  useEffect(() => {
    const element = player.querySelector<HTMLTrackElement>('track[kind="chapters"]')
    if (!element) return
    const track = element.track
    if (track.mode === 'disabled') track.mode = 'hidden'

    const update = () => {
      setChapters(Array.from(track.cues || [], cue => ({
        start: cue.startTime,
        label: cue instanceof VTTCue ? cue.text : String(cue.startTime),
      })))
      const current = Array.from(track.activeCues || [])[0]
      setActive(current ? String(current.startTime) : '')
    }
    element.addEventListener('load', update)
    track.addEventListener('cuechange', update)
    update()
    return () => {
      element.removeEventListener('load', update)
      track.removeEventListener('cuechange', update)
    }
  }, [player])

  if (!chapters.length) return null
  return (
    <select
      aria-label="Chapters"
      value={active}
      onChange={(event) => {
        if (event.currentTarget.value !== '') player.currentTime = Number(event.currentTarget.value)
      }}
    >
      <option value="" disabled>Chapters</option>
      {chapters.map((chapter, i) => <option key={i} value={chapter.start}>{chapter.label}</option>)}
    </select>
  )
}

const MediaPlayer = ({ media, uuid, askPlayId, sendJsonMessage }: VideoPlayerOption) => {
  const videoMedia = media.mediaType === 'video' ? media as VideoMedia : undefined
  const source = playerApiUrl + 'media/' + uuid + '/' + media.id
  const poster = playerApiUrl + 'thumbnail/' + uuid + '/' + media.id
  const isHls = isHlsMimeType(media.mime)
  // UMS HLS endpoints do not end in .m3u8; specify the MIME type for the adapter.
  const hlsSource = useMemo(() => ({ src: source, type: 'application/vnd.apple.mpegurl' }), [source])
  const { next, prev } = media.surroundMedias
  const [player, setPlayer] = useState<HTMLVideoElement | null>(null)
  const [hlsAdapter, setHlsAdapter] = useState<HlsJsAdapter | null>(null)
  const [live, setLive] = useState(false)
  const status = useRef<Record<string, string>>({ uuid, id: media.id })
  const resumed = useRef(false)
  const sendStatus = useEffectEvent((values: Record<string, string>) => {
    if (Object.entries(values).every(([key, value]) => status.current[key] === value)) return
    status.current = { ...status.current, ...values }
    sendJsonMessage({ action: 'player_status', data: status.current })
  })
  const onEnded = useEffectEvent(() => {
    sendStatus({ playback: 'STOPPED' })
    if (media.autoContinue && next) askPlayId(next.id)
  })
  const resume = useEffectEvent((element: HTMLVideoElement) => {
    const position = videoMedia?.resumePosition
    if (resumed.current || !position || position < 0 || !Number.isFinite(position)) return
    const ranges = element.seekable
    if (ranges.length) {
      // HLS may expose its seekable window only after loading the manifest.
      if (position < ranges.start(0) || position > ranges.end(ranges.length - 1)) return
    }
    else if (!Number.isFinite(element.duration) || position >= element.duration) return
    try {
      element.currentTime = position
      resumed.current = true
    }
    catch {
      // Retry at canplay if the source cannot yet seek.
    }
  })

  useEffect(() => {
    if (!player) return
    const playing = () => sendStatus({ playback: 'PLAYING' })
    const paused = () => {
      if (!player.ended && !player.error && status.current.playback !== 'STOPPED') sendStatus({ playback: 'PAUSED' })
    }
    const stopped = () => sendStatus({ playback: 'STOPPED' })
    const position = () => sendStatus({ position: (player.currentTime || 0).toFixed(0) })
    const volume = () => sendStatus({ mute: player.muted ? '1' : '0', volume: (player.volume * 100).toFixed(0) })
    const resumePlayback = () => resume(player)
    const ended = () => onEnded()
    const listeners = {
      play: playing,
      playing,
      pause: paused,
      abort: stopped,
      error: stopped,
      ended,
      timeupdate: position,
      volumechange: volume,
      loadedmetadata: resumePlayback,
      canplay: resumePlayback,
    }
    for (const [event, listener] of Object.entries(listeners)) player.addEventListener(event, listener)
    window.addEventListener('beforeunload', stopped)
    volume()
    if (player.readyState >= HTMLMediaElement.HAVE_METADATA) resumePlayback()
    return () => {
      for (const [event, listener] of Object.entries(listeners)) player.removeEventListener(event, listener)
      window.removeEventListener('beforeunload', stopped)
      stopped()
    }
  }, [player])

  useEffect(() => {
    if (!hlsAdapter) {
      setLive(false)
      return
    }
    // Engine failures can be reported by the adapter instead of the video element.
    const stopped = () => sendStatus({ playback: 'STOPPED' })
    const updateStreamType = () => setLive(hlsAdapter.streamType === 'live')
    hlsAdapter.addEventListener('error', stopped)
    hlsAdapter.addEventListener('streamtypechange', updateStreamType)
    if (hlsAdapter.error) stopped()
    updateStreamType()
    return () => {
      hlsAdapter.removeEventListener('error', stopped)
      hlsAdapter.removeEventListener('streamtypechange', updateStreamType)
    }
  }, [hlsAdapter])

  const subtitleStyle = videoMedia?.subtitleStyle
  useEffect(() => {
    if (!player || !subtitleStyle) return
    const resize = () => {
      let height = player.clientHeight
      // Size captions relative to the visible video rather than the letterbox.
      if (player.videoWidth && player.videoHeight) {
        height = Math.min(height, player.clientWidth * player.videoHeight / player.videoWidth)
      }
      player.style.setProperty('--ums-subtitle-size', (height * subtitleStyle.fontHeightPercent / 100) + 'px')
    }
    player.style.setProperty('--ums-subtitle-color', subtitleStyle.color)
    player.style.setProperty('--ums-subtitle-font', subtitleStyle.fontFamily ? JSON.stringify(subtitleStyle.fontFamily) : 'sans-serif')
    const observer = new ResizeObserver(resize)
    observer.observe(player)
    player.addEventListener('loadedmetadata', resize)
    player.addEventListener('resize', resize)
    resize()
    return () => {
      observer.disconnect()
      player.removeEventListener('loadedmetadata', resize)
      player.removeEventListener('resize', resize)
      for (const property of ['--ums-subtitle-size', '--ums-subtitle-color', '--ums-subtitle-font']) {
        player.style.removeProperty(property)
      }
    }
  }, [player, subtitleStyle])

  const mediaProps = {
    id: 'player',
    ref: setPlayer,
    className: subtitleStyle ? 'ums-styled-subtitles' : undefined,
    src: source,
    playsInline: true,
    preload: 'metadata' as const,
  }
  const tracks = (
    <>
      {videoMedia?.externalSubtitles?.map(track => (
        <track key={track.id} kind="subtitles" src={source + '/subtitles/' + track.id + '.vtt'} srcLang={track.language} label={track.label} default={track.default} />
      ))}
      {videoMedia?.isVideoWithChapters && <track kind="chapters" src={source + '/chapters.vtt'} default />}
    </>
  )

  return (
    <div
      id="videodiv"
      onKeyDownCapture={(event) => {
        if (!player || !['ArrowLeft', 'ArrowRight'].includes(event.key) || event.altKey || event.ctrlKey || event.metaKey || event.shiftKey) return
        if (event.target instanceof Element && event.target.closest('button, a, input, select, textarea, [role="slider"], [role="menuitem"], [contenteditable="true"]')) return
        event.preventDefault()
        event.stopPropagation()
        seekWebPlayer(player, event.key === 'ArrowLeft' ? -15 : 15)
      }}
    >
      <VideoJsPlayer poster={poster}>
        <CompatVideoSkin className="ums-video-skin">
          {isHls
            ? <HlsJsVideo {...mediaProps} source={hlsSource} mediaRef={setHlsAdapter}>{tracks}</HlsJsVideo>
            : <Video {...mediaProps}>{tracks}</Video>}
          {media.mediaType === 'audio' && <img className="ums-audio-poster" src={poster} alt="" />}
          <div className="ums-player-actions">
            {live && player && (
              <button
                type="button"
                aria-label="Go live"
                onClick={() => {
                  if (hlsAdapter && Number.isFinite(hlsAdapter.liveEdgeStart)) {
                    player.currentTime = hlsAdapter.liveEdgeStart
                  }
                  else if (player.seekable.length) {
                    player.currentTime = player.seekable.end(player.seekable.length - 1)
                  }
                }}
              >
                Live
              </button>
            )}
            {prev && (
              <button type="button" aria-label={prev.name} title={prev.name} onClick={() => askPlayId(prev.id)}>
                <IconPlayerSkipBack size={20} />
              </button>
            )}
            {next && (
              <button type="button" aria-label={next.name} title={next.name} onClick={() => askPlayId(next.id)}>
                <IconPlayerSkipForward size={20} />
              </button>
            )}
            {media.isDownload && (
              <a aria-label="Download" title="Download" href={playerApiUrl + 'download/' + uuid + '/' + media.id} target="_blank" rel="noopener noreferrer">
                <IconDownload size={20} />
              </a>
            )}
            {videoMedia?.isVideoWithChapters && player && <ChapterMenu player={player} />}
          </div>
        </CompatVideoSkin>
      </VideoJsPlayer>
    </div>
  )
}

// Reset the player lifecycle, resume position and status only when the media changes.
const VideoPlayer = (options: VideoPlayerOption) => <MediaPlayer key={options.uuid + '/' + options.media.id} {...options} />

export default VideoPlayer
