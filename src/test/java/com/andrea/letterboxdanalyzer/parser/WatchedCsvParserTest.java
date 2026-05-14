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
    void shouldParseDiaryCsvFixture() {
        try (Reader reader = fixtureReader("/fixtures/diary.csv")) {
            List<WatchedEntry> entries = parser.parse(reader);

            assertThat(entries).hasSize(3);
            assertThat(entries.get(0).getTitle()).isEqualTo("A Quiet Place");
            assertThat(entries.get(0).getReleaseYear()).isEqualTo(2018);
            assertThat(entries.get(0).getWatchedDate()).hasToString("2019-01-14");
            assertThat(entries.get(0).isRewatch()).isFalse();
            assertThat(entries.get(0).getTags()).isEmpty();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldParseRewatchAndTagsFromDiaryCsv() {
        String csv = """
                Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,Yes,"rewatch, horror night",2019-01-14
                """;

        List<WatchedEntry> entries = parser.parse(new java.io.StringReader(csv));

        assertThat(entries).hasSize(1);
        assertThat(entries.getFirst().isRewatch()).isTrue();
        assertThat(entries.getFirst().getTags()).containsExactly("rewatch", "horror night");
    }

    @Test
    void shouldRejectMissingHeader() {
        String csv = """
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14
                2019-01-25,The Killing of a Sacred Deer,2017,https://boxd.it/CAznX,5,,,2019-01-24
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("diary CSV header is missing or invalid");
    }

    @Test
    void shouldRejectInvalidHeader() {
        String csv = """
                Logged Date,Title,Release Year,Uri,Score,Rewatch,Tags,Viewed Date
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("diary CSV header is missing or invalid");
    }

    @Test
    void shouldRejectIncompleteRow() {
        String csv = """
                Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date
                2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("diary CSV row is incomplete");
    }

    private Reader fixtureReader(String path) {
        return new InputStreamReader(
                java.util.Objects.requireNonNull(getClass().getResourceAsStream(path)),
                StandardCharsets.UTF_8
        );
    }
}
