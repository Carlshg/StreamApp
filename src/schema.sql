CREATE TABLE IF NOT EXISTS users (
  session_hash TEXT PRIMARY KEY,
  name TEXT NOT NULL CHECK (length(name) BETWEEN 1 AND 40)
);
CREATE TABLE IF NOT EXISTS movies (
  id TEXT PRIMARY KEY,
  release_year INTEGER NOT NULL,
  data_as_of TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS movie_texts (
  movie_id TEXT NOT NULL REFERENCES movies(id),
  lang TEXT NOT NULL,
  title TEXT NOT NULL,
  genre TEXT NOT NULL,
  description TEXT NOT NULL,
  PRIMARY KEY (movie_id, lang)
);
CREATE TABLE IF NOT EXISTS offers (
  movie_id TEXT NOT NULL REFERENCES movies(id),
  country TEXT NOT NULL,
  provider TEXT NOT NULL,
  kind TEXT NOT NULL CHECK (kind IN ('subscription', 'rent', 'buy')),
  PRIMARY KEY (movie_id, country, provider, kind)
);
