package com.andrea.letterboxdanalyzer.model;

import java.time.LocalDate;
import java.util.Objects;

public class WatchedEntry {

    private final String title;
    private final Integer releaseYear;
    private final LocalDate watchedDate;

    public WatchedEntry(String title, Integer releaseYear, LocalDate watchedDate) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.releaseYear = releaseYear;
        this.watchedDate = Objects.requireNonNull(watchedDate, "watchedDate must not be null");
    }

    public String getTitle() {
        return title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public LocalDate getWatchedDate() {
        return watchedDate;
    }
}
