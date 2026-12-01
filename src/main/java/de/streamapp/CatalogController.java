package de.streamapp;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class CatalogController {
    private final MovieStore store;
    private final TmdbClient tmdb;
    CatalogController(MovieStore store, TmdbClient tmdb) { this.store = store; this.tmdb = tmdb; }
    record Page(List<Movie.View> movies, int pages, String source) {}
    record Preview(List<Movie.View> movies, Integer total, String source) {}

    @GetMapping("/catalog")
    Page page(@RequestParam(defaultValue="") String q, @RequestParam(defaultValue="DE") String country,
              @RequestParam(defaultValue="de") String lang, @RequestParam(defaultValue="1") int page) {
        country = validate(country, lang);
        if (page < 1 || page > 500 || q.length() > 200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (!tmdb.enabled())
            return new Page(page == 1 ? store.demo(country, lang, q.strip()) : List.of(), 1, "demo");
        Map<String,String> params = new HashMap<>();
        params.put("language", lang);
        params.put("page", String.valueOf(page));
        String path;
        if (q.isBlank()) {
            path = "/discover/movie";
            params.put("watch_region", country);
            params.put("with_watch_monetization_types", "flatrate|rent|buy");
        } else {
            path = "/search/movie";
            params.put("query", q.strip());
        }
        var result = tmdb.get(path, params);
        JsonNode rows = result.body().path("results");
        if (!rows.isArray()) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        return new Page(store.saveResults(rows, result.date(), country, lang),
                Math.min(500, result.body().path("total_pages").asInt(1)), "tmdb");
    }

    @GetMapping("/movies")
    List<Movie.View> movies(@RequestParam(defaultValue="") String q, @RequestParam(defaultValue="DE") String country,
                            @RequestParam(defaultValue="de") String lang, @RequestParam(required=false) List<String> ids) {
        country = validate(country, lang);
        if (ids != null) {
            if (tmdb.enabled())
                for (String id : store.missingTranslations(ids, lang)) detail(id, country, lang);
            return store.saved(ids, country, lang);
        }
        return page(q, country, lang, 1).movies();
    }

    @GetMapping("/movies/{id}")
    Movie.View detail(@PathVariable String id, @RequestParam(defaultValue="DE") String country,
                      @RequestParam(defaultValue="de") String lang) {
        country = validate(country, lang);
        if (!id.startsWith("tmdb-")) return store.one(id, country, lang);
        if (!id.matches("tmdb-[1-9][0-9]{0,9}")) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        String path = "/movie/" + id.substring(5);
        var detail = tmdb.get(path, Map.of("language", lang));
        var offers = tmdb.get(path + "/watch/providers", Map.of());
        if (!offers.body().path("results").isObject()) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        return store.saveDetails(detail, offers, country, lang);
    }

    @GetMapping("/countries/{country}/movies")
    Preview preview(@PathVariable String country, @RequestParam(defaultValue="de") String lang) {
        var first = page("", country, lang, 1);
        Map<String,Movie.View> unique = new LinkedHashMap<>();
        for (Movie.View movie : first.movies())
            if (tmdb.enabled() || !movie.offers().isEmpty()) unique.put(movie.id(), movie);
        if (tmdb.enabled() && first.pages() > 1)
            for (Movie.View movie : page("", country, lang, 2).movies()) unique.putIfAbsent(movie.id(), movie);
        return new Preview(unique.values().stream().limit(5).toList(), unique.isEmpty() ? null : unique.size(), first.source());
    }

    private String validate(String country, String lang) {
        String region = country.toUpperCase(Locale.ROOT);
        if (!Set.of("DE", "AT", "US").contains(region) || !Set.of("de","en").contains(lang))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return region;
    }
}
