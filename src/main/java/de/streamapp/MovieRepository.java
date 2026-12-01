package de.streamapp;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface MovieRepository extends JpaRepository<Movie, String> {
    List<Movie> findByIdNotLikeOrderById(String pattern);
}
