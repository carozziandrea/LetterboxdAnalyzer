package com.andrea.letterboxdanalyzer.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class WatchedEntry {

    private final String title;
    private final Integer releaseYear;
    private final LocalDate watchedDate;
    private final boolean rewatch;
    private final List<String> tags;

    public WatchedEntry(String title, Integer releaseYear, LocalDate watchedDate) {
        this(title, releaseYear, watchedDate, false, List.of());
    }

    public WatchedEntry(String title, Integer releaseYear, LocalDate watchedDate, boolean rewatch, List<String> tags) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.releaseYear = releaseYear;
        this.watchedDate = Objects.requireNonNull(watchedDate, "watchedDate must not be null");
        this.rewatch = rewatch;
        this.tags = List.copyOf(Objects.requireNonNull(tags, "tags must not be null"));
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

    public boolean isRewatch() {
        return rewatch;
    }

    public List<String> getTags() {
        return tags;
    }
}
