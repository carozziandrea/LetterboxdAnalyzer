package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class InsightService {

    public Optional<Insight> generateWatchlistShameInsight(LetterboxdDataset dataset) {
        return dataset.getWatchlistEntries().stream()
                .min(Comparator.comparing(WatchlistEntry::getAddedDate))
                .map(oldestEntry -> new Insight(
                        "Watchlist Shame",
                        "Your oldest watchlist entry is \"%s\" from %s, added on %s."
                                .formatted(
                                        oldestEntry.getTitle(),
                                        oldestEntry.getReleaseYear(),
                                        oldestEntry.getAddedDate()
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

    private String movieKey(String title, Integer releaseYear) {
        return title + "::" + releaseYear;
    }
}
