import { after, before, test } from 'node:test'
import assert from 'node:assert/strict'
import { once } from 'node:events'
import { mkdtempSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { openDatabase } from '../src/database.js'
import { createApp } from '../src/app.js'

const directory = mkdtempSync(join(tmpdir(), 'streamapp-'))
const filename = join(directory, 'test.sqlite')
const db = openDatabase(filename)
let server, base

before(async () => {
  server = createApp(db).listen(0, '127.0.0.1')
  await once(server, 'listening')
  base = 'http://127.0.0.1:' + server.address().port + '/api'
})
after(async () => {
  await new Promise(resolve => server.close(resolve))
  db.close()
  rmSync(directory, { recursive: true, force: true })
})

test('Katalogfilter, übersetzte Filmdetails und eindeutige Länderzählung', async () => {
  const request = path => fetch(base + path)
  const movies = await (await request('/movies?lang=en&q=blue')).json()
  assert.equal(movies.length, 1)
  assert.equal(movies[0].title, 'Blue Hour')
  const film = await (await request('/movies/blaue-stunde?country=at')).json()
  assert.equal(film.title, 'Blaue Stunde')
  assert.deepEqual(film.offers, [{ provider: 'Prime Video', kind: 'subscription' }])
  const preview = await (await request('/countries/DE/movies')).json()
  assert.equal(preview.total, 6)
  assert.equal(preview.movies.length, 5)
  assert.equal((await request('/movies/missing')).status, 404)
  assert.equal((await request('/movies?country=XX')).status, 400)
  assert.equal((await request('/movies?lang=xx')).status, 400)
})

test('Browserprofil wird isoliert gespeichert, validiert und umbenannt', async () => {
  const url = base + '/users/me'
  const save = (name, cookie = '') => fetch(url, {
    method: 'PUT', headers: { 'Content-Type': 'application/json', cookie }, body: JSON.stringify({ name }),
  })
  assert.equal((await save(' ')).status, 400)
  const first = await save('Lena')
  assert.equal(first.status, 201)
  const cookie = first.headers.get('set-cookie').split(';')[0]
  assert.equal((await fetch(url)).status, 204)
  assert.equal((await save('Lou', cookie)).status, 200)
  assert.deepEqual(await (await fetch(url, { headers: { cookie } })).json(), { name: 'Lou' })
  const reopened = openDatabase(filename)
  try {
    assert.equal(reopened.prepare('SELECT name FROM users').get().name, 'Lou')
    assert.equal(reopened.prepare('SELECT count(*) AS n FROM movies').get().n, 6)
  } finally { reopened.close() }
})
