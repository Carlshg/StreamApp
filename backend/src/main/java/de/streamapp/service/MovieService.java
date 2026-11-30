package de.streamapp.service;

import de.streamapp.model.Movie;
import de.streamapp.repository.MovieRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MovieService {
    private final MovieRepository movies;

    public MovieService(MovieRepository movies) {
        this.movies = movies;
    }

    public record Card(String id, String title, int year, String genre, List<String> providers) {
        static Card from(Movie movie, String country) {
            var providers = movie.getOffers().stream().filter(offer -> offer.country().equals(country))
                    .map(Movie.Offer::provider).distinct().sorted().toList();
            return new Card(movie.getId(), movie.getTitle(), movie.getReleaseYear(), movie.getGenre(), providers);
        }
    }

    public record Detail(Card movie, String description, LocalDate dataAsOf, List<Movie.Offer> offers) {}
    public record Preview(Long total, List<Card> movies) {}

    public List<Card> search(String query, String country) {
        String code = countryCode(country);
        return movies.findByTitleContainingIgnoreCaseOrderByTitleAscIdAsc(query.strip())
                .stream().map(movie -> Card.from(movie, code)).toList();
    }

    public Detail detail(String id, String country) {
        String code = countryCode(country);
        Movie movie = movies.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Film nicht gefunden."));
        var offers = movie.getOffers().stream()
                .filter(offer -> offer.country().equals(code))
                .sorted(Comparator.comparing(Movie.Offer::provider).thenComparing(Movie.Offer::kind))
                .toList();
        return new Detail(Card.from(movie, code), movie.getDescription(), movie.getDataAsOf(), offers);
    }

    public Preview preview(String country) {
        String code = countryCode(country);
        var page = movies.findAvailable(code, PageRequest.of(0, 5));
        return new Preview(page.isEmpty() ? null : page.getTotalElements(),
                page.map(movie -> Card.from(movie, code)).getContent());
    }

    private String countryCode(String country) {
        String code = country.strip().toUpperCase(Locale.ROOT);
        if (!Set.of("DE", "AT", "US").contains(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unterstützte Länder sind DE, AT und US.");
        }
        return code;
    }
}
