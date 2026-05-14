package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.RatingEntry;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import com.andrea.letterboxdanalyzer.model.WatchlistEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class StatsServiceTest {

    private final StatsService statsService = new StatsService();

    @Test
    void shouldCountWatchedEntriesByYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2025, 1, 5))
                ),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.5)
                ),
                List.of(
                        new WatchlistEntry("Heat", 1995, LocalDate.of(2024, 2, 20))
                )
        );

        Map<Integer, Long> watchedByYear = statsService.countWatchedByYear(dataset);

        assertThat(watchedByYear).containsExactly(
                Map.entry(2024, 2L),
                Map.entry(2025, 1L)
        );
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoWatchedEntries() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Map<Integer, Long> watchedByYear = statsService.countWatchedByYear(dataset);

        assertThat(watchedByYear).isEmpty();
    }
}
