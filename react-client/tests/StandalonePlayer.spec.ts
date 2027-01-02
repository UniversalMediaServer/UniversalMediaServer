import { expect, test } from '@playwright/test'

test.use({
  baseURL: 'http://localhost:9002',
})

test('should be able to browse the Standalone Player', async ({ page }) => {
  await page.goto('/')

  await expect(page).toHaveURL(/.*player/)
})

test('should stay on the same folder after reloading the Standalone Player', async ({ page }) => {
  await page.goto('/')

  await page.getByRole('navigation').getByRole('button').first().click()
  await expect(page).toHaveURL(/.*player\/browse\/[1-9]/)
  const url = page.url()

  const askedFolders: string[] = []
  page.on('request', (request) => {
    if (request.url().endsWith('/player/browse')) {
      askedFolders.push(request.postDataJSON().id)
    }
  })
  const answered = page.waitForResponse(response => response.url().endsWith('/player/browse'))
  await page.reload()
  await answered

  expect(askedFolders).toEqual([url.split('/').pop()])
  await expect(page).toHaveURL(url)
})

test('should only ask for the page in the address of the Standalone Player', async ({ page }) => {
  await page.goto('/')

  await expect(page).toHaveURL(/.*player/)

  const asked: string[] = []
  page.on('request', (request) => {
    if (request.method() === 'POST' && request.url().includes('/api/player/')) {
      asked.push(request.url().split('/').pop() + '/' + request.postDataJSON().id)
    }
  })
  const answered = page.waitForResponse(response => response.url().endsWith('/player/show'))
  await page.goto('/player/show/1')
  await answered

  expect(asked).toEqual(['show/1'])
})

const imageBaseURL = 'https://image.tmdb.org/t/p/'
const metadataOf = {
  'a movie': { images: [{ posters: [{ file_path: '/poster', vote_average: 5 }] }], imageBaseURL },
  'an episode': { poster: imageBaseURL + 'original/still' },
  'an episode found by our API': { poster: imageBaseURL + 'w500/still' },
}
const image = (width: number) => ({
  contentType: 'image/svg+xml',
  body: `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${width}"/>`,
})

for (const [name, metadata] of Object.entries(metadataOf)) {
  test(`should show the fully played thumbnail as wide as the image of ${name}`, async ({ page }) => {
    let isPlayed = false
    await page.route(imageBaseURL + 'w500/*', route => route.fulfill(image(500)))
    await page.route(imageBaseURL + 'original/*', route => route.fulfill(image(2000)))
    await page.route('**/v1/api/player/thumbnail/**', route => route.fulfill(image(320)))
    await page.route('**/v1/api/player/setFullyPlayed', async (route) => {
      isPlayed = route.request().postDataJSON().fullyPlayed
      await route.fulfill({ json: {} })
    })
    await page.route(/\/v1\/api\/player\/(browse|show)$/, route => route.fulfill({
      json: {
        goal: 'show',
        breadcrumbs: [{ id: '0', name: 'root' }, { id: '', name: 'Video' }],
        folders: [],
        medias: [{ id: '1', name: 'Video', fullyplayed: isPlayed, isFullyPlayedMark: isPlayed, updateId: isPlayed ? '2' : '1', metadata }],
      },
    }))
    await page.setViewportSize({ width: 2560, height: 1440 })
    await page.goto('/player/show/1')

    const poster = page.getByAltText(/poster|thumbnail/i)
    const width = await poster.evaluate(async (element: HTMLImageElement) => {
      await element.decode()
      // The poster column can still shrink as the navbar opens.
      await Promise.all(element.closest('main')!.getAnimations().map(animation => animation.finished))
      return element.clientWidth
    })

    await page.locator('.mantine-Breadcrumbs-root button').last().click()
    await page.getByRole('menuitem', { name: 'Mark fully played' }).click()

    await expect(poster).toHaveAttribute('src', /\/player\/thumbnail\/.+\/1\?update=2$/)
    await expect(poster).toHaveJSProperty('clientWidth', width)
  })
}
