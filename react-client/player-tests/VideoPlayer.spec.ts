import { expect, test } from '@playwright/test'
import { readFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'

const mediaDirectory = new URL('./media/', import.meta.url)
const mediaPath = (filename: string) => fileURLToPath(new URL(filename, mediaDirectory))
const endpoint = '**/v1/api/player/'

test.beforeEach(async ({ page }) => {
  await page.route(endpoint + 'thumbnail/**', route => route.fulfill({
    contentType: 'image/svg+xml',
    body: '<svg xmlns="http://www.w3.org/2000/svg" width="160" height="90"/>',
  }))
  await page.route(endpoint + 'media/test/1/subtitles/1.vtt', route => route.fulfill({
    contentType: 'text/vtt',
    body: 'WEBVTT\n\n00:00:00.000 --> 00:00:41.000\nTest caption\n',
  }))
  await page.route(endpoint + 'media/test/1/chapters.vtt', route => route.fulfill({
    contentType: 'text/vtt',
    body: 'WEBVTT\n\n00:00:00.000 --> 00:00:20.000\nBeginning\n\n00:00:20.000 --> 00:00:42.000\nSecond chapter\n',
  }))
})

test('direct playback, resume, subtitles, chapters, remote controls and status', async ({ page }) => {
  const clip = await readFile(mediaPath('clip.webm'))
  await page.route(endpoint + 'media/test/1', async (route) => {
    const range = route.request().headers().range?.match(/^bytes=(\d+)-(\d*)$/)
    if (!range) return route.fulfill({ body: clip, contentType: 'video/webm', headers: { 'Accept-Ranges': 'bytes' } })
    const start = Number(range[1])
    const end = range[2] ? Math.min(Number(range[2]), clip.length - 1) : clip.length - 1
    return route.fulfill({
      status: 206,
      body: clip.subarray(start, end + 1),
      contentType: 'video/webm',
      headers: { 'Content-Range': `bytes ${start}-${end}/${clip.length}`, 'Accept-Ranges': 'bytes' },
    })
  })
  await page.goto('/player-tests/fixture.html')
  const video = page.locator('#player')
  const statuses = page.getByTestId('statuses')
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.currentTime)).toBeCloseTo(6, 0)
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => Array.from(element.textTracks).find(track => track.kind === 'subtitles')?.mode)).toBe('showing')
  const chapters = page.getByLabel('Chapters')
  await expect(chapters.getByRole('option', { name: 'Second chapter' })).toBeAttached()
  await chapters.selectOption('20')
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.currentTime)).toBeCloseTo(20, 0)
  await page.locator('.ums-video-skin').focus()
  await page.keyboard.press('ArrowLeft')
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.currentTime)).toBeCloseTo(5, 0)
  await page.getByRole('button', { name: 'Remote volume' }).click()
  await expect(video).toHaveJSProperty('volume', 0.35)
  await expect(statuses).toContainText('"volume":"35"')
  await page.getByRole('button', { name: 'Remote mute' }).click()
  await expect(video).toHaveJSProperty('muted', true)
  await expect(statuses).toContainText('"mute":"1"')
  await page.getByRole('button', { name: 'Remote play' }).click()
  await expect(video).toHaveJSProperty('paused', false)
  await expect(statuses).toContainText('"playback":"PLAYING"')
  await page.getByRole('button', { name: 'Remote pause' }).click()
  await expect(video).toHaveJSProperty('paused', true)
  await expect(statuses).toContainText('"playback":"PAUSED"')
  await page.getByRole('button', { name: 'Previous video' }).click()
  await expect(page.getByTestId('requested')).toHaveText('0')
  await expect(page.getByRole('link', { name: 'Download' })).toHaveAttribute('href', '/v1/api/player/download/test/1')
  await video.evaluate((element: HTMLVideoElement) => {
    element.currentTime = element.duration - 2
  })
  await expect(video).toHaveJSProperty('seeking', false)
  await page.getByRole('button', { name: 'Remote play' }).click()
  await expect(video).toHaveJSProperty('ended', true, { timeout: 10000 })
  await expect(page.getByTestId('requested')).toHaveText('2')
  await expect(statuses).toContainText('"playback":"STOPPED"')
  await page.getByRole('button', { name: 'Unmount' }).click()
  await expect(video).toHaveCount(0)
})

test('HLS opens an extensionless UMS endpoint and provides quality levels', async ({ page }) => {
  await page.route(endpoint + 'media/test/1', route => route.fulfill({
    contentType: 'application/vnd.apple.mpegurl',
    path: mediaPath('hls/master.m3u8'),
  }))
  await page.route(/\/v1\/api\/player\/media\/test\/(low|high)\/(index\.m3u8|segment\d+\.m2ts)$/, (route) => {
    const [, filename] = route.request().url().split('/media/test/')
    return route.fulfill({
      path: mediaPath('hls/' + filename),
      contentType: filename.endsWith('.m3u8') ? 'application/vnd.apple.mpegurl' : 'video/mp2t',
    })
  })
  await page.goto('/player-tests/fixture.html?hls')
  const video = page.locator('#player')
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.readyState)).toBeGreaterThanOrEqual(1)
  await page.getByRole('button', { name: 'Remote play' }).click()
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.currentTime)).toBeGreaterThan(0)
  await page.locator('.ums-video-skin').hover()
  await page.getByRole('button', { name: 'Settings' }).click()
  await expect(page.getByText('Quality', { exact: true })).toBeVisible()
  await page.getByText('Quality', { exact: true }).click()
  await expect(page.getByRole('menuitemradio', { name: /^Auto/ })).toBeVisible()
  await expect(page.getByRole('menuitemradio', { name: '90p', exact: true })).toBeVisible()
  await expect(page.getByRole('menuitemradio', { name: '180p', exact: true })).toBeVisible()
  await page.getByRole('menuitemradio', { name: '90p', exact: true }).click()
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.videoHeight), { timeout: 10000 }).toBe(90)
})

test('audio keeps its poster and reports stopped when unmounted', async ({ page }) => {
  await page.route(endpoint + 'media/test/1', route => route.fulfill({
    contentType: 'audio/webm',
    path: mediaPath('silence.webm'),
  }))
  await page.goto('/player-tests/fixture.html?audio')
  const video = page.locator('#player')
  await expect(page.locator('.ums-audio-poster')).toBeVisible()
  await page.getByRole('button', { name: 'Remote play' }).click()
  await expect.poll(() => video.evaluate((element: HTMLVideoElement) => element.currentTime)).toBeGreaterThan(0)
  await expect(page.locator('.ums-audio-poster')).toBeVisible()
  await page.getByRole('button', { name: 'Unmount' }).click()
  await expect(video).toHaveCount(0)
  await expect(page.getByTestId('statuses')).toContainText('"playback":"STOPPED"')
})
