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
                Reader watchedReader = fixtureReader("/fixtures/diary.csv");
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
                Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,
                """);
        Reader ratingsReader = new java.io.StringReader("""
                Date,Name,Year,Letterboxd URI,Rating
                2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4
                """);
        Reader watchlistReader = new java.io.StringReader("""
                Date,Name,Year,Letterboxd URI
                2021-08-08,The Nest,2020,https://boxd.it/jTqq
                """);

        assertThatThrownBy(() -> service.importDataset(watchedReader, ratingsReader, watchlistReader))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("diary CSV row is incomplete");
    }

    @Test
    void shouldImportWholeDatasetFromExportPayload() {
        LetterboxdExportPayload payload = new LetterboxdExportPayload(
                """
                Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14
                2019-01-25,The Killing of a Sacred Deer,2017,https://boxd.it/CAznX,5,,,2019-01-24
                2019-02-08,A Star Is Born,2018,https://boxd.it/DnvXv,4,,,2019-02-07
                """,
                """
                Date,Name,Year,Letterboxd URI,Rating
                2023-01-03,Neon Genesis Evangelion: The End of Evangelion,1997,https://boxd.it/1GRM,5
                2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4
                2023-01-03,Guillermo del Toro's Pinocchio,2022,https://boxd.it/kjMW,4.5
                """,
                """
                Date,Name,Year,Letterboxd URI
                2021-08-08,The Nest,2020,https://boxd.it/jTqq
                2021-08-08,Da 5 Bloods,2020,https://boxd.it/lnXw
                2021-08-08,First Cow,2019,https://boxd.it/krga
                """
        );

        LetterboxdDataset dataset = service.importDataset(payload);

        assertThat(dataset.getWatchedEntries()).hasSize(3);
        assertThat(dataset.getRatingEntries()).hasSize(3);
        assertThat(dataset.getWatchlistEntries()).hasSize(3);
    }

    private Reader fixtureReader(String path) {
        return new InputStreamReader(
                java.util.Objects.requireNonNull(getClass().getResourceAsStream(path)),
                StandardCharsets.UTF_8
        );
    }
}
