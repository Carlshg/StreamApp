import { useEffect, useRef, useState } from 'react'
import { CountrySelect, Cover, RequestStatus } from './Catalog'
import { request, useResource } from './api'

function Dialog({ title, children, onClose }) {
  const ref = useRef(null)
  useEffect(() => {
    const dialog = ref.current
    dialog.showModal()
    return () => dialog.close()
  }, [])

  return <dialog ref={ref} aria-label={title} onCancel={onClose}
    onClick={event => { if (event.target === event.currentTarget) onClose() }}>
    <div className="dialog-inner">
      <button className="close" onClick={onClose} aria-label="Schließen">×</button>
      {children}
    </div>
  </dialog>
}

export function MovieDialog({ movie, country, onCountry, watchlist, onClose }) {
  const detail = useResource('/api/movies/' + encodeURIComponent(movie.id) + '?country=' + country)
  const saved = watchlist.ids.includes(movie.id)
  return <Dialog title={movie.title} onClose={onClose}>
    <Cover className="detail-cover" movie={movie} />
    <div className="dialog-body">
      <p className="movie-meta">{movie.year} · {movie.genre}</p>
      <h2>{movie.title}</h2>
      <div className="detail-actions">
        <button className="action" aria-pressed={saved} onClick={() => watchlist.toggle(movie.id)}>
          {saved ? 'Aus Watchlist entfernen' : 'Zur Watchlist hinzufügen'}
        </button>
        <CountrySelect country={country} onChange={onCountry} />
      </div>
      {detail.loading || detail.error ? <RequestStatus resource={detail} /> : <>
        <p>{detail.data.description}</p>
        <h3>Streaming-Anbieter</h3>
        {detail.data.offers.length ? <ul className="offers">
          {detail.data.offers.map(offer => <li key={offer.provider + ':' + offer.kind}>
            <span>{offer.provider}</span><span className="offer-kind">{offer.kind}</span>
          </li>)}
        </ul> : <p className="muted">Für dieses Land sind keine Anbieter erfasst.</p>}
        <small>Beispieldaten · Stand {new Date(detail.data.dataAsOf + 'T12:00:00Z').toLocaleDateString('de-DE', { timeZone: 'UTC' })}</small>
      </>}
    </div>
  </Dialog>
}

function ProfileForm({ profile, onSaved }) {
  const [name, setName] = useState(profile?.name || '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    if (!name.trim() || busy) return
    setBusy(true)
    setError('')
    try {
      await request('/api/users/me', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: name.trim() }),
      })
      onSaved()
    } catch {
      setError('Das Profil konnte nicht gespeichert werden. Versuche es erneut.')
      setBusy(false)
    }
  }

  return <form className="dialog-body profile-form" onSubmit={submit}>
      <h2>Mein Profil</h2>
      <p className="muted">Dein Anzeigename gilt für diesen Browser.</p>
      <label>Anzeigename
        <input value={name} onChange={event => setName(event.target.value)}
          required maxLength={40} autoComplete="nickname" />
      </label>
      {error && <p role="alert">{error}</p>}
      <button className="action" type="submit" disabled={!name.trim() || busy}>
        {busy ? 'Speichert …' : 'Profil speichern'}
      </button>
  </form>
}

export function ProfileDialog({ profile, onSaved, onClose }) {
  return <Dialog title="Mein Profil" onClose={onClose}>
    {profile.loading || profile.error
      ? <div className="dialog-body"><RequestStatus resource={profile} /></div>
      : <ProfileForm profile={profile.data} onSaved={onSaved} />}
  </Dialog>
}
