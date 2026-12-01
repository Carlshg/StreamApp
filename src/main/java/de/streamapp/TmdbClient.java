package de.streamapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.benmanes.caffeine.cache.*;
import java.net.URI;
import java.time.*;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
class TmdbClient {
    record Result(JsonNode body, String date) {}
    private final Cache<URI, Result> cache = Caffeine.newBuilder()
            .maximumSize(512).expireAfterWrite(Duration.ofMinutes(30)).build();
    private final RestClient http;
    private final String baseUrl;
    private final boolean enabled;

    TmdbClient(@Value("${tmdb.base-url}") String baseUrl, @Value("${tmdb.token}") String token) {
        this.baseUrl = baseUrl;
        enabled = !token.isBlank();
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(8));
        http = RestClient.builder().requestFactory(factory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token).build();
    }

    boolean enabled() { return enabled; }

    Result get(String path, Map<String, String> parameters) {
        if (!enabled) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "tmdb_unconfigured");
        var builder = UriComponentsBuilder.fromUriString(baseUrl + path);
        parameters.keySet().stream().sorted().forEach(k -> builder.queryParam(k, "{" + k + "}"));
        URI uri = builder.encode().buildAndExpand(parameters).toUri();
        return cache.get(uri, key -> {
            try {
                JsonNode body = http.get().uri(key).retrieve().body(JsonNode.class);
                if (body == null || !body.isObject()) throw new RestClientException("Invalid TMDB response");
                return new Result(body, LocalDate.now(ZoneOffset.UTC).toString());
            } catch (HttpClientErrorException.NotFound e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "movie_not_found");
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "tmdb_rate_limit");
            } catch (RestClientException e) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "tmdb_unavailable");
            }
        });
    }
}
