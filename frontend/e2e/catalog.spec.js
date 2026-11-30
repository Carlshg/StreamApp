import { test, expect } from '@playwright/test'

test.use({ baseURL: process.env.STREAMAPP_URL || 'http://127.0.0.1:8080' })

test('Film finden, Anbieter wechseln und den Film über einen Neustart der Seite merken', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('searchbox').fill('blaue')
  await expect(page.locator('.movie-card')).toHaveCount(1)
  await page.getByRole('button', { name: 'Blaue Stunde', exact: true }).click()
  const detail = page.getByRole('dialog')
  await expect(detail.getByText('Netflix')).toBeVisible()
  await detail.getByRole('combobox').selectOption('AT')
  await expect(detail.getByText('Prime Video')).toBeVisible()
  await expect(detail.getByText('Netflix')).toHaveCount(0)
  await detail.getByRole('button', { name: 'Zur Watchlist hinzufügen' }).click()
  await page.keyboard.press('Escape')
  await page.getByRole('link', { name: /Watchlist/ }).click()
  await page.reload()
  await expect(page.getByRole('button', { name: 'Blaue Stunde', exact: true })).toBeVisible()
  await page.getByRole('button', { name: 'Blaue Stunde aus der Watchlist entfernen' }).click()
  await expect(page.getByText('Deine Watchlist ist leer')).toBeVisible()
})

test('Ländervorschau zählt eindeutige Filme und reagiert auf die Tastatur', async ({ page }) => {
  await page.goto('/#laender')
  await expect(page.getByText('6 erfasste Filme')).toBeVisible()
  await expect(page.locator('.movie-card')).toHaveCount(5)
  await page.getByRole('button', { name: 'USA', exact: true }).focus()
  await page.keyboard.press('Enter')
  await expect(page.getByRole('combobox')).toHaveValue('US')
  await expect(page.getByText('5 erfasste Filme')).toBeVisible()
})

test('Profil bleibt nach dem Neuladen erreichbar', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Profil', exact: true }).click()
  await page.getByLabel('Anzeigename').fill('Lena')
  await page.getByRole('button', { name: 'Profil speichern' }).click()
  await expect(page.getByRole('button', { name: 'Lena', exact: true })).toBeVisible()
  await page.reload()
  await page.getByRole('button', { name: 'Lena', exact: true }).click()
  await expect(page.getByLabel('Anzeigename')).toHaveValue('Lena')
})
