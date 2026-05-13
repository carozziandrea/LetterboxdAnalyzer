package com.andrea.letterboxdanalyzer.model;

import java.time.LocalDate;
import java.util.Objects;

public class WatchlistEntry {

    private final String title;
    private final Integer releaseYear;
    private final LocalDate addedDate;

    public WatchlistEntry(String title, Integer releaseYear, LocalDate addedDate) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.releaseYear = releaseYear;
        this.addedDate = Objects.requireNonNull(addedDate, "addedDate must not be null");
    }

    public String getTitle() {
        return title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public LocalDate getAddedDate() {
        return addedDate;
    }
}
