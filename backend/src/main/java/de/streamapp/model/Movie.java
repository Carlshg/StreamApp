package de.streamapp.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    private String id;
    private String title;
    private int releaseYear;
    private String genre;
    private String description;
    private LocalDate dataAsOf;

    @ElementCollection
    @CollectionTable(name = "movie_offers", joinColumns = @JoinColumn(name = "movie_id"))
    private List<Offer> offers = new ArrayList<>();

    @Embeddable
    public record Offer(@Column(name = "country") String country, String provider, String kind) {}

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getReleaseYear() { return releaseYear; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public LocalDate getDataAsOf() { return dataAsOf; }
    public List<Offer> getOffers() { return offers; }
}
