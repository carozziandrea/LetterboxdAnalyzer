package com.andrea.letterboxdanalyzer.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LetterboxdExportPayloadTest {

    @Test
    void shouldCreatePayloadWithValidCsvContents() {
        LetterboxdExportPayload payload = new LetterboxdExportPayload(
                "watched content",
                "ratings content",
                "watchlist content"
        );

        assertThat(payload.getWatchedCsv()).isEqualTo("watched content");
        assertThat(payload.getRatingsCsv()).isEqualTo("ratings content");
        assertThat(payload.getWatchlistCsv()).isEqualTo("watchlist content");
    }

    @Test
    void shouldRejectNullWatchedCsv() {
        assertThatThrownBy(() -> new LetterboxdExportPayload(null, "ratings", "watchlist"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("watchedCsv must not be null");
    }

    @Test
    void shouldRejectNullRatingsCsv() {
        assertThatThrownBy(() -> new LetterboxdExportPayload("watched", null, "watchlist"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ratingsCsv must not be null");
    }

    @Test
    void shouldRejectNullWatchlistCsv() {
        assertThatThrownBy(() -> new LetterboxdExportPayload("watched", "ratings", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("watchlistCsv must not be null");
    }
}
