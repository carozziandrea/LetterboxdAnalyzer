package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.WatchlistEntry;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WatchlistCsvParserTest {

    private final WatchlistCsvParser parser = new WatchlistCsvParser();

    @Test
    void shouldParseWatchlistCsvFixture() {
        try (Reader reader = fixtureReader("/fixtures/watchlist.csv")) {
            List<WatchlistEntry> entries = parser.parse(reader);

            assertThat(entries).hasSize(3);
            assertThat(entries.get(0).getTitle()).isEqualTo("The Nest");
            assertThat(entries.get(0).getReleaseYear()).isEqualTo(2020);
            assertThat(entries.get(0).getAddedDate()).hasToString("2021-08-08");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldRejectMissingHeader() {
        String csv = """
                2021-08-08,The Nest,2020,https://boxd.it/jTqq
                2021-08-08,Da 5 Bloods,2020,https://boxd.it/lnXw
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watchlist CSV header is missing or invalid");
    }

    @Test
    void shouldRejectInvalidHeader() {
        String csv = """
                Added,Title,Release Year,Uri
                2021-08-08,The Nest,2020,https://boxd.it/jTqq
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watchlist CSV header is missing or invalid");
    }

    @Test
    void shouldRejectIncompleteRow() {
        String csv = """
                Date,Name,Year,Letterboxd URI
                2021-08-08,The Nest,2020
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watchlist CSV row is incomplete");
    }

    private Reader fixtureReader(String path) {
        return new InputStreamReader(
                java.util.Objects.requireNonNull(getClass().getResourceAsStream(path)),
                StandardCharsets.UTF_8
        );
    }
}
