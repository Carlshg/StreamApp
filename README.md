# StreamApp · Backend

Spring Boot, Spring Data JPA und SQLite. Filme und Benutzerkonten liegen in einer lokalen Datenbank. Das [Frontend](https://github.com/Carlshg/StreamApp-FrontEnd) verwendet die API unter `/api`.

## Starten

Du brauchst ein JDK ab Version 21. Hinterlege für echte Filmdaten den **API Read Access Token** aus deinen [TMDB-Kontoeinstellungen](https://www.themoviedb.org/settings/api) als `TMDB_READ_TOKEN` im Backend-Prozess oder in der lokalen Datei `.env`. Dafür kannst du `.env.example` nach `.env` kopieren. Starte dann im Repo-Ordner:

```sh
./mvnw spring-boot:run
```

Unter Windows verwende `mvnw.cmd spring-boot:run`. Standardadresse ist [localhost:8080/api/catalog](http://localhost:8080/api/catalog). Ohne Token zeigt die App den lokalen Demokatalog. Mit Token kommen Suche, Ländervorschau, Filmdetails und Anbieter von TMDB. Fehler des externen Dienstes werden an das Frontend gemeldet. Antworten werden für 30 Minuten zwischengespeichert.

## Daten und Konten

- Das JPA-Modell `User` liegt in `user_accounts` mit eigener ID, eindeutiger E-Mail-Adresse, Anzeigename und gesalzenem PBKDF2-Passworthash. Registrierung meldet direkt an. Eine serverseitige Sitzung und ein HttpOnly-Cookie halten die Anmeldung bis zur Abmeldung, zum Timeout (2 Stunden Inaktivität) oder zum Serverneustart. Das Konto bleibt gespeichert.
- `Movie` verwaltet Filmdaten, Übersetzungen und regionale Angebote über JPA. `MovieRepository` und `UserRepository` übernehmen die Datenbankzugriffe. Hibernate legt die Tabellen beim Start an. Abgerufene Filme behalten ihre TMDB-ID im Format `tmdb-42`.
- Standarddatei ist `data/streamapp.sqlite`. Eine bestehende SQLite-Datei der Express-Version kann weiterverwendet werden. Ihre Filme und lokalen Watchlist-IDs bleiben lesbar. Alte anonyme Browserprofile hatten keine Anmeldedaten. Für ein persönliches Konto ist eine Registrierung erforderlich.
- Optional sind `DATABASE_PATH`, `PORT` und `COOKIE_SECURE=true` für HTTPS konfigurierbar. Der Token gehört ausschließlich in die Serverumgebung.

## Endpunkte

| Methode | Pfad | Zweck |
| --- | --- | --- |
| POST | `/api/auth/register` | Konto mit `email`, `name`, `password` (8–128 Zeichen) erstellen |
| POST | `/api/auth/login` | Mit E-Mail und Passwort anmelden |
| DELETE | `/api/auth/session` | Sitzung beenden |
| GET / PUT | `/api/users/me` | Eigenes Konto lesen bzw. Anzeigenamen ändern. GET liefert Gästen HTTP 204. |
| GET | `/api/catalog?q=Arrival&lang=de&country=DE&page=1` | Paginierte Suche, bei leerer Suche regionale Empfehlungen |
| GET | `/api/movies` | Erste Ergebnisse als Liste, optional gespeicherte IDs als kommaseparierter Parameter `ids` |
| GET | `/api/movies/tmdb-329865?country=AT&lang=de` | Details und regionale Abo-, Leih- und Kaufangebote |
| GET | `/api/countries/DE/movies?lang=en` | Bis zu fünf Filme und Anzahl eindeutiger Titel auf den ersten zwei erfassten Ergebnisseiten |

Schreibende Anfragen mit Body verwenden `Content-Type: application/json`. Die UI unterstützt Deutsch und Englisch sowie die Angebotsländer DE, AT und US. Filmdaten stammen von TMDB, die dort verfügbaren Anbieterangaben von JustWatch.

## Tests

`./mvnw test` startet Spring mit einer eigenen SQLite-Datenbank. Ein lokaler HTTP-Testserver prüft TMDB-Anfragen, Sprach- und Länderparameter, Cacheverhalten und Fehlerfälle. Die Kontotests prüfen unter anderem Registrierung, doppelte E-Mail-Adressen, Anmeldung und Abmeldung.
