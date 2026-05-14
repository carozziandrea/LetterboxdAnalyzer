package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InsightServiceTest {

    private final InsightService insightService = new InsightService();

    @Test
    void shouldGenerateWatchlistShameInsightUsingOldestWatchlistEntry() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of(
                        new WatchlistEntry("Heat", 1995, LocalDate.of(2024, 3, 10)),
                        new WatchlistEntry("Paris, Texas", 1984, LocalDate.of(2024, 1, 20)),
                        new WatchlistEntry("Chungking Express", 1994, LocalDate.of(2024, 2, 1))
                )
        );

        Optional<Insight> insight = insightService.generateWatchlistShameInsight(dataset);

        assertThat(insight).isPresent();
        assertThat(insight.get().getTitle()).isEqualTo("Watchlist Shame");
        assertThat(insight.get().getDescription())
                .isEqualTo("Your oldest watchlist entry is \"Paris, Texas\" from 1984, sitting there since January 20, 2024.");
    }

    @Test
    void shouldReturnEmptyWhenWatchlistIsEmpty() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Optional<Insight> insight = insightService.generateWatchlistShameInsight(dataset);

        assertThat(insight).isEmpty();
    }

    @Test
    void shouldGeneratePersonalRatingAverageInsight() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.5),
                        new RatingEntry("Drive", 2011, 4.0),
                        new RatingEntry("Perfect Blue", 1997, 5.0)
                ),
                List.of()
        );

        Optional<Insight> insight = insightService.generatePersonalRatingAverageInsight(dataset);

        assertThat(insight).isPresent();
        assertThat(insight.get().getTitle()).isEqualTo("Personal Rating Average");
        assertThat(insight.get().getDescription()).isEqualTo("Your average rating is 4.5 stars.");
    }

    @Test
    void shouldReturnEmptyWhenThereAreNoRatings() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Optional<Insight> insight = insightService.generatePersonalRatingAverageInsight(dataset);

        assertThat(insight).isEmpty();
    }

    @Test
    void shouldGenerateBestRatedYearInsight() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 3, 1)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2025, 1, 5)),
                        new WatchedEntry("Heat", 1995, LocalDate.of(2025, 2, 20))
                ),
                List.of(
                        new RatingEntry("La Haine", 1995, 4.0),
                        new RatingEntry("Drive", 2011, 4.0),
                        new RatingEntry("Perfect Blue", 1997, 5.0),
                        new RatingEntry("Heat", 1995, 4.5)
                ),
                List.of()
        );

        Optional<Insight> insight = insightService.generateBestRatedYearInsight(dataset);

        assertThat(insight).isPresent();
        assertThat(insight.get().getTitle()).isEqualTo("Best Rated Year");
        assertThat(insight.get().getDescription())
                .isEqualTo("Your highest average rated watching year was 2025 with an average rating of 4.8 stars.");
    }

    @Test
    void shouldReturnEmptyWhenThereAreNoMatchingRatingsForWatchedEntries() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 2, 10))
                ),
                List.of(),
                List.of()
        );

        Optional<Insight> insight = insightService.generateBestRatedYearInsight(dataset);

        assertThat(insight).isEmpty();
    }

    @Test
    void shouldGenerateSeasonalityInsightForCoolerMonths() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("La Haine", 1995, LocalDate.of(2024, 1, 10)),
                        new WatchedEntry("Drive", 2011, LocalDate.of(2024, 2, 15)),
                        new WatchedEntry("Heat", 1995, LocalDate.of(2024, 10, 5)),
                        new WatchedEntry("The Insider", 1999, LocalDate.of(2024, 11, 12)),
                        new WatchedEntry("Cure", 1997, LocalDate.of(2024, 9, 20)),
                        new WatchedEntry("Perfect Blue", 1997, LocalDate.of(2024, 7, 18))
                ),
                List.of(),
                List.of()
        );

        Optional<Insight> insight = insightService.generateSeasonalityInsight(dataset);

        assertThat(insight).isPresent();
        assertThat(insight.get().getTitle()).isEqualTo("Seasonality");
        assertThat(insight.get().getDescription())
                .isEqualTo("You seem to watch more films when the weather cools down. Autumn leads with 3 entries.");
    }

    @Test
    void shouldReturnEmptySeasonalityInsightWhenThereAreNoWatchedEntries() {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(),
                List.of(),
                List.of()
        );

        Optional<Insight> insight = insightService.generateSeasonalityInsight(dataset);

        assertThat(insight).isEmpty();
    }
}
