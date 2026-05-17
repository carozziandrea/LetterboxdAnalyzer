package com.andrea.letterboxdanalyzer.model;

import java.time.LocalDate;

public class DiaryYearSummary {

    private final int year;
    private final int watchedCount;
    private final int activeDays;
    private final LocalDate busiestDay;
    private final long busiestDayCount;
    private final int longestStreak;

    public DiaryYearSummary(
            int year,
            int watchedCount,
            int activeDays,
            LocalDate busiestDay,
            long busiestDayCount,
            int longestStreak
    ) {
        this.year = year;
        this.watchedCount = watchedCount;
        this.activeDays = activeDays;
        this.busiestDay = busiestDay;
        this.busiestDayCount = busiestDayCount;
        this.longestStreak = longestStreak;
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

    public LocalDate getBusiestDay() {
        return busiestDay;
    }

    public long getBusiestDayCount() {
        return busiestDayCount;
    }

    public int getLongestStreak() {
        return longestStreak;
    }
}
