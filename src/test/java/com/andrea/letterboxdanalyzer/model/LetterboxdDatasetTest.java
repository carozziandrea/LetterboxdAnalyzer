package com.andrea.letterboxdanalyzer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LetterboxdDatasetTest {

    @Test
    void shouldCreateDatasetWithValidLists() {
        List<WatchedEntry> watchedEntries = List.of(
                new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10))
        );
        List<RatingEntry> ratingEntries = List.of(
                new RatingEntry("La Haine", 1995, 4.5)
        );
        List<WatchlistEntry> watchlistEntries = List.of(
                new WatchlistEntry("Paris, Texas", 1984, LocalDate.of(2024, 1, 20))
        );

        LetterboxdDataset dataset = new LetterboxdDataset(watchedEntries, ratingEntries, watchlistEntries);

        assertThat(dataset.getWatchedEntries()).hasSize(1);
        assertThat(dataset.getRatingEntries()).hasSize(1);
        assertThat(dataset.getWatchlistEntries()).hasSize(1);
    }

    @Test
    void shouldRejectNullWatchedEntries() {
        assertThatThrownBy(() -> new LetterboxdDataset(null, List.of(), List.of()))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("watchedEntries must not be null");
    }

    @Test
    void shouldRejectNullRatingEntries() {
        assertThatThrownBy(() -> new LetterboxdDataset(List.of(), null, List.of()))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ratingEntries must not be null");
    }

    @Test
    void shouldRejectNullWatchlistEntries() {
        assertThatThrownBy(() -> new LetterboxdDataset(List.of(), List.of(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("watchlistEntries must not be null");
    }

    @Test
    void shouldDefensivelyCopyInputLists() {
        List<WatchedEntry> watchedEntries = new ArrayList<>();
        watchedEntries.add(new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)));

        LetterboxdDataset dataset = new LetterboxdDataset(watchedEntries, List.of(), List.of());

        watchedEntries.clear();

        assertThat(dataset.getWatchedEntries()).hasSize(1);
    }

    @Test
    void shouldExposeUnmodifiableLists() {
        LetterboxdDataset dataset = new LetterboxdDataset(List.of(), List.of(), List.of());

        assertThatThrownBy(() -> dataset.getWatchedEntries().add(
                new WatchedEntry("Heat", 1995, LocalDate.of(2024, 3, 5))
        )).isInstanceOf(UnsupportedOperationException.class);
    }
}
