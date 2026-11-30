package de.streamapp.service;

import de.streamapp.model.User;
import de.streamapp.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public Optional<User> find(UUID id) {
        return id == null ? Optional.empty() : users.findById(id);
    }

    @Transactional
    public User save(UUID id, String name) {
        User user = find(id).orElseGet(User::new);
        user.setDisplayName(name.strip());
        return users.save(user);
    }
}
