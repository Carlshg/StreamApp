package de.streamapp;

import com.sun.net.httpserver.HttpServer;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="tmdb.token=test-token")
@AutoConfigureMockMvc
class StreamAppTest {
    static HttpServer upstream;
    static EmbeddedPostgres database;
    static final AtomicInteger providerCalls = new AtomicInteger();
    @Autowired MockMvc api;
    @Autowired UserRepository users;
    @Autowired MovieRepository movies;

    @DynamicPropertySource
    static void tmdb(DynamicPropertyRegistry registry) throws Exception {
        database = EmbeddedPostgres.builder().setServerConfig("unix_socket_directories", "").start();
        registry.add("spring.datasource.url", () -> database.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
        upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        upstream.createContext("/3/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String query = URLDecoder.decode(exchange.getRequestURI().getRawQuery() == null ? "" :
                    exchange.getRequestURI().getRawQuery(), StandardCharsets.UTF_8);
            int status = 200;
            String json;
            String movie = """
                    {"id":42,"title":"Night","release_date":"2022-01-01","overview":"Hello","poster_path":"/night.jpg"}
                    """.strip();
            if (!"Bearer test-token".equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                status = 401; json = "{}";
            } else if (path.endsWith("/watch/providers")) {
                providerCalls.incrementAndGet();
                json = """
                       {"results":{"AT":{"rent":[{"provider_name":"Example TV"}]},"DE":{"buy":[{"provider_name":"Store"}]}}}
                       """;
            } else if (path.equals("/3/movie/42")) {
                json = query.contains("language=de") ? movie.replace("Night","Nacht") : movie;
            } else if ((path.equals("/3/search/movie") && query.contains("query=Night & Day") && query.contains("language=en"))
                    || (path.equals("/3/discover/movie") && query.contains("watch_region=AT") && query.contains("page=")
                    && query.contains("with_watch_monetization_types=flatrate|rent|buy"))) {
                json = "{\"results\":[" + movie + "],\"total_pages\":2}";
            } else {
                status = 429; json = "{}";
            }
            byte[] data = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(status, data.length);
            try (var out = exchange.getResponseBody()) { out.write(data); }
        });
        upstream.start();
        registry.add("tmdb.base-url", () -> "http://127.0.0.1:" + upstream.getAddress().getPort() + "/3");
    }
    @AfterAll static void stop() throws Exception {
        if (upstream != null) upstream.stop(0);
        if (database != null) database.close();
    }

    @Test void registrationLoginAndIsolation() throws Exception {
        String body = """
                {"email":"LENA@example.org","name":"Lena","password":"eight-chars-42"}
                """;
        var registered = api.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.email").value("lena@example.org"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        assertNotEquals("eight-chars-42", users.findByEmail("lena@example.org").orElseThrow().passwordHash);
        var session = (MockHttpSession) registered.getRequest().getSession(false);
        api.perform(get("/api/users/me").session(session)).andExpect(jsonPath("$.name").value("Lena"));
        api.perform(get("/api/users/me").cookie(new Cookie("streamapp_session","old-anonymous-id")))
                .andExpect(status().isNoContent());
        api.perform(put("/api/users/me").contentType("application/json").content("{\"name\":\"X\"}"))
                .andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isConflict());
        api.perform(delete("/api/auth/session").session(session)).andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
        api.perform(post("/api/auth/login").contentType("application/json").content(body.replace("eight-chars-42","wrong")))
                .andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/login").contentType("application/json").content(body)).andExpect(status().isOk());
    }

    @Test void watchlistsArePrivateAndUpdatesAreIdempotent() throws Exception {
        String list = "/api/watchlist";
        String film = list + "/blaue-stunde";
        api.perform(get(list)).andExpect(status().isUnauthorized());
        api.perform(put(film)).andExpect(status().isUnauthorized());
        api.perform(delete(film)).andExpect(status().isUnauthorized());
        var first = register("first@example.org");
        var second = register("second@example.org");
        api.perform(put(film).session(first)).andExpect(status().isNoContent());
        api.perform(put(film).session(first)).andExpect(status().isNoContent());
        api.perform(delete(film).session(second)).andExpect(status().isNoContent());
        api.perform(get(list).session(second)).andExpect(jsonPath("$.length()").value(0));
        api.perform(get(list).session(first).param("lang","en"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].title").value("Blue Hour"));
        api.perform(put(list + "/unknown").session(first)).andExpect(status().isNotFound());
        api.perform(delete(film).session(first)).andExpect(status().isNoContent());
        api.perform(get(list).session(first)).andExpect(jsonPath("$.length()").value(0));
    }

    private MockHttpSession register(String email) throws Exception {
        String body = """
                {"email":"%s","name":"Lena","password":"eight-chars-42"}
                """.formatted(email);
        return (MockHttpSession) api.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andReturn().getRequest().getSession(false);
    }

    @Test void tmdbSearchDetailsProvidersAndDiscovery() throws Exception {
        api.perform(get("/api/catalog").param("q","Night & Day").param("lang","en"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.movies[0].title").value("Night"))
                .andExpect(jsonPath("$.movies[0].posterUrl").value("https://image.tmdb.org/t/p/w500/night.jpg"));
        assertTrue(movies.existsById("tmdb-42"));
        api.perform(get("/api/movies/tmdb-42").param("country","AT").param("lang","de"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Nacht"))
                .andExpect(jsonPath("$.offers[0].kind").value("rent"));
        api.perform(get("/api/movies/tmdb-42").param("country","DE"))
                .andExpect(jsonPath("$.offers[0].provider").value("Store"));
        assertEquals(1, providerCalls.get());
        api.perform(get("/api/movies").param("ids","tmdb-42").param("lang","en"))
                .andExpect(jsonPath("$[0].title").value("Night"));
        api.perform(get("/api/catalog").param("country","AT").param("lang","en"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.movies[0].id").value("tmdb-42"));
        api.perform(get("/api/catalog").param("q","rate-limit")).andExpect(status().isServiceUnavailable());
        api.perform(get("/api/catalog").param("country","XX")).andExpect(status().isBadRequest());
    }
}
