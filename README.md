# StreamApp · Backend

Spring Boot und Spring Data JPA speichern Filme, Benutzerkonten und Watchlists in PostgreSQL 16. Das [Frontend](https://github.com/Carlshg/StreamApp-FrontEnd) verwendet die API unter `/api`.

## Starten

Du brauchst ein JDK ab Version 21 und für die mitgelieferte Datenbank Docker Compose. Hinterlege für echte Filmdaten den **API Read Access Token** aus deinen [TMDB-Kontoeinstellungen](https://www.themoviedb.org/settings/api) als `TMDB_READ_TOKEN` im Backend-Prozess oder in der lokalen Datei `.env`. Dafür kannst du `.env.example` nach `.env` kopieren. Starte dann im Repo-Ordner:

```sh
docker compose up -d --wait db
./mvnw spring-boot:run
```

Unter Windows in PowerShell, bei laufendem Docker Desktop und aus dem Backend-Ordner:

```powershell
docker compose up -d --wait db
.\mvnw.cmd spring-boot:run
```

Das Backend verwendet Maven (`pom.xml`). Die npm-Befehle gehören in das separate Frontend-Repo mit der `package.json`.

Standardadresse ist [localhost:8080/api/catalog](http://localhost:8080/api/catalog). Ohne Token zeigt die App den lokalen Demokatalog. Mit Token kommen Suche, Filmdetails und Anbieter von TMDB. Fehler des externen Dienstes werden an das Frontend gemeldet. Antworten werden für 30 Minuten zwischengespeichert.

### Wenn Hibernate beim Start keine JDBC-Metadaten erhält

Suche im Backend-Log oberhalb von `Unable to determine Dialect without JDBC metadata` nach der ersten `org.postgresql.util.PSQLException`. Bei lokal gestartetem Spring Boot ist die Standardadresse `jdbc:postgresql://localhost:5432/streamapp`.

| Erste Meldung | Nächster Schritt |
| --- | --- |
| `Connection refused` | Im Backend-Ordner `docker compose up -d --wait db` ausführen. `docker compose ps db` zeigt den veröffentlichten Port und den Status. Sobald der Dienst als `healthy` erscheint, Spring Boot starten. |
| `password authentication failed` | `POSTGRES_USER` und `POSTGRES_PASSWORD` mit dem tatsächlich eingerichteten PostgreSQL-Konto abgleichen. Bei einem vorhandenen Volume gilt das zuletzt in PostgreSQL gesetzte Passwort. |
| `database … does not exist` | Den Datenbanknamen am Ende von `DATABASE_URL` prüfen. Compose legt bei der ersten Initialisierung `streamapp` an. |

Wenn Compose den Dienst als `unhealthy` meldet, zeigt `docker compose logs --tail=40 db` die PostgreSQL-Meldungen. Bei einem eigenen PostgreSQL-Server prüfe stattdessen dessen Dienststatus und Verbindungsdaten.

## Daten und Konten

- Das JPA-Modell `User` liegt in `user_accounts` mit eigener ID, eindeutiger E-Mail-Adresse, Anzeigename und gesalzenem PBKDF2-Passworthash. Registrierung meldet direkt an. Eine serverseitige Sitzung und ein HttpOnly-Cookie halten die Anmeldung bis zur Abmeldung, zum Timeout (2 Stunden Inaktivität) oder zum Serverneustart. Das Konto bleibt gespeichert.
- `Movie` verwaltet Filmdaten, Übersetzungen und regionale Angebote über JPA. `MovieRepository` und `UserRepository` übernehmen die Datenbankzugriffe. Hibernate legt die Tabellen beim Start an. Abgerufene Filme behalten ihre TMDB-ID im Format `tmdb-42`.
- Die Tabelle `watchlist` verknüpft `user_accounts` und `movies`. Alle Watchlist-Endpunkte lesen das Konto aus der Sitzung. Die Kombination aus Konto und Film ist eindeutig.
- Compose speichert die Daten im Volume `pgdata` und veröffentlicht Port 5432 auf dem lokalen Rechner. Standardmäßig heißen Datenbank, Benutzer und lokales Entwicklungspasswort `streamapp`. Für eine eigene PostgreSQL-Instanz setze `DATABASE_URL` (JDBC-URL), `POSTGRES_USER` und `POSTGRES_PASSWORD` in der Umgebung oder der lokalen `.env`.
- `PORT` konfiguriert den HTTP-Port. `COOKIE_SECURE=true` aktiviert HTTPS-Cookies.

### Vorhandene Konten aus SQLite übernehmen

PostgreSQL startet mit einem neuen Datenbestand. Die alte Datei `data/streamapp.sqlite` wird dabei nicht verändert. Falls du Konten aus der vorherigen Version weiterverwenden möchtest, starte das Backend einmal, damit Hibernate die Tabellen anlegt. Führe dann im Backend-Ordner mit der lokalen `sqlite3`-CLI und einer leeren PostgreSQL-Kontotabelle diesen Import aus (Compose-Standardbenutzer):

```sh
sqlite3 -readonly -header -csv data/streamapp.sqlite 'SELECT id, email, name, password_hash FROM user_accounts' | docker compose exec -T db psql -v ON_ERROR_STOP=1 -U streamapp -d streamapp -c '\copy user_accounts(id,email,name,password_hash) FROM STDIN WITH (FORMAT csv, HEADER true)'
```

Damit bleiben Konto-IDs und Passwörter gültig. Der Demokatalog wird beim Start angelegt, TMDB-Filme werden bei der nächsten Suche wieder geladen. Die früheren lokalen Watchlists hatten keinen Kontobezug.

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
| GET | `/api/watchlist?country=DE&lang=de` | Filme des angemeldeten Kontos, Gäste erhalten HTTP 401 |
| PUT / DELETE | `/api/watchlist/{filmId}` | Film auf der eigenen Liste speichern bzw. entfernen |

Schreibende Anfragen mit Body verwenden `Content-Type: application/json`. Die UI unterstützt Deutsch und Englisch sowie die Angebotsländer DE, AT und US. Filmdaten stammen von TMDB, die dort verfügbaren Anbieterangaben von JustWatch.

## Tests

`./mvnw test` startet Spring mit einer temporären, separaten PostgreSQL-16-Instanz. Ein lokaler HTTP-Testserver prüft TMDB-Anfragen, Sprach- und Länderparameter, Cacheverhalten und Fehlerfälle. Die Kontotests prüfen unter anderem Registrierung, doppelte E-Mail-Adressen, Anmeldung, Abmeldung und getrennte Watchlists.
