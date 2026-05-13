package com.andrea.letterboxdanalyzer.model;

import java.util.List;
import java.util.Objects;

public class LetterboxdDataset {

    private final List<WatchedEntry> watchedEntries;
    private final List<RatingEntry> ratingEntries;
    private final List<WatchlistEntry> watchlistEntries;

    public LetterboxdDataset(
            List<WatchedEntry> watchedEntries,
            List<RatingEntry> ratingEntries,
            List<WatchlistEntry> watchlistEntries
    ) {
        this.watchedEntries = List.copyOf(Objects.requireNonNull(watchedEntries, "watchedEntries must not be null"));
        this.ratingEntries = List.copyOf(Objects.requireNonNull(ratingEntries, "ratingEntries must not be null"));
        this.watchlistEntries = List.copyOf(Objects.requireNonNull(watchlistEntries, "watchlistEntries must not be null"));
    }

    public List<WatchedEntry> getWatchedEntries() {
        return watchedEntries;
    }

    public List<RatingEntry> getRatingEntries() {
        return ratingEntries;
    }

    public List<WatchlistEntry> getWatchlistEntries() {
        return watchlistEntries;
    }
}
