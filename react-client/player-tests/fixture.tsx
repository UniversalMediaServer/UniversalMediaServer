import { useContext, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { MemoryRouter } from 'react-router'
import VideoPlayer from '../src/components/Player/VideoPlayer'
import PlayerProvider from '../src/providers/player-provider'
import PlayerContext from '../src/contexts/player-context'
import { I18nInterface } from '../src/services/i18n-service'
import { SessionInterface } from '../src/services/session-service'
import { AudioMedia, VideoMedia } from '../src/services/player-service'
import '../src/index.css'

const hls = new URLSearchParams(location.search).has('hls')
const audio = new URLSearchParams(location.search).has('audio')
const videoMedia: VideoMedia = {
  id: '1',
  name: 'Test video',
  mediaType: 'video',
  mime: hls ? 'application/x-mpegURL' : 'video/webm',
  width: 160,
  height: 90,
  isDownload: true,
  isDynamicPls: false,
  autoContinue: true,
  surroundMedias: { next: { id: '2', name: 'Next video' }, prev: { id: '0', name: 'Previous video' } },
  isVideoWithChapters: !hls,
  resumePosition: hls ? undefined : 6,
  externalSubtitles: hls ? undefined : [{ id: '1', label: 'English', language: 'en', default: true }],
  subtitleStyle: { color: '#ffff00', fontHeightPercent: 5, fontFamily: 'Arial' },
}
const media: VideoMedia | AudioMedia = audio
  ? {
      ...videoMedia,
      mediaType: 'audio',
      mime: 'audio/webm',
      isNativeAudio: true,
    }
  : videoMedia

export function Fixture() {
  const player = useContext(PlayerContext)
  const [statuses, setStatuses] = useState<unknown[]>([])
  const [requested, setRequested] = useState('')
  const [mounted, setMounted] = useState(true)
  return (
    <>
      {mounted && (
        <VideoPlayer
          media={media}
          uuid="test"
          askPlayId={setRequested}
          sendJsonMessage={message => setStatuses(previous => [...previous, message])}
        />
      )}
      <button onClick={() => player.onRemoteAction({ request: 'play' })}>Remote play</button>
      <button onClick={() => player.onRemoteAction({ request: 'pause' })}>Remote pause</button>
      <button onClick={() => player.onRemoteAction({ request: 'setvolume', arg0: '35' })}>Remote volume</button>
      <button onClick={() => player.onRemoteAction({ request: 'mute' })}>Remote mute</button>
      <button onClick={() => setMounted(false)}>Unmount</button>
      <output data-testid="statuses">{JSON.stringify(statuses)}</output>
      <output data-testid="requested">{requested}</output>
    </>
  )
}

createRoot(document.getElementById('root')!).render(
  <MemoryRouter>
    <PlayerProvider i18n={{ get: (name: string) => name } as I18nInterface} session={{ initialized: false } as SessionInterface}>
      <Fixture />
    </PlayerProvider>
  </MemoryRouter>,
)
