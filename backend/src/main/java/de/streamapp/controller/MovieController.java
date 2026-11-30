package de.streamapp.controller;

import de.streamapp.service.MovieService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MovieController {
    private final MovieService movies;

    public MovieController(MovieService movies) {
        this.movies = movies;
    }

    @GetMapping("/movies")
    public List<MovieService.Card> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "DE") String country) {
        return movies.search(q, country);
    }

    @GetMapping("/movies/{id}")
    public MovieService.Detail detail(@PathVariable String id, @RequestParam(defaultValue = "DE") String country) {
        return movies.detail(id, country);
    }

    @GetMapping("/countries/{country}/movies")
    public MovieService.Preview preview(@PathVariable String country) {
        return movies.preview(country);
    }
}
