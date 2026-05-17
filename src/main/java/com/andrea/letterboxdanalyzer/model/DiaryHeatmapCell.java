package com.andrea.letterboxdanalyzer.model;

import java.time.LocalDate;

public class DiaryHeatmapCell {

    private final LocalDate date;
    private final String tooltipLabel;
    private final int watchedCount;
    private final int intensityLevel;
    private final boolean inSelectedYear;

    public DiaryHeatmapCell(LocalDate date, String tooltipLabel, int watchedCount, int intensityLevel, boolean inSelectedYear) {
        this.date = date;
        this.tooltipLabel = tooltipLabel;
        this.watchedCount = watchedCount;
        this.intensityLevel = intensityLevel;
        this.inSelectedYear = inSelectedYear;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getTooltipLabel() {
        return tooltipLabel;
    }

    public int getWatchedCount() {
        return watchedCount;
    }

    public int getIntensityLevel() {
        return intensityLevel;
    }

    public boolean isInSelectedYear() {
        return inSelectedYear;
    }
}
