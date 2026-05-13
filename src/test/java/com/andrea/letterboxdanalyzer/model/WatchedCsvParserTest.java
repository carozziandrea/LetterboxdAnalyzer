package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WatchedCsvParserTest {

    private final WatchedCsvParser parser = new WatchedCsvParser();

    @Test
    void shouldParseWatchedCsvFixture() {
        try (Reader reader = fixtureReader("/fixtures/watched.csv")) {
            List<WatchedEntry> entries = parser.parse(reader);

            assertThat(entries).hasSize(3);
            assertThat(entries.get(0).getTitle()).isEqualTo("La Haine");
            assertThat(entries.get(0).getReleaseYear()).isEqualTo(1995);
            assertThat(entries.get(0).getWatchedDate()).hasToString("2024-02-10");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldRejectMissingHeader() {
        String csv = """
                La Haine,1995,2024-02-10
                Drive,2011,2024-03-01
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watched CSV header is missing or invalid");
    }

    @Test
    void shouldRejectInvalidHeader() {
        String csv = """
                Title,Release Year,Date
                La Haine,1995,2024-02-10
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("watched CSV header is missing or invalid");
    }

    @Test
    void shouldRejectIncompleteRow() {
        String csv = """
                Name,Year,Watched Date
                La Haine,1995
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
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
