package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.*;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.*;

@Service
public class InsightService {

    private static final DateTimeFormatter LONG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("MMMM dd, uuuu", Locale.ENGLISH);

    public Optional<Insight> generateWatchlistShameInsight(LetterboxdDataset dataset) {
        return dataset.getWatchlistEntries().stream()
                .min(Comparator.comparing(WatchlistEntry::getAddedDate))
                .map(oldestEntry -> new Insight(
                        "Watchlist Shame",
                        "Your oldest watchlist entry is \"%s\" from %s, sitting there since %s."
                                .formatted(
                                        oldestEntry.getTitle(),
                                        oldestEntry.getReleaseYear(),
                                        oldestEntry.getAddedDate().format(LONG_DATE_FORMATTER)
                                )
                ));
    }

    public Optional<Insight> generatePersonalRatingAverageInsight(LetterboxdDataset dataset) {
        if (dataset.getRatingEntries().isEmpty()) {
            return Optional.empty();
        }

        double averageRating = dataset.getRatingEntries().stream()
                .mapToDouble(RatingEntry::getRating)
                .average()
                .orElseThrow();

        String formattedAverage = String.format(Locale.US, "%.1f", averageRating);

        return Optional.of(new Insight(
                "Personal Rating Average",
                "Your average rating is %s stars.".formatted(formattedAverage)
        ));
    }

    public Optional<Insight> generateBestRatedYearInsight(LetterboxdDataset dataset) {
        Map<String, Double> ratingsByMovieKey = new HashMap<>();

        for (RatingEntry ratingEntry : dataset.getRatingEntries()) {
            ratingsByMovieKey.put(movieKey(ratingEntry.getTitle(), ratingEntry.getReleaseYear()), ratingEntry.getRating());
        }

        Map<Integer, List<Double>> ratingsByWatchedYear = new HashMap<>();

        for (WatchedEntry watchedEntry : dataset.getWatchedEntries()) {
            String movieKey = movieKey(watchedEntry.getTitle(), watchedEntry.getReleaseYear());
            Double rating = ratingsByMovieKey.get(movieKey);

            if (rating != null) {
                int watchedYear = watchedEntry.getWatchedDate().getYear();
                ratingsByWatchedYear.computeIfAbsent(watchedYear, ignored -> new java.util.ArrayList<>()).add(rating);
            }
        }

        return ratingsByWatchedYear.entrySet().stream()
                .map(entry -> new AbstractMap.SimpleEntry<>(
                        entry.getKey(),
                        entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElseThrow()
                ))
                .max(Map.Entry.comparingByValue())
                .map(bestYear -> {
                    String formattedAverage = String.format(Locale.US, "%.1f", bestYear.getValue());

                    return new Insight(
                            "Best Rated Year",
                            "Your highest average rated watching year was %d with an average rating of %s stars."
                                    .formatted(bestYear.getKey(), formattedAverage)
                    );
                });
    }

    public Optional<Insight> generateSeasonalityInsight(LetterboxdDataset dataset) {
        if (dataset.getWatchedEntries().isEmpty()) {
            return Optional.empty();
        }

        Map<Season, Long> watchedBySeason = new EnumMap<>(Season.class);
        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            Season season = toSeason(entry.getWatchedDate().getMonthValue());
            watchedBySeason.put(season, watchedBySeason.getOrDefault(season, 0L) + 1);
        }

        Season dominantSeason = watchedBySeason.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseThrow();

        long dominantSeasonCount = watchedBySeason.get(dominantSeason);
        long coldWeatherCount = watchedBySeason.getOrDefault(Season.AUTUMN, 0L)
                + watchedBySeason.getOrDefault(Season.WINTER, 0L);
        long warmWeatherCount = watchedBySeason.getOrDefault(Season.SPRING, 0L)
                + watchedBySeason.getOrDefault(Season.SUMMER, 0L);

        String description = coldWeatherCount > warmWeatherCount
                ? "You seem to watch more films when the weather cools down. %s leads with %d entries."
                : "You seem to watch more films in brighter months. %s leads with %d entries.";

        return Optional.of(new Insight(
                "Seasonality",
                description.formatted(toDisplayName(dominantSeason), dominantSeasonCount)
        ));
    }

    public Optional<Insight> generateWatchlistBacklogInsight(LetterboxdDataset dataset, LocalDate today) {
        if (dataset.getWatchlistEntries().isEmpty()) {
            return Optional.empty();
        }

        long olderThanThreeYears = dataset.getWatchlistEntries().stream()
                .filter(entry -> entry.getAddedDate().isBefore(today.minusYears(3)))
                .count();

        if (olderThanThreeYears == 0) {
            return Optional.empty();
        }

        return Optional.of(new Insight(
                "Watchlist Backlog",
                "You still have %d watchlist %s from more than three years ago."
                        .formatted(olderThanThreeYears, olderThanThreeYears == 1 ? "entry" : "entries")
        ));
    }

    public Optional<Insight> generateRatingBehaviorInsight(LetterboxdDataset dataset) {
        if (dataset.getRatingEntries().isEmpty()) {
            return Optional.empty();
        }

        double averageRating = dataset.getRatingEntries().stream()
                .mapToDouble(RatingEntry::getRating)
                .average()
                .orElseThrow();

        long ratingsAtLeastFour = dataset.getRatingEntries().stream()
                .filter(entry -> entry.getRating() >= 4.0)
                .count();

        double shareAtLeastFour = (ratingsAtLeastFour * 100.0) / dataset.getRatingEntries().size();
        String opening = averageRating >= 4.0
                ? "You rate pretty warmly overall."
                : "You rate a little more selectively overall.";

        return Optional.of(new Insight(
                "Rating Behavior",
                "%s %.0f%% of your ratings are 4.0 stars or higher."
                        .formatted(opening, shareAtLeastFour)
        ));
    }

    public Optional<Insight> generateViewingCadenceInsight(LetterboxdDataset dataset) {
        if (dataset.getWatchedEntries().isEmpty()) {
            return Optional.empty();
        }

        int longestStreak = findLongestWatchedStreak(dataset);
        Optional<Map.Entry<YearMonth, Long>> mostWatchedMonth = findMostWatchedMonth(dataset);
        Optional<Map.Entry<DayOfWeek, Long>> favoriteDay = findFavoriteDayOfWeek(dataset);

        if (mostWatchedMonth.isEmpty() || favoriteDay.isEmpty()) {
            return Optional.empty();
        }

        String monthLabel = mostWatchedMonth.get().getKey().format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH));
        String dayLabel = toDisplayName(favoriteDay.get().getKey());

        return Optional.of(new Insight(
                "Viewing Cadence",
                "Your busiest stretch was %s with %d films, and %s tends to be your favorite day to watch. Longest streak: %d days."
                        .formatted(monthLabel, mostWatchedMonth.get().getValue(), dayLabel, longestStreak)
        ));
    }

    public Optional<Insight> generateRewatchInsight(LetterboxdDataset dataset) {
        long rewatchCount = dataset.getWatchedEntries().stream()
                .filter(WatchedEntry::isRewatch)
                .count();

        if (rewatchCount == 0) {
            return Optional.empty();
        }

        Optional<Map.Entry<String, Long>> mostUsedTag = findMostUsedTag(dataset);
        String description = mostUsedTag.isPresent()
                ? "You logged %d rewatches, and your most recurring tag is \"%s\"."
                    .formatted(rewatchCount, mostUsedTag.get().getKey())
                : "You logged %d rewatches, so some favorites are clearly worth revisiting."
                    .formatted(rewatchCount);

        return Optional.of(new Insight("Rewatch Habit", description));
    }

    private String movieKey(String title, Integer releaseYear) {
        return title + "::" + releaseYear;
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

    private String toDisplayName(Season season) {
        return season.name().charAt(0) + season.name().substring(1).toLowerCase(Locale.ENGLISH);
    }

    private String toDisplayName(DayOfWeek dayOfWeek) {
        return dayOfWeek.name().charAt(0) + dayOfWeek.name().substring(1).toLowerCase(Locale.ENGLISH);
    }

    private Optional<Map.Entry<YearMonth, Long>> findMostWatchedMonth(LetterboxdDataset dataset) {
        Map<YearMonth, Long> watchedByMonth = new TreeMap<>();
        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            YearMonth yearMonth = YearMonth.from(entry.getWatchedDate());
            watchedByMonth.put(yearMonth, watchedByMonth.getOrDefault(yearMonth, 0L) + 1);
        }

        return watchedByMonth.entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    private Optional<Map.Entry<DayOfWeek, Long>> findFavoriteDayOfWeek(LetterboxdDataset dataset) {
        Map<DayOfWeek, Long> watchedByDay = new EnumMap<>(DayOfWeek.class);
        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            DayOfWeek dayOfWeek = entry.getWatchedDate().getDayOfWeek();
            watchedByDay.put(dayOfWeek, watchedByDay.getOrDefault(dayOfWeek, 0L) + 1);
        }

        return watchedByDay.entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    private int findLongestWatchedStreak(LetterboxdDataset dataset) {
        List<LocalDate> watchedDates = dataset.getWatchedEntries().stream()
                .map(WatchedEntry::getWatchedDate)
                .sorted()
                .distinct()
                .toList();

        if (watchedDates.isEmpty()) {
            return 0;
        }

        int longestStreak = 1;
        int currentStreak = 1;
        for (int index = 1; index < watchedDates.size(); index++) {
            if (watchedDates.get(index - 1).plusDays(1).equals(watchedDates.get(index))) {
                currentStreak++;
                longestStreak = Math.max(longestStreak, currentStreak);
            } else {
                currentStreak = 1;
            }
        }

        return longestStreak;
    }

    private Optional<Map.Entry<String, Long>> findMostUsedTag(LetterboxdDataset dataset) {
        Map<String, Long> tagFrequency = new HashMap<>();
        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            for (String tag : new HashSet<>(entry.getTags())) {
                tagFrequency.put(tag, tagFrequency.getOrDefault(tag, 0L) + 1);
            }
        }

        return tagFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }
}
