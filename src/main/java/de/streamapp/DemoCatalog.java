package de.streamapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class DemoCatalog implements ApplicationRunner {
    private final MovieRepository movies;
    private final ObjectMapper json;
    DemoCatalog(MovieRepository movies, ObjectMapper json) { this.movies = movies; this.json = json; }
    record Seed(String id, int year, String dataAsOf, Map<String, Movie.Translation> texts, Set<Movie.Offer> offers) {}

    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        try (var stream = getClass().getResourceAsStream("/demo.json")) {
            for (Seed seed : json.readValue(stream, Seed[].class)) {
                if (movies.existsById(seed.id())) continue;
                Movie movie = new Movie(seed.id());
                movie.year = seed.year();
                movie.dataAsOf = seed.dataAsOf();
                movie.texts.putAll(seed.texts());
                movie.offers.addAll(seed.offers());
                movies.save(movie);
            }
        }
    }
}
