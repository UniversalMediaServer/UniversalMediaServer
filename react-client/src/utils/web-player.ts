// The Video.js 10 media components expose a real HTMLVideoElement.
export function getWebPlayer(): HTMLVideoElement | null {
  const player = document.getElementById('player')
  return player instanceof HTMLVideoElement ? player : null
}

export function seekWebPlayer(player: HTMLVideoElement, offset: number) {
  const seekable = player.seekable
  const start = seekable.length ? seekable.start(0) : 0
  const end = seekable.length ? seekable.end(seekable.length - 1) : player.duration
  if (Number.isFinite(end) && end >= start) {
    player.currentTime = Math.max(start, Math.min(player.currentTime + offset, end))
  }
}

export function isHlsMimeType(mime: string): boolean {
  return /^(application|audio)\/(vnd\.apple\.|x-)?mpegurl$/i.test(mime.split(';')[0].trim())
}
