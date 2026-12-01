package de.streamapp;

import java.util.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class MovieStore {
    private final MovieRepository movies;
    MovieStore(MovieRepository movies) { this.movies = movies; }

    @Transactional(readOnly=true)
    List<Movie.View> demo(String country, String lang, String query) {
        String term = query.toLowerCase(Locale.ROOT);
        return movies.findByIdNotLikeOrderById("tmdb-%").stream().map(m -> m.view(lang, country))
                .filter(m -> m.title().toLowerCase(Locale.ROOT).contains(term))
                .sorted(Comparator.comparing(Movie.View::title)).toList();
    }

    @Transactional(readOnly=true)
    List<Movie.View> saved(List<String> ids, String country, String lang) {
        return movies.findAllById(ids).stream().map(m -> m.view(lang, country)).toList();
    }

    @Transactional(readOnly=true)
    List<String> missingTranslations(List<String> ids, String lang) {
        return movies.findAllById(ids).stream().filter(m -> m.id.startsWith("tmdb-") && !m.texts.containsKey(lang))
                .map(m -> m.id).toList();
    }

    @Transactional(readOnly=true)
    Movie.View one(String id, String country, String lang) {
        return movies.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).view(lang, country);
    }

    List<Movie.View> saveResults(JsonNode rows, String date, String country, String lang) {
        List<Movie.View> result = new ArrayList<>();
        for (JsonNode row : rows) {
            Movie movie = update(row, date, lang);
            result.add(movies.save(movie).view(lang, country));
        }
        return result;
    }

    Movie.View saveDetails(TmdbClient.Result detail, TmdbClient.Result availability, String country, String lang) {
        Movie movie = update(detail.body(), detail.date(), lang);
        movie.offers.clear();
        Map<String,String> kinds = Map.of("flatrate", "subscription", "rent", "rent", "buy", "buy");
        for (String code : List.of("DE", "AT", "US")) {
            JsonNode market = availability.body().path("results").path(code);
            kinds.forEach((key, kind) -> market.path(key).forEach(item -> {
                String provider = item.path("provider_name").asText("");
                if (!provider.isBlank()) movie.offers.add(new Movie.Offer(code, provider, kind));
            }));
        }
        movie.dataAsOf = availability.date();
        return movies.save(movie).view(lang, country);
    }

    private Movie update(JsonNode row, String date, String lang) {
        long number = row.path("id").asLong();
        if (number <= 0 || !row.path("title").isTextual())
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "invalid_tmdb_movie");
        String id = "tmdb-" + number;
        Movie movie = movies.findById(id).orElseGet(() -> new Movie(id));
        if (movie.dataAsOf == null) movie.dataAsOf = date;
        String release = row.path("release_date").asText("");
        movie.year = release.matches("[0-9]{4}-.*") ? Integer.parseInt(release.substring(0, 4)) : 0;
        String poster = row.path("poster_path").asText("");
        movie.poster = poster.matches("/[A-Za-z0-9_.-]+") ? "https://image.tmdb.org/t/p/w500" + poster : null;
        List<String> genres = new ArrayList<>();
        row.path("genres").forEach(g -> genres.add(g.path("name").asText()));
        var previous = movie.texts.get(lang);
        String genre = !row.has("genres") && previous != null ? previous.genre() : String.join(", ", genres);
        movie.texts.put(lang, new Movie.Translation(row.path("title").asText(), genre, row.path("overview").asText("")));
        return movie;
    }
}
