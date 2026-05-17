package com.andrea.letterboxdanalyzer.model;

import java.util.List;
import java.util.Objects;

public class DiaryHeatmapYearView {

    private final int year;
    private final int watchedCount;
    private final int activeDays;
    private final String busiestDayLabel;
    private final int longestStreak;
    private final List<DiaryHeatmapWeek> weeks;

    public DiaryHeatmapYearView(
            int year,
            int watchedCount,
            int activeDays,
            String busiestDayLabel,
            int longestStreak,
            List<DiaryHeatmapWeek> weeks
    ) {
        this.year = year;
        this.watchedCount = watchedCount;
        this.activeDays = activeDays;
        this.busiestDayLabel = Objects.requireNonNull(busiestDayLabel, "busiestDayLabel must not be null");
        this.longestStreak = longestStreak;
        this.weeks = List.copyOf(Objects.requireNonNull(weeks, "weeks must not be null"));
    }

    public int getYear() {
        return year;
    }

    public int getWatchedCount() {
        return watchedCount;
    }

    public int getActiveDays() {
        return activeDays;
    }

    public String getBusiestDayLabel() {
        return busiestDayLabel;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public List<DiaryHeatmapWeek> getWeeks() {
        return weeks;
    }
}
