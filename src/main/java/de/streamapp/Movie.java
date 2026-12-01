package de.streamapp;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "movies")
class Movie {
    @Id String id;
    @Column(name="release_year", nullable=false) int year;
    @Column(name="data_as_of", nullable=false) String dataAsOf;
    String poster;
    @ElementCollection
    @CollectionTable(name="movie_texts", joinColumns=@JoinColumn(name="movie_id"))
    @MapKeyColumn(name="lang")
    Map<String, Translation> texts = new HashMap<>();
    @ElementCollection
    @CollectionTable(name="offers", joinColumns=@JoinColumn(name="movie_id"))
    Set<Offer> offers = new HashSet<>();

    @Embeddable record Translation(String title, String genre, @Column(length=16000) String description) {}
    @Embeddable record Offer(@Column(nullable=false) String country, @Column(nullable=false) String provider,
                             @Column(nullable=false) String kind) {}
    protected Movie() {}
    Movie(String id) { this.id = id; }

    record View(String id, String title, Integer year, String genre, String description, String posterUrl,
                String source, String dataAsOf, List<Offer> offers, List<String> providers) {}

    View view(String lang, String country) {
        Translation text = texts.getOrDefault(lang, texts.getOrDefault("de", texts.values().iterator().next()));
        var regional = offers.stream().filter(o -> o.country().equals(country))
                .sorted(Comparator.comparing(Offer::provider).thenComparing(Offer::kind)).toList();
        boolean live = id.startsWith("tmdb-");
        return new View(id, text.title(), year == 0 ? null : year, text.genre(), text.description(),
                live ? poster : "/poster/" + id + ".webp", live ? "tmdb" : "demo", dataAsOf,
                regional, regional.stream().map(Offer::provider).distinct().toList());
    }
}
