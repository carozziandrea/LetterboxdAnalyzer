package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.RatingEntry;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RatingsCsvParserTest {

    private final RatingsCsvParser parser = new RatingsCsvParser();

    @Test
    void shouldParseRatingsCsvFixture() {
        try (Reader reader = fixtureReader("/fixtures/ratings.csv")) {
            List<RatingEntry> entries = parser.parse(reader);

            assertThat(entries).hasSize(3);
            assertThat(entries.get(0).getTitle()).isEqualTo("Neon Genesis Evangelion: The End of Evangelion");
            assertThat(entries.get(0).getReleaseYear()).isEqualTo(1997);
            assertThat(entries.get(0).getRating()).isEqualTo(5.0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldRejectMissingHeader() {
        String csv = """
                2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4
                2023-01-03,Guillermo del Toro's Pinocchio,2022,https://boxd.it/kjMW,4.5
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ratings CSV header is missing or invalid");
    }

    @Test
    void shouldRejectInvalidHeader() {
        String csv = """
                Logged Date,Title,Release Year,Uri,Score
                2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ratings CSV header is missing or invalid");
    }

    @Test
    void shouldRejectIncompleteRow() {
        String csv = """
                Date,Name,Year,Letterboxd URI,Rating
                2023-01-03,The Favourite,2018,https://boxd.it/d2hI
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ratings CSV row is incomplete");
    }

    private Reader fixtureReader(String path) {
        return new InputStreamReader(
                java.util.Objects.requireNonNull(getClass().getResourceAsStream(path)),
                StandardCharsets.UTF_8
        );
    }
}
