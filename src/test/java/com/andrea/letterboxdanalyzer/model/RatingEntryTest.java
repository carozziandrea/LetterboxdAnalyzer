package com.andrea.letterboxdanalyzer.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RatingEntryTest {

    @Test
    void shouldCreateRatingEntryWithValidValues() {
        RatingEntry entry = new RatingEntry("Perfect Blue", 1997, 4.5);

        assertThat(entry.getTitle()).isEqualTo("Perfect Blue");
        assertThat(entry.getReleaseYear()).isEqualTo(1997);
        assertThat(entry.getRating()).isEqualTo(4.5);
    }

    @Test
    void shouldRejectNullTitle() {
        assertThatThrownBy(() -> new RatingEntry(null, 1997, 4.5))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("title must not be null");
    }

    @Test
    void shouldRejectRatingBelowMinimum() {
        assertThatThrownBy(() -> new RatingEntry("Perfect Blue", 1997, 0.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rating must be between 0.5 and 5.0");
    }

    @Test
    void shouldRejectRatingAboveMaximum() {
        assertThatThrownBy(() -> new RatingEntry("Perfect Blue", 1997, 5.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rating must be between 0.5 and 5.0");
    }
}
