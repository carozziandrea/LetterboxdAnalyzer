package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.*;
import org.springframework.stereotype.Service;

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
}
