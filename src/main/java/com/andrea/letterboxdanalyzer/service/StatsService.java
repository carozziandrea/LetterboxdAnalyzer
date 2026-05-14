package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.RatingEntry;
import com.andrea.letterboxdanalyzer.model.Season;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;

import java.time.DayOfWeek;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class StatsService {

    public Map<Integer, Long> countWatchedByYear(LetterboxdDataset dataset) {
        Map<Integer, Long> watchedByYear = new TreeMap<>();

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            int year = entry.getWatchedDate().getYear();
            watchedByYear.put(year, watchedByYear.getOrDefault(year, 0L) + 1);
        }

        return watchedByYear;
    }

    public Map<YearMonth, Long> countWatchedByMonth(LetterboxdDataset dataset) {
        Map<YearMonth, Long> watchedByMonth = new TreeMap<>();

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            YearMonth yearMonth = YearMonth.from(entry.getWatchedDate());
            watchedByMonth.put(yearMonth, watchedByMonth.getOrDefault(yearMonth, 0L) + 1);
        }

        return watchedByMonth;
    }

    public Map<DayOfWeek, Long> countWatchedByDayOfWeek(LetterboxdDataset dataset) {
        Map<DayOfWeek, Long> watchedByDayOfWeek = new EnumMap<>(DayOfWeek.class);

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            DayOfWeek dayOfWeek = entry.getWatchedDate().getDayOfWeek();
            watchedByDayOfWeek.put(dayOfWeek, watchedByDayOfWeek.getOrDefault(dayOfWeek, 0L) + 1);
        }

        return watchedByDayOfWeek;
    }

    public Map<Double, Long> countRatingsDistribution(LetterboxdDataset dataset) {
        Map<Double, Long> ratingsDistribution = new TreeMap<>();

        for (RatingEntry entry : dataset.getRatingEntries()) {
            double rating = entry.getRating();
            ratingsDistribution.put(rating, ratingsDistribution.getOrDefault(rating, 0L) + 1);
        }

        return ratingsDistribution;
    }

    public Map<Season, Long> countWatchedBySeason(LetterboxdDataset dataset) {
        Map<Season, Long> watchedBySeason = new EnumMap<>(Season.class);

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            Season season = toSeason(entry.getWatchedDate().getMonthValue());
            watchedBySeason.put(season, watchedBySeason.getOrDefault(season, 0L) + 1);
        }

        return watchedBySeason;
    }

    private Season toSeason(int month) {
        return switch (month) {
            case 12, 1, 2 -> Season.WINTER;
            case 3, 4, 5 -> Season.SPRING;
            case 6, 7, 8 -> Season.SUMMER;
            case 9, 10, 11 -> Season.AUTUMN;
            default -> throw new IllegalArgumentException("Invalid month: " + month);
        };
    }

}
