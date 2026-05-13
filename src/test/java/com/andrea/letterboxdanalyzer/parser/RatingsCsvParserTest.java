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
            assertThat(entries.get(0).getTitle()).isEqualTo("La Haine");
            assertThat(entries.get(0).getReleaseYear()).isEqualTo(1995);
            assertThat(entries.get(0).getRating()).isEqualTo(4.5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldRejectMissingHeader() {
        String csv = """
                La Haine,1995,4.5
                Drive,2011,4.0
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ratings CSV header is missing or invalid");
    }

    @Test
    void shouldRejectInvalidHeader() {
        String csv = """
                Title,Release Year,Score
                La Haine,1995,4.5
                """;

        assertThatThrownBy(() -> parser.parse(new java.io.StringReader(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ratings CSV header is missing or invalid");
    }

    @Test
    void shouldRejectIncompleteRow() {
        String csv = """
                Name,Year,Rating
                La Haine,1995
                """;;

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
