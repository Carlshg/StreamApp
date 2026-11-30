# StreamApp

Ein kleiner Streaming-Guide mit sechs fiktiven Filmen. Suche einen Titel, vergleiche seine Anbieter in Deutschland, Österreich und den USA oder merke ihn für später. Der Beispielkatalog funktioniert ohne API-Schlüssel.

## Lokal starten

Du brauchst ein JDK ab 17 sowie Node.js 22.12 oder neuer mit npm. Starte im Projektordner.

```sh
cd frontend
npm ci
npm run build
cd ../backend
./mvnw spring-boot:run
```

Öffne **[localhost:8080](http://localhost:8080)**. Spring Boot liefert die Oberfläche und die API aus. Unter Windows verwende `mvnw.cmd` anstelle von `./mvnw`.

Für Änderungen am Frontend kannst du bei laufendem Backend in einem zweiten Terminal im Ordner `frontend/` den Befehl `npm run dev` starten. Der Entwicklungsserver leitet API-Anfragen an Port 8080 weiter und zeigt Änderungen sofort an. [localhost:5173](http://localhost:5173)

## Aufbau

- **Backend** – Java, Spring Boot und Spring Data JPA. Unter `backend/src/main/java/de/streamapp/` liegen REST-Endpunkte in `controller/`, Anwendungslogik in `service/`, Datenzugriff in `repository/` und die Modelle `User` und `Movie` in `model/`. Die Aufteilung folgt [eventbubble30](https://github.com/mhGandhi/eventbubble30).
- **Daten** – Flyway legt beim ersten Start eine lokale H2-Dateidatenbank unter `backend/data/` an. Ein Angebot gehört zu einem Film und enthält Land, Anbieter und Angebotsart. Für weitere Filme ergänze eine neue SQL-Migration unter `backend/src/main/resources/db/migration/` und ein Cover unter `frontend/public/poster/<film-id>.webp`.
- **Frontend** – React und Vite. In `frontend/src/` verbindet `main.jsx` die drei Ansichten. `Catalog.jsx` enthält Filmkarten und Länderauswahl, `Dialogs.jsx` die Film- und Profilansicht.
- **Profil und Watchlist** – Ein freiwilliger Anzeigename wird im Backend gespeichert. Ein browserspezifisches HttpOnly-Cookie ordnet das Profil zu. Die Watchlist speichert Film-IDs lokal im Browser. Ein Passwort-Login und die Synchronisierung zwischen Geräten sind mögliche Ausbauschritte.
- **Länderkatalog** – Die Karte und die mit der Tastatur bedienbare Auswahlliste wechseln denselben Katalog. Die Vorschau zeigt bis zu fünf Filme. Der Zähler zählt jede erfasste Film-ID pro Land einmal, auch bei mehreren Anbietern.

## API

| Methode | Pfad | Ergebnis |
| --- | --- | --- |
| GET | `/api/movies?q=blaue&country=DE` | Titelsuche mit Anbietern im gewählten Land. Beide Parameter sind optional. |
| GET | `/api/movies/blaue-stunde?country=AT` | Beschreibung, Datenstand und regionale Angebote mit Abo, Leihe oder Kauf. |
| GET | `/api/countries/DE/movies` | Bis zu fünf Filmkarten und die Gesamtzahl erfasster Filme. |
| GET | `/api/users/me` | Profil des Browsers. Bis zur ersten Speicherung antwortet die API mit HTTP 204. |
| PUT | `/api/users/me` | Legt das Profil an oder aktualisiert es. JSON-Beispiel `{"name":"Lena"}`. |

Der Standard-Ländercode ist `DE`. Für einen Film mit fehlenden Anbieterdaten ist `offers` leer. Bei einer Region ohne erfasste Angebote liefert die Vorschau `total: null`.

## Tests

Die API-Tests laufen mit `./mvnw test` im Ordner `backend/` gegen eine separate In-Memory-Datenbank. Für die Browsertests starte die App wie oben und führe im Ordner `frontend/` diese Befehle aus.

```sh
npx playwright install chromium
npm run test:e2e
```

Die Browsertests prüfen Suche, Länderwechsel, Watchlist und Profil. Über `STREAMAPP_URL` kannst du eine andere lokale Testadresse angeben.

## Bildquellen

Die Fotos illustrieren den fiktiven Katalog. Die sechs lokalen Zuschnitte stammen von Unsplash. [Blaue Stunde](https://images.unsplash.com/photo-1519501025264-65ba15a82390) · [Die letzte Welle](https://images.unsplash.com/photo-1475924156734-496f6cac6ec1) · [Hinter den Dünen](https://images.unsplash.com/photo-1509316785289-025f5b846b35) · [Lichtjahre](https://images.unsplash.com/photo-1462331940025-496dfbfc7564) · [Nordgrat](https://images.unsplash.com/photo-1464822759023-fed622ff2c3b) · [Zwischen den Bäumen](https://images.unsplash.com/photo-1441974231531-c6227db76b6e) · [Unsplash-Lizenz](https://unsplash.com/license)

Die lokal eingebundene Weltkarte verwendet die Landflächen von Natural Earth im Maßstab 1:110 Millionen. [Natural Earth](https://www.naturalearthdata.com/downloads/110m-physical-vectors/)
