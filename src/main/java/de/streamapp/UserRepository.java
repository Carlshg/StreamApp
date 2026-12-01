package de.streamapp;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
}
