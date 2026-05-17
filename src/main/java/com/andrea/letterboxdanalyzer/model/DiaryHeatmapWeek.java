package com.andrea.letterboxdanalyzer.model;

import java.util.List;
import java.util.Objects;

public class DiaryHeatmapWeek {

    private final String monthLabel;
    private final List<DiaryHeatmapCell> days;

    public DiaryHeatmapWeek(String monthLabel, List<DiaryHeatmapCell> days) {
        this.monthLabel = monthLabel;
        this.days = List.copyOf(Objects.requireNonNull(days, "days must not be null"));
    }

    public String getMonthLabel() {
        return monthLabel;
    }

    public List<DiaryHeatmapCell> getDays() {
        return days;
    }
}
