package com.andrea.letterboxdanalyzer.model;

import java.util.Objects;

public class DiaryYearContextView {

    private final int year;
    private final String averageRatingLabel;
    private final String highRatingPercentageLabel;
    private final String busiestMonthLabel;
    private final String favoriteDayLabel;
    private final long rewatchCount;
    private final long taggedEntriesCount;
    private final String mostUsedTag;
    private final String activeDayRatioLabel;

    public DiaryYearContextView(
            int year,
            String averageRatingLabel,
            String highRatingPercentageLabel,
            String busiestMonthLabel,
            String favoriteDayLabel,
            long rewatchCount,
            long taggedEntriesCount,
            String mostUsedTag,
            String activeDayRatioLabel
    ) {
        this.year = year;
        this.averageRatingLabel = Objects.requireNonNull(averageRatingLabel, "averageRatingLabel must not be null");
        this.highRatingPercentageLabel = Objects.requireNonNull(highRatingPercentageLabel, "highRatingPercentageLabel must not be null");
        this.busiestMonthLabel = Objects.requireNonNull(busiestMonthLabel, "busiestMonthLabel must not be null");
        this.favoriteDayLabel = Objects.requireNonNull(favoriteDayLabel, "favoriteDayLabel must not be null");
        this.rewatchCount = rewatchCount;
        this.taggedEntriesCount = taggedEntriesCount;
        this.mostUsedTag = Objects.requireNonNull(mostUsedTag, "mostUsedTag must not be null");
        this.activeDayRatioLabel = Objects.requireNonNull(activeDayRatioLabel, "activeDayRatioLabel must not be null");
    }

    public int getYear() {
        return year;
    }

    public String getAverageRatingLabel() {
        return averageRatingLabel;
    }

    public String getHighRatingPercentageLabel() {
        return highRatingPercentageLabel;
    }

    public String getBusiestMonthLabel() {
        return busiestMonthLabel;
    }

    public String getFavoriteDayLabel() {
        return favoriteDayLabel;
    }

    public long getRewatchCount() {
        return rewatchCount;
    }

    public long getTaggedEntriesCount() {
        return taggedEntriesCount;
    }

    public String getMostUsedTag() {
        return mostUsedTag;
    }

    public String getActiveDayRatioLabel() {
        return activeDayRatioLabel;
    }
}
