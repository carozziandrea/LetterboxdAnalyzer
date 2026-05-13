package com.andrea.letterboxdanalyzer.parser;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CsvFixtureAvailabilityTest {

    @Test
    void shouldLoadWatchedFixture() {
        assertThat(getClass().getResource("/fixtures/watched.csv")).isNotNull();
    }

    @Test
    void shouldLoadRatingsFixture() {
        assertThat(getClass().getResource("/fixtures/ratings.csv")).isNotNull();
    }

    @Test
    void shouldLoadWatchlistFixture() {
        assertThat(getClass().getResource("/fixtures/watchlist.csv")).isNotNull();
    }
}
