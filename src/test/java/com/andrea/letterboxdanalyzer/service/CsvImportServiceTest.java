package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.parser.RatingsCsvParser;
import com.andrea.letterboxdanalyzer.parser.WatchedCsvParser;
import com.andrea.letterboxdanalyzer.parser.WatchlistCsvParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvImportServiceTest {

    private final CsvImportService service = new CsvImportService(
            new WatchedCsvParser(),
            new RatingsCsvParser(),
            new WatchlistCsvParser()
    );

    @Test
    void shouldImportWholeDatasetFromAllCsvReaders() {
        try (
                Reader watchedReader = fixtureReader("/fixtures/watched.csv");
                Reader ratingsReader = fixtureReader("/fixtures/ratings.csv");
                Reader watchlistReader = fixtureReader("/fixtures/watchlist.csv")
        ) {
            LetterboxdDataset dataset = service.importDataset(watchedReader, ratingsReader, watchlistReader);

            assertThat(dataset.getWatchedEntries()).hasSize(3);
            assertThat(dataset.getRatingEntries()).hasSize(3);
            assertThat(dataset.getWatchlistEntries()).hasSize(3);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldPropagateParserFailureWhenWatchedCsvIsInvalid() {
        Reader watchedReader = new java.io.StringReader("""
                Name,Year,Watched Date
                La Haine,1995
                """);
        Reader ratingsReader = new java.io.StringReader("""
                Name,Year,Rating
                La Haine,1995,4.5
                """);
        Reader watchlistReader = new java.io.StringReader("""
                Name,Year,Added Date
                Chungking Express,1994,2024-02-01
                """);

        assertThatThrownBy(() -> service.importDataset(watchedReader, ratingsReader, watchlistReader))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watched CSV row is incomplete");
    }

    private Reader fixtureReader(String path) {
        return new InputStreamReader(
                java.util.Objects.requireNonNull(getClass().getResourceAsStream(path)),
                StandardCharsets.UTF_8
        );
    }
}
