package de.streamapp;

import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
class User {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    @Column(nullable = false, unique = true, length = 254)
    String email;
    @Column(nullable = false, length = 40)
    String name;
    @Column(nullable = false)
    String passwordHash;

    protected User() {}
    User(String email, String name, String passwordHash) {
        this.email = email;
        this.name = name;
        this.passwordHash = passwordHash;
    }
}
