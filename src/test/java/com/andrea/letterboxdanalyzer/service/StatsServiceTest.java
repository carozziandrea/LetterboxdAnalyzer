package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.DiaryYearSummary;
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
import java.util.Optional;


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
    void shouldFindAvailableDiaryYearsInAscendingOrder() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2025, 1, 10)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 11)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2025, 3, 12)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2023, 4, 13))
                ),
                List.of(),
                List.of()
        );

        List<Integer> availableYears = statsService.findAvailableDiaryYears(dataset);

        assertThat(availableYears).containsExactly(2023, 2024, 2025);
    }

    @Test
    void shouldCountWatchedEntriesByDateForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2025, 2, 12))
                ),
                List.of(),
                List.of()
        );

        Map<LocalDate, Long> watchedByDate = statsService.countWatchedByDateForYear(dataset, 2024);

        assertThat(watchedByDate).containsExactly(
                Map.entry(LocalDate.of(2024, 2, 10), 2L),
                Map.entry(LocalDate.of(2024, 2, 12), 1L)
        );
    }

    @Test
    void shouldSummarizeDiaryYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 11)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Five", 2004, LocalDate.of(2024, 2, 15)),
                        new WatchedEntry("Six", 2005, LocalDate.of(2025, 1, 1))
                ),
                List.of(),
                List.of()
        );

        DiaryYearSummary summary = statsService.summarizeDiaryYear(dataset, 2024);

        assertThat(summary.getYear()).isEqualTo(2024);
        assertThat(summary.getWatchedCount()).isEqualTo(5);
        assertThat(summary.getActiveDays()).isEqualTo(4);
        assertThat(summary.getBusiestDay()).isEqualTo(LocalDate.of(2024, 2, 10));
        assertThat(summary.getBusiestDayCount()).isEqualTo(2);
        assertThat(summary.getLongestStreak()).isEqualTo(3);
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

    @Test
    void shouldCountWatchlistEntriesByAddedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of(
                        new WatchlistEntry("The Nest", 2020, LocalDate.of(2021, 8, 8)),
                        new WatchlistEntry("Decision to Leave", 2022, LocalDate.of(2023, 4, 12)),
                        new WatchlistEntry("A Hidden Life", 2019, LocalDate.of(2023, 9, 1))
                )
        );

        Map<Integer, Long> watchlistByYear = statsService.countWatchlistByAddedYear(dataset);

        assertThat(watchlistByYear).containsExactly(
                Map.entry(2021, 1L),
                Map.entry(2023, 2L)
        );
    }

    @Test
    void shouldFindOldestWatchlistEntries() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of(
                        new WatchlistEntry("Newest", 2023, LocalDate.of(2024, 1, 10)),
                        new WatchlistEntry("Oldest", 2020, LocalDate.of(2021, 8, 8)),
                        new WatchlistEntry("Middle", 2022, LocalDate.of(2023, 4, 12))
                )
        );

        List<WatchlistEntry> oldestEntries = statsService.findOldestWatchlistEntries(dataset, 2);

        assertThat(oldestEntries).extracting(WatchlistEntry::getTitle)
                .containsExactly("Oldest", "Middle");
    }

    @Test
    void shouldCountWatchlistEntriesOlderThanThreshold() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of(
                        new WatchlistEntry("The Nest", 2020, LocalDate.of(2021, 8, 8)),
                        new WatchlistEntry("Decision to Leave", 2022, LocalDate.of(2023, 4, 12)),
                        new WatchlistEntry("Recent", 2024, LocalDate.of(2025, 3, 1))
                )
        );

        long olderThanTwoYears = statsService.countWatchlistEntriesOlderThan(dataset, 2, LocalDate.of(2026, 5, 14));

        assertThat(olderThanTwoYears).isEqualTo(2);
    }

    @Test
    void shouldAverageRatingsByWatchedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2025, 1, 5))
                ),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.0),
                        new RatingEntry("Drive", 2011, 5.0),
                        new RatingEntry("Perfect Blue", 1997, 4.5)
                ),
                List.of()
        );

        Map<Integer, Double> averagesByYear = statsService.averageRatingByWatchedYear(dataset);

        assertThat(averagesByYear).containsExactly(
                Map.entry(2024, 4.5),
                Map.entry(2025, 4.5)
        );
    }

    @Test
    void shouldAverageRatingsForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2025, 1, 5))
                ),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.0),
                        new RatingEntry("Drive", 2011, 5.0),
                        new RatingEntry("Perfect Blue", 1997, 4.5)
                ),
                List.of()
        );

        Optional<Double> averageRating = statsService.averageRatingForYear(dataset, 2024);

        assertThat(averageRating).contains(4.5);
    }

    @Test
    void shouldReturnEmptyAverageRatingForSelectedYearWithoutMatches() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10))
                ),
                List.of(),
                List.of()
        );

        Optional<Double> averageRating = statsService.averageRatingForYear(dataset, 2024);

        assertThat(averageRating).isEmpty();
    }

    @Test
    void shouldCalculatePercentageOfRatingsAtLeastThreshold() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.5),
                        new RatingEntry("Drive", 2011, 4.0),
                        new RatingEntry("Perfect Blue", 1997, 3.5),
                        new RatingEntry("Heat", 1995, 5.0)
                ),
                List.of()
        );

        double percentage = statsService.percentageOfRatingsAtLeast(dataset, 4.0);

        assertThat(percentage).isEqualTo(75.0);
    }

    @Test
    void shouldCalculatePercentageOfRatingsAtLeastThresholdForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2024, 3, 5)),
                        new WatchedEntry("Heat", 1995, LocalDate.of(2025, 1, 5))
                ),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.5),
                        new RatingEntry("Drive", 2011, 4.0),
                        new RatingEntry("Perfect Blue", 1997, 3.5),
                        new RatingEntry("Heat", 1995, 5.0)
                ),
                List.of()
        );

        double percentage = statsService.percentageOfRatingsAtLeastForYear(dataset, 2024, 4.0);

        assertThat(percentage).isEqualTo(66.66666666666667);
    }

    @Test
    void shouldFindMostWatchedMonth() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 1)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 3, 3))
                ),
                List.of(),
                List.of()
        );

        Optional<Map.Entry<YearMonth, Long>> mostWatchedMonth = statsService.findMostWatchedMonth(dataset);

        assertThat(mostWatchedMonth).isPresent();
        assertThat(mostWatchedMonth.get().getKey()).isEqualTo(YearMonth.of(2024, 2));
        assertThat(mostWatchedMonth.get().getValue()).isEqualTo(2);
    }

    @Test
    void shouldFindMostWatchedMonthForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 1)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 3, 3)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2025, 3, 4))
                ),
                List.of(),
                List.of()
        );

        Optional<Map.Entry<YearMonth, Long>> mostWatchedMonth = statsService.findMostWatchedMonthForYear(dataset, 2024);

        assertThat(mostWatchedMonth).isPresent();
        assertThat(mostWatchedMonth.get().getKey()).isEqualTo(YearMonth.of(2024, 2));
        assertThat(mostWatchedMonth.get().getValue()).isEqualTo(2);
    }

    @Test
    void shouldFindFavoriteDayOfWeek() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 19)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 14))
                ),
                List.of(),
                List.of()
        );

        Optional<Map.Entry<DayOfWeek, Long>> favoriteDayOfWeek = statsService.findFavoriteDayOfWeek(dataset);

        assertThat(favoriteDayOfWeek).isPresent();
        assertThat(favoriteDayOfWeek.get().getKey()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(favoriteDayOfWeek.get().getValue()).isEqualTo(2L);
    }

    @Test
    void shouldFindFavoriteDayOfWeekForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 19)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 14)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2025, 2, 14))
                ),
                List.of(),
                List.of()
        );

        Optional<Map.Entry<DayOfWeek, Long>> favoriteDayOfWeek = statsService.findFavoriteDayOfWeekForYear(dataset, 2024);

        assertThat(favoriteDayOfWeek).isPresent();
        assertThat(favoriteDayOfWeek.get().getKey()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(favoriteDayOfWeek.get().getValue()).isEqualTo(2L);
    }

    @Test
    void shouldFindLongestWatchedStreakAcrossDistinctDates() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 11)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 11)),
                        new WatchedEntry("Four", 2003, LocalDate.of(2024, 2, 12)),
                        new WatchedEntry("Five", 2004, LocalDate.of(2024, 2, 15))
                ),
                List.of(),
                List.of()
        );

        int longestStreak = statsService.findLongestWatchedStreak(dataset);

        assertThat(longestStreak).isEqualTo(3);
    }

    @Test
    void shouldCountRewatchesAndTaggedEntriesAndFindMostUsedTag() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 10), true, List.of("favorite", "rewatch")),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 11), false, List.of("favorite")),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 12), true, List.of())
                ),
                List.of(),
                List.of()
        );

        assertThat(statsService.countRewatches(dataset)).isEqualTo(2);
        assertThat(statsService.countTaggedDiaryEntries(dataset)).isEqualTo(2);
        assertThat(statsService.findMostUsedTag(dataset)).isPresent();
        assertThat(statsService.findMostUsedTag(dataset).get().getKey()).isEqualTo("favorite");
        assertThat(statsService.findMostUsedTag(dataset).get().getValue()).isEqualTo(2L);
    }

    @Test
    void shouldCalculateYearScopedDiaryDetails() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 2, 10), true, List.of("favorite", "rewatch")),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 2, 11), false, List.of("favorite")),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 12), true, List.of()),
                        new WatchedEntry("Four", 2003, LocalDate.of(2025, 2, 12), true, List.of("later"))
                ),
                List.of(),
                List.of()
        );

        assertThat(statsService.countRewatchesForYear(dataset, 2024)).isEqualTo(2);
        assertThat(statsService.countTaggedDiaryEntriesForYear(dataset, 2024)).isEqualTo(2);
        assertThat(statsService.findMostUsedTagForYear(dataset, 2024)).isPresent();
        assertThat(statsService.findMostUsedTagForYear(dataset, 2024).get().getKey()).isEqualTo("favorite");
        assertThat(statsService.findMostUsedTagForYear(dataset, 2024).get().getValue()).isEqualTo(2L);
    }

    @Test
    void shouldCalculateActiveDayRatioForSelectedYear() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("One", 2000, LocalDate.of(2024, 1, 10)),
                        new WatchedEntry("Two", 2001, LocalDate.of(2024, 1, 10)),
                        new WatchedEntry("Three", 2002, LocalDate.of(2024, 2, 12))
                ),
                List.of(),
                List.of()
        );

        double activeDayRatio = statsService.activeDayRatioForYear(dataset, 2024);

        assertThat(activeDayRatio).isEqualTo(2.0 / 366.0);
    }

}
