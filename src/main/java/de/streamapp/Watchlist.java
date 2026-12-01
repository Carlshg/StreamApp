package de.streamapp;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class Watchlist {
    private final UserRepository users;
    private final MovieRepository movies;

    Watchlist(UserRepository users, MovieRepository movies) {
        this.users = users;
        this.movies = movies;
    }

    private String requireAccount(String account) {
        if (account == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return account;
    }

    @Transactional(readOnly = true)
    List<String> ids(String account) {
        User user = users.findById(requireAccount(account))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return user.watchlist.stream().map(movie -> movie.id).toList();
    }

    @Transactional
    void update(String account, String movieId, boolean add) {
        User user = users.findLockedById(requireAccount(account))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (add) {
            Movie movie = movies.findById(movieId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            user.watchlist.add(movie);
        } else {
            user.watchlist.removeIf(movie -> movie.id.equals(movieId));
        }
    }
}
