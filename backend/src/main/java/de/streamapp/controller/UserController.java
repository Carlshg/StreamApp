package de.streamapp.controller;

import de.streamapp.model.User;
import de.streamapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserController {
    private static final String COOKIE = "streamapp_profile";
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    public record Profile(@NotBlank @Size(max = 40) String name) {}

    @GetMapping
    public ResponseEntity<Profile> current(@CookieValue(name = COOKIE, required = false) UUID id) {
        return users.find(id)
                .map(user -> ResponseEntity.ok().cacheControl(CacheControl.noStore())
                        .body(new Profile(user.getDisplayName())))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }

    @PutMapping(consumes = "application/json")
    public ResponseEntity<Profile> save(@CookieValue(name = COOKIE, required = false) UUID id,
            @Valid @RequestBody Profile profile, HttpServletRequest request) {
        User user = users.save(id, profile.name());
        var cookie = ResponseCookie.from(COOKIE, user.getId().toString())
                .path("/api/users").httpOnly(true).sameSite("Strict").secure(request.isSecure())
                .maxAge(Duration.ofDays(365)).build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString()).body(new Profile(user.getDisplayName()));
    }
}
