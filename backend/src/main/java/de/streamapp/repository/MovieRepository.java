package de.streamapp.repository;

import de.streamapp.model.Movie;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MovieRepository extends JpaRepository<Movie, String> {
    @EntityGraph(attributePaths = "offers")
    List<Movie> findByTitleContainingIgnoreCaseOrderByTitleAscIdAsc(String title);

    @Query(value = """
            select distinct m from Movie m join m.offers o
            where o.country = :country order by m.title, m.id
            """, countQuery = """
            select count(distinct m.id) from Movie m join m.offers o where o.country = :country
            """)
    Page<Movie> findAvailable(String country, Pageable pageable);
}
