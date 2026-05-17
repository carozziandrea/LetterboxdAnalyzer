package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import com.andrea.letterboxdanalyzer.repository.TmdbMovieCacheRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class TmdbCacheServiceTest {

    @Autowired
    private TmdbMovieCacheRepository tmdbMovieCacheRepository;

    @Test
    void shouldPersistAndLoadMovieDetails() {
        TmdbCacheService tmdbCacheService = new TmdbCacheService(tmdbMovieCacheRepository, new ObjectMapper());

        tmdbCacheService.saveMovieDetails(
                "Heat::1995",
                "Heat",
                1995,
                new TmdbMovieDetails(170, List.of("Crime", "Drama"), "Michael Mann")
        );

        Optional<TmdbMovieDetails> loadedDetails = tmdbCacheService.findMovieDetails("Heat::1995");

        assertThat(loadedDetails).isPresent();
        assertThat(loadedDetails.get().getRuntimeMinutes()).isEqualTo(170);
        assertThat(loadedDetails.get().getGenres()).containsExactly("Crime", "Drama");
        assertThat(loadedDetails.get().getDirector()).isEqualTo("Michael Mann");
    }
}
