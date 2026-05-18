package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.DiaryYearSummary;
import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.RatingEntry;
import com.andrea.letterboxdanalyzer.model.Season;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import com.andrea.letterboxdanalyzer.model.WatchlistEntry;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class StatsService {

    public List<Integer> findAvailableDiaryYears(LetterboxdDataset dataset) {
        return dataset.getWatchedEntries().stream()
                .map(entry -> entry.getWatchedDate().getYear())
                .distinct()
                .sorted()
                .toList();
    }

    public Map<LocalDate, Long> countWatchedByDateForYear(LetterboxdDataset dataset, int year) {
        Map<LocalDate, Long> watchedByDate = new TreeMap<>();

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            if (entry.getWatchedDate().getYear() != year) {
                continue;
            }

            LocalDate watchedDate = entry.getWatchedDate();
            watchedByDate.put(watchedDate, watchedByDate.getOrDefault(watchedDate, 0L) + 1);
        }

        return watchedByDate;
    }

    public DiaryYearSummary summarizeDiaryYear(LetterboxdDataset dataset, int year) {
        Map<LocalDate, Long> watchedByDate = countWatchedByDateForYear(dataset, year);
        int watchedCount = watchedByDate.values().stream()
                .mapToInt(Long::intValue)
                .sum();
        int activeDays = watchedByDate.size();
        Map.Entry<LocalDate, Long> busiestDay = watchedByDate.entrySet().stream()
                .max(Map.Entry.<LocalDate, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .orElse(null);

        return new DiaryYearSummary(
                year,
                watchedCount,
                activeDays,
                busiestDay != null ? busiestDay.getKey() : null,
                busiestDay != null ? busiestDay.getValue() : 0,
                findLongestWatchedStreakForYear(dataset, year)
        );
    }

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

    public Map<Integer, Long> countWatchlistByAddedYear(LetterboxdDataset dataset) {
        Map<Integer, Long> watchlistByYear = new TreeMap<>();

        for (WatchlistEntry entry : dataset.getWatchlistEntries()) {
            int year = entry.getAddedDate().getYear();
            watchlistByYear.put(year, watchlistByYear.getOrDefault(year, 0L) + 1);
        }

        return watchlistByYear;
    }

    public List<WatchlistEntry> findOldestWatchlistEntries(LetterboxdDataset dataset, int limit) {
        return dataset.getWatchlistEntries().stream()
                .sorted(Comparator.comparing(WatchlistEntry::getAddedDate))
                .limit(limit)
                .toList();
    }

    public long countWatchlistEntriesOlderThan(LetterboxdDataset dataset, int years, LocalDate today) {
        LocalDate threshold = today.minusYears(years);

        return dataset.getWatchlistEntries().stream()
                .filter(entry -> entry.getAddedDate().isBefore(threshold))
                .count();
    }

    public Map<Integer, Double> averageRatingByWatchedYear(LetterboxdDataset dataset) {
        Map<Integer, List<Double>> ratingsByYear = new TreeMap<>();
        Map<String, Double> ratingsByMovieKey = ratingsByMovieKey(dataset);

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            Double rating = ratingsByMovieKey.get(movieKey(entry.getTitle(), entry.getReleaseYear()));
            if (rating != null) {
                int watchedYear = entry.getWatchedDate().getYear();
                ratingsByYear.computeIfAbsent(watchedYear, ignored -> new ArrayList<>()).add(rating);
            }
        }

        Map<Integer, Double> averagesByYear = new TreeMap<>();
        for (Map.Entry<Integer, List<Double>> entry : ratingsByYear.entrySet()) {
            double average = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElseThrow();
            averagesByYear.put(entry.getKey(), average);
        }

        return averagesByYear;
    }

    public Optional<Double> averageRatingForYear(LetterboxdDataset dataset, int year) {
        List<Double> ratingsForYear = ratingsForWatchedYear(dataset, year);
        if (ratingsForYear.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(ratingsForYear.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElseThrow());
    }

    public double percentageOfRatingsAtLeast(LetterboxdDataset dataset, double threshold) {
        if (dataset.getRatingEntries().isEmpty()) {
            return 0.0;
        }

        long matchingRatings = dataset.getRatingEntries().stream()
                .filter(entry -> entry.getRating() >= threshold)
                .count();

        return (matchingRatings * 100.0) / dataset.getRatingEntries().size();
    }

    public double percentageOfRatingsAtLeastForYear(LetterboxdDataset dataset, int year, double threshold) {
        List<Double> ratingsForYear = ratingsForWatchedYear(dataset, year);
        if (ratingsForYear.isEmpty()) {
            return 0.0;
        }

        long matchingRatings = ratingsForYear.stream()
                .filter(rating -> rating >= threshold)
                .count();

        return (matchingRatings * 100.0) / ratingsForYear.size();
    }

    public Optional<Map.Entry<YearMonth, Long>> findMostWatchedMonth(LetterboxdDataset dataset) {
        return countWatchedByMonth(dataset).entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<YearMonth, Long>> findMostWatchedMonthForYear(LetterboxdDataset dataset, int year) {
        return countWatchedByMonth(dataset).entrySet().stream()
                .filter(entry -> entry.getKey().getYear() == year)
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<DayOfWeek, Long>> findFavoriteDayOfWeek(LetterboxdDataset dataset) {
        return countWatchedByDayOfWeek(dataset).entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<DayOfWeek, Long>> findFavoriteDayOfWeekForYear(LetterboxdDataset dataset, int year) {
        Map<DayOfWeek, Long> watchedByDayOfWeek = new EnumMap<>(DayOfWeek.class);

        for (WatchedEntry entry : watchedEntriesForYear(dataset, year)) {
            DayOfWeek dayOfWeek = entry.getWatchedDate().getDayOfWeek();
            watchedByDayOfWeek.put(dayOfWeek, watchedByDayOfWeek.getOrDefault(dayOfWeek, 0L) + 1);
        }

        return watchedByDayOfWeek.entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    public int findLongestWatchedStreak(LetterboxdDataset dataset) {
        return findLongestStreak(dataset.getWatchedEntries().stream()
                .map(WatchedEntry::getWatchedDate)
                .sorted()
                .distinct()
                .toList());
    }

    public int findLongestWatchedStreakForYear(LetterboxdDataset dataset, int year) {
        List<LocalDate> watchedDates = dataset.getWatchedEntries().stream()
                .map(WatchedEntry::getWatchedDate)
                .filter(date -> date.getYear() == year)
                .sorted()
                .distinct()
                .toList();

        return findLongestStreak(watchedDates);
    }

    private int findLongestStreak(List<LocalDate> watchedDates) {
        if (watchedDates.isEmpty()) {
            return 0;
        }

        int longestStreak = 1;
        int currentStreak = 1;

        for (int index = 1; index < watchedDates.size(); index++) {
            LocalDate previousDate = watchedDates.get(index - 1);
            LocalDate currentDate = watchedDates.get(index);

            if (previousDate.plusDays(1).equals(currentDate)) {
                currentStreak++;
                longestStreak = Math.max(longestStreak, currentStreak);
            } else {
                currentStreak = 1;
            }
        }

        return longestStreak;
    }

    public long countRewatches(LetterboxdDataset dataset) {
        return dataset.getWatchedEntries().stream()
                .filter(WatchedEntry::isRewatch)
                .count();
    }

    public long countRewatchesForYear(LetterboxdDataset dataset, int year) {
        return watchedEntriesForYear(dataset, year).stream()
                .filter(WatchedEntry::isRewatch)
                .count();
    }

    public long countTaggedDiaryEntries(LetterboxdDataset dataset) {
        return dataset.getWatchedEntries().stream()
                .filter(entry -> !entry.getTags().isEmpty())
                .count();
    }

    public long countTaggedDiaryEntriesForYear(LetterboxdDataset dataset, int year) {
        return watchedEntriesForYear(dataset, year).stream()
                .filter(entry -> !entry.getTags().isEmpty())
                .count();
    }

    public Optional<Map.Entry<String, Long>> findMostUsedTag(LetterboxdDataset dataset) {
        return findMostUsedTag(dataset.getWatchedEntries());
    }

    public Optional<Map.Entry<String, Long>> findMostUsedTagForYear(LetterboxdDataset dataset, int year) {
        return findMostUsedTag(watchedEntriesForYear(dataset, year));
    }

    public double activeDayRatioForYear(LetterboxdDataset dataset, int year) {
        int activeDays = countWatchedByDateForYear(dataset, year).size();
        return activeDays / (double) Year.of(year).length();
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

    private String movieKey(String title, Integer releaseYear) {
        return title + "::" + releaseYear;
    }

    private List<WatchedEntry> watchedEntriesForYear(LetterboxdDataset dataset, int year) {
        return dataset.getWatchedEntries().stream()
                .filter(entry -> entry.getWatchedDate().getYear() == year)
                .toList();
    }

    private List<Double> ratingsForWatchedYear(LetterboxdDataset dataset, int year) {
        Map<String, Double> ratingsByMovieKey = ratingsByMovieKey(dataset);
        List<Double> ratingsForYear = new ArrayList<>();

        for (WatchedEntry entry : watchedEntriesForYear(dataset, year)) {
            Double rating = ratingsByMovieKey.get(movieKey(entry.getTitle(), entry.getReleaseYear()));
            if (rating != null) {
                ratingsForYear.add(rating);
            }
        }

        return ratingsForYear;
    }

    private Map<String, Double> ratingsByMovieKey(LetterboxdDataset dataset) {
        Map<String, Double> ratingsByMovieKey = new HashMap<>();

        for (RatingEntry entry : dataset.getRatingEntries()) {
            ratingsByMovieKey.put(movieKey(entry.getTitle(), entry.getReleaseYear()), entry.getRating());
        }

        return ratingsByMovieKey;
    }

    private Optional<Map.Entry<String, Long>> findMostUsedTag(List<WatchedEntry> watchedEntries) {
        Map<String, Long> tagFrequency = new HashMap<>();

        for (WatchedEntry entry : watchedEntries) {
            for (String tag : new HashSet<>(entry.getTags())) {
                tagFrequency.put(tag, tagFrequency.getOrDefault(tag, 0L) + 1);
            }
        }

        return tagFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

}
