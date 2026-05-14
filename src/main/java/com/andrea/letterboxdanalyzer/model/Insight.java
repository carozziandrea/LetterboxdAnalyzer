package com.andrea.letterboxdanalyzer.model;

import java.util.Objects;

public class Insight {

    private final String title;
    private final String description;

    public Insight(String title, String description) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
