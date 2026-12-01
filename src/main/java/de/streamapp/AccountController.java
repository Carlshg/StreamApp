package de.streamapp;

import java.util.Locale;
import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.*;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class AccountController {
    private final UserRepository users;
    private final Pbkdf2PasswordEncoder passwords = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String dummyHash = passwords.encode(java.util.UUID.randomUUID().toString());

    AccountController(UserRepository users) { this.users = users; }

    record Registration(@NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=40) String name,
                        @NotBlank @Size(min=8, max=128) String password) {}
    record Login(@NotBlank @Email @Size(max=254) String email, @NotNull @Size(max=128) String password) {}
    record Rename(@NotBlank @Size(max=40) String name) {}
    record Profile(String id, String email, String name) {
        Profile(User user) { this(user.id, user.email, user.name); }
    }

    @PostMapping(value="/auth/register", consumes=MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Profile> register(@Valid @RequestBody Registration input, HttpServletRequest request) {
        User user = new User(email(input.email()), input.name().strip(), passwords.encode(input.password()));
        try {
            users.saveAndFlush(user);
        } catch (DataAccessException ex) {
            if (users.findByEmail(user.email).isPresent())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "email_in_use");
            throw ex;
        }
        signIn(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(new Profile(user));
    }

    @PostMapping(value="/auth/login", consumes=MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Profile> login(@Valid @RequestBody Login input, HttpServletRequest request) {
        var user = users.findByEmail(email(input.email()));
        boolean valid = passwords.matches(input.password(), user.map(u -> u.passwordHash).orElse(dummyHash));
        if (!valid || user.isEmpty()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        signIn(request, user.get());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Profile(user.get()));
    }

    @DeleteMapping("/auth/session")
    ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping("/users/me")
    ResponseEntity<Profile> me(HttpServletRequest request) {
        return current(request).map(user -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Profile(user)))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }

    @PutMapping(value="/users/me", consumes=MediaType.APPLICATION_JSON_VALUE)
    Profile rename(@Valid @RequestBody Rename input, HttpServletRequest request) {
        User user = current(request).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        user.name = input.name().strip();
        return new Profile(users.save(user));
    }

    private Optional<User> current(HttpServletRequest request) {
        return Optional.ofNullable(request.getSession(false))
                .map(session -> (String) session.getAttribute("userId")).flatMap(users::findById);
    }
    private void signIn(HttpServletRequest request, User user) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute("userId", user.id);
    }
    private String email(String value) { return value.strip().toLowerCase(Locale.ROOT); }
}
