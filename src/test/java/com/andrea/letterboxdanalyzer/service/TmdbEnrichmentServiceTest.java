package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.TmdbEnrichmentSummary;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TmdbEnrichmentServiceTest {

    @Test
    void shouldBuildRuntimeGenreAndDirectorSummary() {
        MovieMetadataClient client = new MovieMetadataClient() {
            @Override
            public boolean isConfigured() {
                return true;
            }

            @Override
            public Optional<TmdbMovieDetails> findMovieDetails(String title, Integer releaseYear) {
                return switch (title) {
                    case "Heat" -> Optional.of(new TmdbMovieDetails(170, List.of("Crime", "Drama"), "Michael Mann"));
                    case "The Insider" -> Optional.of(new TmdbMovieDetails(158, List.of("Drama", "Thriller"), "Michael Mann"));
                    default -> Optional.empty();
                };
            }
        };

        TmdbProperties properties = new TmdbProperties();
        properties.setMaxLookupEntries(40);
        TmdbEnrichmentService service = new TmdbEnrichmentService(client, properties);
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new WatchedEntry("Heat", 1995, LocalDate.of(2024, 2, 10)),
                        new WatchedEntry("The Insider", 1999, LocalDate.of(2024, 2, 11)),
                        new WatchedEntry("Unknown", 2024, LocalDate.of(2024, 2, 12))
                ),
                List.of(),
                List.of()
        );

        Optional<TmdbEnrichmentSummary> summary = service.buildSummary(dataset);

        assertThat(summary).isPresent();
        assertThat(summary.get().getInspectedEntries()).isEqualTo(3);
        assertThat(summary.get().getTotalCandidateEntries()).isEqualTo(3);
        assertThat(summary.get().getMatchedEntries()).isEqualTo(2);
        assertThat(summary.get().getTotalRuntimeMinutes()).isEqualTo(328);
        assertThat(summary.get().getGenreCounts()).containsEntry("Drama", 2L);
        assertThat(summary.get().getDirectorCounts()).containsEntry("Michael Mann", 2L);
    }
}
