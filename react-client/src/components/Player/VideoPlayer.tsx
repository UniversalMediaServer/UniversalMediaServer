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
import { useEffect } from 'react'
import videojs from 'video.js'
import 'video.js/dist/video-js.min.css'

import { BaseMedia, VideoMedia, VideoPlayerOption } from '../../services/player-service'
import { playerApiUrl } from '../../utils'
import HlsQualitySelector from './VideoJs/HlsQualitySelector'
import { applySubtitleStyle } from './VideoJs/subtitle-style'
import { VideoJsPlayer, VideoJsPlayerOptions } from './VideoJs/VideoJs'

const VideoPlayer = (vpOptions: VideoPlayerOption) => {
  useEffect(() => {
    const videoElem = document.createElement('video')
    videoElem.id = 'player'
    videoElem.classList.add('video-js', 'vjs-default-skin', 'vjs-fill', 'vjs-big-play-centered', 'full-card', 'card')
    document.getElementById('videodiv')?.appendChild(videoElem)

    const videoMedia = (vpOptions.media.mediaType === 'video') ? (vpOptions.media as VideoMedia) : null
    const options = {} as VideoJsPlayerOptions
    options.html5 = { nativeTextTracks: false }
    options.liveui = true
    options.controls = true
    options.qualityLevels = true
    options.userActions = {
      hotkeys: function (event: KeyboardEvent) {
        if (event.key === ' ') {
          if (this.paused()) {
            this.play()
          }
          else {
            this.pause()
          }
        }
        if (event.key === 'ArrowLeft') {
          const currentTime = this.currentTime() || 0
          this.currentTime(Math.max(0, currentTime - 15))
        }
        if (event.key === 'ArrowRight') {
          const currentTime = this.currentTime() || 0
          const duration = (this.liveTracker && this.liveTracker.isLive()) ? this.liveTracker.seekableEnd() : this.duration() || 0
          this.currentTime(Math.min(currentTime + 15, duration))
        }
        if (event.key === 'f' || event.key === 'F') {
          if (this.isFullscreen() === true) {
            if (!this.isFullWindow) {
              this.exitFullscreen()
            }
            else {
              this.exitFullWindow()
            }
          }
          else {
            this.requestFullscreen(false)
          }
        }
      },
    }
    options.sources = [{ src: playerApiUrl + 'media/' + vpOptions.uuid + '/' + vpOptions.media.id, type: vpOptions.media.mime }]
    options.poster = playerApiUrl + 'thumbnail/' + vpOptions.uuid + '/' + vpOptions.media.id
    if (vpOptions.media.mediaType === 'audio') {
      options.audioPosterMode = true
    }
    if (videoMedia?.externalSubtitles?.length) {
      options.tracks = videoMedia.externalSubtitles.map(track => ({
        kind: 'subtitles',
        src: playerApiUrl + 'media/' + vpOptions.uuid + '/' + vpOptions.media.id + '/subtitles/' + track.id + '.vtt',
        srclang: track.language,
        label: track.label,
        default: track.default,
      }))
    }
    if (videoMedia?.isVideoWithChapters) {
      if (!options.tracks) {
        options.tracks = []
      }
      const sub = { kind: 'chapters', src: playerApiUrl + 'media/' + vpOptions.uuid + '/' + vpOptions.media.id + '/chapters.vtt', default: true }
      options.tracks.push(sub)
    }
    const status = { uuid: vpOptions.uuid, id: vpOptions.media.id } as Record<string, string>
    const setStatus = (key: string, value: string, wait: boolean) => {
      if (status[key] !== value) {
        status[key] = value
        if (!wait) {
          vpOptions.sendJsonMessage({ action: 'player_status', data: status })
        }
      }
    }
    const onready = () => {
      const volumeStatus = () => {
        setStatus('mute', videoPlayer.muted() ? '1' : '0', true)
        setStatus('volume', ((videoPlayer.volume() || 0) * 100).toFixed(0), false)
      }
      videoPlayer.on(['play', 'playing'], () => {
        setStatus('playback', 'PLAYING', false)
      })
      videoPlayer.on('pause', () => {
        setStatus('playback', 'PAUSED', false)
      })
      videoPlayer.on(['dispose', 'abort', 'ended', 'error', 'beforeunload'], () => {
        setStatus('playback', 'STOPPED', false)
      })
      videoPlayer.on('timeupdate', () => {
        setStatus('position', (videoPlayer.currentTime() || 0).toFixed(0), false)
      })
      videoPlayer.on('volumechange', () => {
        volumeStatus()
      })
      if (videoMedia?.resumePosition) {
        videoPlayer.on('loadedmetadata', () => {
          videoPlayer.currentTime(videoMedia.resumePosition as number)
        })
        videoPlayer.one('canplaythrough', () => {
          videoPlayer.currentTime(videoMedia.resumePosition as number)
        })
      }
      volumeStatus()
      if (vpOptions.media.isDownload) {
        const controlBar = videoPlayer.getChild('ControlBar')
        if (controlBar) {
          const indexopt = controlBar.children().findIndex(e => e.hasClass('vjs-remaining-time')) + 1
          const downloadButton = controlBar.addChild('button',
            { controlText: 'Download', className: 'vjs-menu-button', clickHandler: () => { window.open(playerApiUrl + 'download/' + vpOptions.uuid + '/' + vpOptions.media.id, '_blank') } },
            indexopt)
          const placeholder = downloadButton.el().getElementsByClassName('vjs-icon-placeholder').item(0)
          if (placeholder) {
            placeholder.className = 'vjs-icon-placeholder vjs-icon-file-download'
          }
        }
      }

      if (vpOptions.media.surroundMedias.next !== undefined) {
        const next = vpOptions.media.surroundMedias.next as BaseMedia
        const controlBar = videoPlayer.getChild('ControlBar')
        if (controlBar) {
          const indexopt = controlBar.children().findIndex(e => e.hasClass('vjs-remaining-time')) + 1
          const nextButton = controlBar.addChild('button',
            { controlText: next.name, className: 'vjs-menu-button', clickHandler: () => { vpOptions.askPlayId(next.id) } },
            indexopt)
          const placeholder = nextButton.el().getElementsByClassName('vjs-icon-placeholder').item(0)
          if (placeholder) {
            placeholder.className = 'vjs-icon-placeholder vjs-icon-next-item'
          }
        }
        if (vpOptions.media.autoContinue) {
          videoPlayer.on('ended', () => {
            vpOptions.askPlayId(next.id)
          })
        }
      }
      if (vpOptions.media.surroundMedias.prev !== undefined) {
        const prev = vpOptions.media.surroundMedias.prev as BaseMedia
        const controlBar = videoPlayer.getChild('ControlBar')
        if (controlBar) {
          const indexopt = controlBar.children().findIndex(e => e.hasClass('vjs-remaining-time')) + 1
          const prevButton = controlBar.addChild('button',
            { controlText: prev.name, className: 'vjs-menu-button', clickHandler: () => { vpOptions.askPlayId(prev.id) } },
            indexopt)
          const placeholder = prevButton.el().getElementsByClassName('vjs-icon-placeholder').item(0)
          if (placeholder) {
            placeholder.className = 'vjs-icon-placeholder vjs-icon-previous-item'
          }
        }
      }
      if (vpOptions.media.mime === 'application/x-mpegURL') {
        try {
          new HlsQualitySelector(videoPlayer, {})
        }
        catch (error) {
          videojs.log(error)
        }
      }
    }

    const videoPlayer = videojs(videoElem, options, onready) as VideoJsPlayer

    let removeSubtitleStyle: (() => void) | undefined

    if (videoMedia?.subtitleStyle) {
      removeSubtitleStyle = applySubtitleStyle(videoPlayer.el() as HTMLElement, videoMedia.subtitleStyle)
    }

    return () => {
      if (removeSubtitleStyle) {
        removeSubtitleStyle()
      }
      if (!videoPlayer.isDisposed()) {
        videoPlayer.dispose()
      }
    }
  }, [vpOptions])

  return (
    <div id="videodiv">
    </div>
  )
}

export default VideoPlayer
