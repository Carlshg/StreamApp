package de.streamapp;

import de.streamapp.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:catalog-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class StreamAppApiTest {
    @Autowired MockMvc api;
    @Autowired UserRepository users;

    @Test
    void searchAndDetailUseTheSeedCatalog() throws Exception {
        api.perform(get("/api/movies").param("q", "  WEllE  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("die-letzte-welle"));
        api.perform(get("/api/movies/blaue-stunde").param("country", "at"))
                .andExpect(jsonPath("$.offers.length()").value(1))
                .andExpect(jsonPath("$.offers[0].provider").value("Prime Video"))
                .andExpect(jsonPath("$.dataAsOf").value("2026-11-24"));
        api.perform(get("/api/movies/hinter-den-duenen").param("country", "AT"))
                .andExpect(jsonPath("$.offers").isEmpty());
        api.perform(get("/api/movies/kein-film")).andExpect(status().isNotFound());
        api.perform(get("/api/countries/XX/movies")).andExpect(status().isBadRequest());
    }

    @Test
    void countryPreviewCountsFilmsOnceAcrossProvidersAndLimitsCards() throws Exception {
        api.perform(get("/api/countries/DE/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.movies.length()").value(5));
        api.perform(get("/api/countries/US/movies")).andExpect(jsonPath("$.total").value(5));
        api.perform(get("/api/countries/AT/movies")).andExpect(jsonPath("$.total").value(5));
    }

    @Test
    void profileIsValidatedAndBelongsToTheBrowserThatCreatedIt() throws Exception {
        api.perform(get("/api/users/me")).andExpect(status().isNoContent());
        api.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
        var result = api.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Lena  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Lena"))
                .andExpect(cookie().httpOnly("streamapp_profile", true)).andReturn();
        Cookie profile = result.getResponse().getCookie("streamapp_profile");
        api.perform(put("/api/users/me").cookie(profile).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Leni\"}")).andExpect(status().isOk());
        api.perform(get("/api/users/me").cookie(profile)).andExpect(jsonPath("$.name").value("Leni"));
        api.perform(get("/api/users/me")).andExpect(status().isNoContent());
        assertThat(users.count()).isEqualTo(1);
    }
}
