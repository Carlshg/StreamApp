import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { CountryMap, CountrySelect, MovieGrid, RequestStatus, countries } from './Catalog'
import { MovieDialog, ProfileDialog } from './Dialogs'
import { useResource } from './api'
import { useWatchlist } from './watchlist'
import './style.css'

const pages = { entdecken: 'Entdecken', laender: 'Länder', watchlist: 'Watchlist' }
const titles = { entdecken: 'Filme entdecken', laender: 'Länderkataloge', watchlist: 'Meine Watchlist' }
function currentPage() {
  const hash = window.location.hash.slice(1)
  return Object.hasOwn(pages, hash) ? hash : 'entdecken'
}

function App() {
  const [page, setPage] = useState(currentPage)
  const [country, setCountry] = useState('DE')
  const [query, setQuery] = useState('')
  const [selected, setSelected] = useState(null)
  const [editing, setEditing] = useState(false)
  const watchlist = useWatchlist()
  const profile = useResource('/api/users/me')
  const isMap = page === 'laender'
  const url = isMap ? '/api/countries/' + country + '/movies'
    : '/api/movies?' + new URLSearchParams({ q: page === 'entdecken' ? query.trim() : '', country })
  const catalog = useResource(url)

  useEffect(() => {
    function navigate() {
      setPage(currentPage())
      setSelected(null)
      setEditing(false)
    }
    window.addEventListener('hashchange', navigate)
    return () => window.removeEventListener('hashchange', navigate)
  }, [])

  const movies = isMap ? catalog.data?.movies
    : page === 'watchlist' ? catalog.data?.filter(movie => watchlist.ids.includes(movie.id)) : catalog.data

  return <>
    <header className="site-header"><div className="wrap header-inner">
      <a href="#entdecken" className="brand"><span className="film-mark" aria-hidden="true" />StreamApp</a>
      <nav aria-label="Hauptnavigation">{Object.entries(pages).map(([key, label]) =>
        <a key={key} href={'#' + key} aria-current={page === key ? 'page' : undefined}>
          {label}{key === 'watchlist' && watchlist.ids.length > 0 &&
            <span className="badge">{watchlist.ids.length}</span>}
        </a>)}</nav>
      <button className="profile-link" onClick={() => setEditing(true)}>
        <span className="user-icon" aria-hidden="true" />{profile.data?.name || 'Profil'}
      </button>
    </div></header>

    <main className="wrap">
      <div className="heading"><h1>{titles[page]}</h1>
        <CountrySelect country={country} onChange={setCountry} />
      </div>
      {page === 'entdecken' && <label className="search">
        <span className="search-icon" aria-hidden="true" />
        <input type="search" aria-label="Filmtitel suchen" placeholder="Filmtitel suchen" value={query}
          onChange={event => setQuery(event.target.value)} />
      </label>}
      {isMap && <CountryMap country={country} onChange={setCountry} />}
      {page === 'watchlist' && <p className="muted watch-hint">Auf diesem Gerät gespeichert.</p>}
      {watchlist.warning && <p role="status">{watchlist.warning}</p>}
      {catalog.loading || catalog.error ? <RequestStatus resource={catalog} /> : <>
        {isMap ? <h2 className="country-heading">{countries[country]}</h2> :
          <p className="result-count" role="status">{movies.length} {movies.length === 1 ? 'Film' : 'Filme'}</p>}
        {movies.length > 0 ? <MovieGrid movies={movies} watchlist={watchlist} onOpen={setSelected} compact={isMap} />
          : <div className="empty">
              <h2>{isMap ? 'Keine Katalogdaten' : page === 'watchlist' ? 'Deine Watchlist ist leer' : 'Kein Film gefunden'}</h2>
              {page === 'watchlist' && <><p>Mit dem Plus am Filmcover merkst du dir einen Film.</p><a href="#entdecken">Filme entdecken</a></>}
              {page === 'entdecken' && <button className="action" onClick={() => setQuery('')}>Suche zurücksetzen</button>}
            </div>}
        {isMap && catalog.data.total != null &&
          <p className="preview-count">{catalog.data.total} {catalog.data.total === 1 ? 'erfasster Film' : 'erfasste Filme'}</p>}
      </>}
    </main>
    <footer className="wrap"><span>StreamApp</span>Beispielkatalog mit fiktiven Filmen und Anbieterangaben.</footer>
    {selected && <MovieDialog movie={selected} country={country} onCountry={setCountry} watchlist={watchlist}
      onClose={() => setSelected(null)} />}
    {editing && <ProfileDialog profile={profile} onClose={() => setEditing(false)}
      onSaved={() => { profile.retry(); setEditing(false) }} />}
  </>
}

createRoot(document.getElementById('root')).render(<App />)
