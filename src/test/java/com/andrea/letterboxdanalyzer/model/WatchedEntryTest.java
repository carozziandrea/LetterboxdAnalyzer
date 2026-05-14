package com.andrea.letterboxdanalyzer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WatchedEntryTest {

    @Test
    void shouldCreateWatchedEntryWithValidValues() {
        LocalDate watchedDate = LocalDate.of(2024, 3, 10);

        WatchedEntry entry = new WatchedEntry("La La Land", 2016, watchedDate);

        assertThat(entry.getTitle()).isEqualTo("La La Land");
        assertThat(entry.getReleaseYear()).isEqualTo(2016);
        assertThat(entry.getWatchedDate()).isEqualTo(watchedDate);
        assertThat(entry.isRewatch()).isFalse();
        assertThat(entry.getTags()).isEmpty();
    }

    @Test
    void shouldCreateWatchedEntryWithRewatchAndTags() {
        LocalDate watchedDate = LocalDate.of(2024, 3, 10);

        WatchedEntry entry = new WatchedEntry("La La Land", 2016, watchedDate, true, List.of("musical", "favorites"));

        assertThat(entry.isRewatch()).isTrue();
        assertThat(entry.getTags()).containsExactly("musical", "favorites");
    }

    @Test
    void shouldRejectNullTitle() {
        LocalDate watchedDate = LocalDate.of(2024, 3, 10);

        assertThatThrownBy(() -> new WatchedEntry(null, 2016, watchedDate))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("title must not be null");
    }

    @Test
    void shouldRejectNullWatchedDate() {
        assertThatThrownBy(() -> new WatchedEntry("La La Land", 2016, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("watchedDate must not be null");
    }

    @Test
    void shouldRejectNullTags() {
        LocalDate watchedDate = LocalDate.of(2024, 3, 10);

        assertThatThrownBy(() -> new WatchedEntry("La La Land", 2016, watchedDate, false, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("tags must not be null");
    }
}
