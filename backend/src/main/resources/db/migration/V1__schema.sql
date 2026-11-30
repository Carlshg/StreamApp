CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    display_name VARCHAR(40) NOT NULL
);

CREATE TABLE movies (
    id VARCHAR(80) PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    release_year INTEGER NOT NULL,
    genre VARCHAR(80) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    data_as_of DATE NOT NULL
);

CREATE TABLE movie_offers (
    movie_id VARCHAR(80) NOT NULL REFERENCES movies(id),
    country VARCHAR(2) NOT NULL CHECK (country IN ('DE', 'AT', 'US')),
    provider VARCHAR(100) NOT NULL,
    kind VARCHAR(10) NOT NULL CHECK (kind IN ('Abo', 'Leihe', 'Kauf')),
    PRIMARY KEY (movie_id, country, provider, kind)
);
