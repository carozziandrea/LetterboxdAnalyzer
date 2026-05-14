package com.andrea.letterboxdanalyzer.service;

import java.util.Objects;

public class LetterboxdExportPayload {

    private final String watchedCsv;
    private final String ratingsCsv;
    private final String watchlistCsv;

    public LetterboxdExportPayload(String watchedCsv, String ratingsCsv, String watchlistCsv) {
        this.watchedCsv = Objects.requireNonNull(watchedCsv, "watchedCsv must not be null");
        this.ratingsCsv = Objects.requireNonNull(ratingsCsv, "ratingsCsv must not be null");
        this.watchlistCsv = Objects.requireNonNull(watchlistCsv, "watchlistCsv must not be null");
    }

    public String getWatchedCsv() {
        return watchedCsv;
    }

    public String getRatingsCsv() {
        return ratingsCsv;
    }

    public String getWatchlistCsv() {
        return watchlistCsv;
    }
}
