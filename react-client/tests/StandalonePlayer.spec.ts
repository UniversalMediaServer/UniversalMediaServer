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
