package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.TmdbEnrichmentSummary;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

        InMemoryTmdbCacheStore cacheStore = new InMemoryTmdbCacheStore();
        TmdbProperties properties = new TmdbProperties();
        properties.setMaxLookupEntries(40);
        TmdbEnrichmentService service = new TmdbEnrichmentService(client, cacheStore, properties);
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
        assertThat(cacheStore.entries()).containsKeys("Heat::1995", "The Insider::1999");
    }

    @Test
    void shouldUsePersistentCacheBeforeCallingTmdbClient() {
        MovieMetadataClient client = new MovieMetadataClient() {
            @Override
            public boolean isConfigured() {
                return true;
            }

            @Override
            public Optional<TmdbMovieDetails> findMovieDetails(String title, Integer releaseYear) {
                return Optional.empty();
            }
        };

        InMemoryTmdbCacheStore cacheStore = new InMemoryTmdbCacheStore();
        cacheStore.saveMovieDetails(
                "Heat::1995",
                "Heat",
                1995,
                new TmdbMovieDetails(170, List.of("Crime", "Drama"), "Michael Mann")
        );

        TmdbProperties properties = new TmdbProperties();
        properties.setMaxLookupEntries(40);
        TmdbEnrichmentService service = new TmdbEnrichmentService(client, cacheStore, properties);
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(new WatchedEntry("Heat", 1995, LocalDate.of(2024, 2, 10))),
                List.of(),
                List.of()
        );

        Optional<TmdbEnrichmentSummary> summary = service.buildSummary(dataset);

        assertThat(summary).isPresent();
        assertThat(summary.get().getMatchedEntries()).isEqualTo(1);
        assertThat(summary.get().getTotalRuntimeMinutes()).isEqualTo(170);
        assertThat(summary.get().getDirectorCounts()).containsEntry("Michael Mann", 1L);
    }

    private static final class InMemoryTmdbCacheStore implements TmdbCacheStore {

        private final Map<String, TmdbMovieDetails> entries = new HashMap<>();

        @Override
        public Optional<TmdbMovieDetails> findMovieDetails(String movieKey) {
            return Optional.ofNullable(entries.get(movieKey));
        }

        @Override
        public void saveMovieDetails(String movieKey, String title, Integer releaseYear, TmdbMovieDetails details) {
            entries.put(movieKey, details);
        }

        public Map<String, TmdbMovieDetails> entries() {
            return entries;
        }
    }
}
