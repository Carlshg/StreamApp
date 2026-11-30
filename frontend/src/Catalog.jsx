import { useState } from 'react'

export const countries = { DE: 'Deutschland', AT: 'Österreich', US: 'USA' }

export function CountrySelect({ country, onChange }) {
  return <label className="country-select">
    <span>Land</span>
    <select value={country} onChange={event => onChange(event.target.value)}>
      {Object.entries(countries).map(([code, name]) =>
        <option key={code} value={code}>{name}</option>)}
    </select>
  </label>
}

export function CountryMap({ country, onChange }) {
  return <div className="world" role="group" aria-label="Weltkarte mit drei Länderkatalogen">
    {Object.entries(countries).map(([code, name]) =>
      <div key={code} className={'pin pin-' + code}>
        <button type="button" aria-label={name} aria-pressed={country === code}
          onClick={() => onChange(code)}>{code}</button>
      </div>)}
  </div>
}

export function RequestStatus({ resource }) {
  if (resource.error) return <div className="notice" role="alert">
    {resource.error} <button type="button" onClick={resource.retry}>Erneut versuchen</button>
  </div>
  return <p className="muted" role="status">Wird geladen …</p>
}

export function Cover({ movie, className }) {
  const [missing, setMissing] = useState(false)
  return missing
    ? <span className={className + ' cover-empty'}>Kein Cover</span>
    : <img className={className} src={'/poster/' + movie.id + '.webp'} alt=""
        loading="lazy" onError={() => setMissing(true)} />
}

export function MovieGrid({ movies, watchlist, onOpen, compact = false }) {
  return <ul className={'movie-grid' + (compact ? ' compact' : '')}>
    {movies.map(movie => {
      const saved = watchlist.ids.includes(movie.id)
      return <li className="movie-card" key={movie.id}>
        <button className="movie-link" onClick={() => onOpen(movie)} aria-label={movie.title}
          aria-describedby={'meta-' + movie.id}>
          <Cover className="cover" movie={movie} />
          <span className="movie-title">{movie.title}</span>
          <span className="movie-meta" id={'meta-' + movie.id}>{movie.year} · {movie.genre}
            {!compact && ' · ' + (movie.providers.join(', ') || 'Keine Anbieter erfasst')}
          </span>
        </button>
        <button className="save-icon" aria-pressed={saved}
          aria-label={movie.title + (saved ? ' aus der Watchlist entfernen' : ' merken')}
          title={saved ? 'Aus der Watchlist entfernen' : 'Zur Watchlist hinzufügen'}
          onClick={() => watchlist.toggle(movie.id)}>
          <span aria-hidden="true">{saved ? '✓' : '+'}</span>
        </button>
      </li>
    })}
  </ul>
}
