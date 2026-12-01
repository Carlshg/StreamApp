# StreamApp · Backend

Kleine Express-API für Filme, regionale Streaming-Angebote und Browserprofile. SQLite speichert die Daten in einer Datei. Sechs fiktive Filme mit deutschen und englischen Texten sind beim ersten Start verfügbar.

## Lokal starten

Du brauchst Node.js ab Version 24. Führe im Repo-Ordner aus:

```sh
npm ci
npm start
```

Der Katalog ist unter [localhost:8080/api/movies](http://localhost:8080/api/movies) erreichbar. Starte die [React-Oberfläche](https://github.com/Carlshg/StreamApp-FrontEnd) in einem zweiten Terminal. Für die Entwicklung lädt `npm run dev` den Server nach Codeänderungen neu. `npm test` prüft die API mit einer eigenen Datenbank.

## API

| Methode | Pfad | Ergebnis |
| --- | --- | --- |
| GET | `/api/movies?q=blue&lang=en&country=AT` | Titelsuche in der gewählten Sprache, mit Angeboten im gewählten Land |
| GET | `/api/movies/blaue-stunde?country=DE&lang=de` | Filmdetails und regionale Angebote |
| GET | `/api/countries/DE/movies?lang=en` | Bis zu fünf Filme und Gesamtzahl unterschiedlicher erfasster Filme |
| GET | `/api/users/me` | Anzeigename des aktuellen Browserprofils, sonst HTTP 204 |
| PUT | `/api/users/me` | Profil anlegen oder umbenennen, z. B. mit dem JSON-Body `{"name":"Lena"}` |

`lang` unterstützt `de` (Standard) und `en`. Für `country` sind `DE` (Standard), `AT` und `US` verfügbar. Fehlende Angebote ergeben eine leere Liste. Fehlen alle Angebotsdaten eines Landes, liefert die Vorschau `total: null`. Angebotsarten haben stabile Codes (`subscription`, `rent`, `buy`).

## Weiterentwickeln

- **Filme und Anbieter** stehen in `src/demo.sql`, das Schema in `src/schema.sql`. Beide laufen beim Anlegen der Datenbank. Mit einem neuen `DATABASE_PATH` kannst du geänderte Startdaten ausprobieren. Für vorhandene Datenbanken kannst du Versionen in `src/database.js` ergänzen.
- **Benutzer** haben einen Anzeigenamen. Ein zufälliges HttpOnly-Cookie ordnet das Profil dem Browser zu. Die Watchlist verwaltet das Frontend lokal. Unter `NODE_ENV=production` setzt die API das Cookie mit `Secure` für HTTPS.
- **Konfiguration** über `PORT` (Standard 8080) und `DATABASE_PATH` (Standard `data/streamapp.sqlite`). Der Server lauscht lokal auf 127.0.0.1.
- **Externe Daten** lassen sich später serverseitig anbinden. Alle mitgelieferten Filme und Anbieterzuordnungen sind Beispieldaten.
