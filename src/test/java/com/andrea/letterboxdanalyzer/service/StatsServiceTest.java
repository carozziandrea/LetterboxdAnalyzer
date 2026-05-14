package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.RatingEntry;
import com.andrea.letterboxdanalyzer.model.Season;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import com.andrea.letterboxdanalyzer.model.WatchlistEntry;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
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

    @Test
    void shouldCountWatchedEntriesByMonth() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 2, 15)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Heat", 1995, LocalDate.of(2025, 1, 5))
                ),
                List.of(),
                List.of()
        );

        Map<java.time.YearMonth, Long> watchedByMonth = statsService.countWatchedByMonth(dataset);

        assertThat(watchedByMonth).containsExactly(
                Map.entry(YearMonth.of(2024, 2), 2L),
                Map.entry(YearMonth.of(2024, 3), 1L),
                Map.entry(YearMonth.of(2025, 1), 1L)
        );
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoEntriesForWatchedByMonth() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Map<YearMonth, Long> watchedByMonth = statsService.countWatchedByMonth(dataset);

        assertThat(watchedByMonth).isEmpty();
    }

    @Test
    void shouldCountWatchedEntriesByDayOfWeek() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 12)), // Monday
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 2, 19)),    // Monday
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2024, 2, 14)), // Wednesday
                        new WatchedEntry("Heat", 1995, LocalDate.of(2024, 2, 18))      // Sunday
                ),
                List.of(),
                List.of()
        );

        Map<DayOfWeek, Long> watchedByDayOfWeek = statsService.countWatchedByDayOfWeek(dataset);

        assertThat(watchedByDayOfWeek).containsExactly(
                Map.entry(DayOfWeek.MONDAY, 2L),
                Map.entry(DayOfWeek.WEDNESDAY, 1L),
                Map.entry(DayOfWeek.SUNDAY, 1L)
        );
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoEntriesForWatchedByDayOfWeek() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Map<DayOfWeek, Long> watchedByDayOfWeek = statsService.countWatchedByDayOfWeek(dataset);

        assertThat(watchedByDayOfWeek).isEmpty();
    }

    @Test
    void shouldCountRatingsDistribution() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.5),
                        new RatingEntry("Drive", 2011, 4.0),
                        new RatingEntry("Perfect Blue", 1997, 4.5),
                        new RatingEntry("Heat", 1995, 5.0)
                ),
                List.of()
        );

        Map<Double, Long> ratingsDistribution = statsService.countRatingsDistribution(dataset);

        assertThat(ratingsDistribution).containsExactly(
                Map.entry(4.0, 1L),
                Map.entry(4.5, 2L),
                Map.entry(5.0, 1L)
        );
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoRatings() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Map<Double, Long> ratingsDistribution = statsService.countRatingsDistribution(dataset);

        assertThat(ratingsDistribution).isEmpty();
    }

    @Test
    void shouldCountWatchedEntriesBySeason() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 1, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 2, 15)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2024, 4, 1)),
                        new WatchedEntry("Heat", 1995, LocalDate.of(2024, 7, 18)),
                        new WatchedEntry("The Insider", 1999, LocalDate.of(2024, 10, 5))
                ),
                List.of(),
                List.of()
        );

        Map<Season, Long> watchedBySeason =
                statsService.countWatchedBySeason(dataset);

        assertThat(watchedBySeason).containsExactly(
                Map.entry(Season.WINTER, 2L),
                Map.entry(Season.SPRING, 1L),
                Map.entry(Season.SUMMER, 1L),
                Map.entry(Season.AUTUMN, 1L)
        );
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoEntriesForWatchedBySeason() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Map<Season, Long> watchedBySeason =
                statsService.countWatchedBySeason(dataset);

        assertThat(watchedBySeason).isEmpty();
    }


}
