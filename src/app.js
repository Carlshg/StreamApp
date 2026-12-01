import express from 'express'
import { randomBytes, createHash } from 'node:crypto'

const countries = ['DE', 'AT', 'US']
const languages = ['de', 'en']
function sessionHash(token) {
  return createHash('sha256').update(token).digest('hex')
}

export function createApp(db) {
  const app = express()
  app.disable('x-powered-by')
  app.use(express.json({ limit: '2kb' }))

  // Ein Eintrag je Film. Fehlende Übersetzungen fallen auf Deutsch zurück.
  const movies = db.prepare(`
    SELECT m.id, m.release_year AS year, m.data_as_of AS dataAsOf,
           COALESCE(t.title, de.title) AS title, COALESCE(t.genre, de.genre) AS genre,
           COALESCE(t.description, de.description) AS description
    FROM movies m JOIN movie_texts de ON de.movie_id = m.id AND de.lang = 'de'
    LEFT JOIN movie_texts t ON t.movie_id = m.id AND t.lang = ?
    ORDER BY title, m.id
  `)
  const offers = db.prepare('SELECT provider, kind FROM offers WHERE movie_id = ? AND country = ? ORDER BY provider, kind')
  function catalog(req, res, next) {
    const country = String(req.params.country ?? req.query.country ?? 'DE').toUpperCase()
    const lang = req.query.lang ?? 'de'
    if (!countries.includes(country)) return res.status(400).json({ error: 'invalid_country' })
    if (!languages.includes(lang)) return res.status(400).json({ error: 'invalid_language' })
    res.set('Content-Language', lang)
    res.locals.movies = movies.all(lang).map(movie => {
      const regional = offers.all(movie.id, country)
      return { ...movie, offers: regional, providers: [...new Set(regional.map(item => item.provider))] }
    })
    next()
  }

  app.get('/api/movies', catalog, (req, res) => {
    const query = String(req.query.q ?? '').trim().toLowerCase()
    res.json(res.locals.movies.filter(movie => movie.title.toLowerCase().includes(query)))
  })
  app.get('/api/movies/:id', catalog, (req, res) => {
    const movie = res.locals.movies.find(item => item.id === req.params.id)
    if (!movie) return res.status(404).json({ error: 'movie_not_found' })
    res.json(movie)
  })
  app.get('/api/countries/:country/movies', catalog, (req, res) => {
    const available = res.locals.movies.filter(movie => movie.offers.length)
    res.json({ total: available.length || null, movies: available.slice(0, 5) })
  })

  const findUser = db.prepare('SELECT name FROM users WHERE session_hash = ?')
  app.use('/api/users/me', (req, res, next) => {
    res.set('Cache-Control', 'no-store')
    const token = req.headers.cookie?.match(/(?:^|;\s*)streamapp_session=([a-f0-9]{64})(?:;|$)/)?.[1]
    if (token) {
      res.locals.hash = sessionHash(token)
      res.locals.user = findUser.get(res.locals.hash)
    }
    next()
  })
  app.get('/api/users/me', (req, res) => {
    if (!res.locals.user) return res.sendStatus(204)
    res.json(res.locals.user)
  })
  app.put('/api/users/me', (req, res) => {
    const name = typeof req.body?.name === 'string' ? req.body.name.trim() : ''
    if (!name || name.length > 40 || /[\u0000-\u001f]/u.test(name)) {
      return res.status(400).json({ error: 'invalid_name' })
    }
    if (res.locals.user) {
      db.prepare('UPDATE users SET name = ? WHERE session_hash = ?').run(name, res.locals.hash)
      return res.json({ name })
    }
    const token = randomBytes(32).toString('hex')
    db.prepare('INSERT INTO users (session_hash, name) VALUES (?, ?)').run(sessionHash(token), name)
    res.cookie('streamapp_session', token, {
      httpOnly: true, sameSite: 'lax', secure: process.env.NODE_ENV === 'production',
      path: '/api', maxAge: 365 * 86400 * 1000,
    })
    res.status(201).json({ name })
  })
  app.use((req, res) => res.status(404).json({ error: 'not_found' }))
  app.use((err, req, res, next) => {
    const status = err.status || 500
    if (status >= 500) console.error(err)
    res.status(status).json({ error: status >= 500 ? 'server_error' : 'invalid_request' })
  })
  return app
}
