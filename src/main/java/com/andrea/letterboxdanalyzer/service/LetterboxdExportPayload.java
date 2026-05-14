package com.andrea.letterboxdanalyzer.service;

import java.util.Objects;

public class LetterboxdExportPayload {

    private final String diaryCsv;
    private final String ratingsCsv;
    private final String watchlistCsv;

    public LetterboxdExportPayload(String diaryCsv, String ratingsCsv, String watchlistCsv) {
        this.diaryCsv = Objects.requireNonNull(diaryCsv, "diaryCsv must not be null");
        this.ratingsCsv = Objects.requireNonNull(ratingsCsv, "ratingsCsv must not be null");
        this.watchlistCsv = Objects.requireNonNull(watchlistCsv, "watchlistCsv must not be null");
    }

    public String getDiaryCsv() {
        return diaryCsv;
    }

    public String getRatingsCsv() {
        return ratingsCsv;
    }

    public String getWatchlistCsv() {
        return watchlistCsv;
    }
}
