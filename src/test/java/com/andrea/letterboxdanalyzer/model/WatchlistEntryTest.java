package com.andrea.letterboxdanalyzer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WatchlistEntryTest {

    @Test
    void shouldCreateWatchlistEntryWithValidValues() {
        LocalDate addedDate = LocalDate.of(2024, 1, 15);

        WatchlistEntry entry = new WatchlistEntry("Chungking Express", 1994, addedDate);

        assertThat(entry.getTitle()).isEqualTo("Chungking Express");
        assertThat(entry.getReleaseYear()).isEqualTo(1994);
        assertThat(entry.getAddedDate()).isEqualTo(addedDate);
    }

    @Test
    void shouldRejectNullTitle() {
        LocalDate addedDate = LocalDate.of(2024, 1, 15);

        assertThatThrownBy(() -> new WatchlistEntry(null, 1994, addedDate))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("title must not be null");
    }

    @Test
    void shouldRejectNullAddedDate() {
        assertThatThrownBy(() -> new WatchlistEntry("Chungking Express", 1994, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("addedDate must not be null");
    }
}
