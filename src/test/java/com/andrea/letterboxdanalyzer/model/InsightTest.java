package com.andrea.letterboxdanalyzer.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InsightTest {

    @Test
    void shouldCreateInsightWithValidValues() {
        Insight insight = new Insight(
                "Watchlist Shame",
                "Your oldest watchlist entry is Paris, Texas."
        );

        assertThat(insight.getTitle()).isEqualTo("Watchlist Shame");
        assertThat(insight.getDescription()).isEqualTo("Your oldest watchlist entry is Paris, Texas.");
    }

    @Test
    void shouldRejectNullTitle() {
        assertThatThrownBy(() -> new Insight(null, "Description"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("title must not be null");
    }

    @Test
    void shouldRejectNullDescription() {
        assertThatThrownBy(() -> new Insight("Title", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("description must not be null");
    }
}
