package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.TmdbEnrichmentSummary;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TmdbEnrichmentService {

    private final MovieMetadataClient movieMetadataClient;
    private final TmdbProperties tmdbProperties;
    private final Map<String, Optional<TmdbMovieDetails>> detailsCache = new ConcurrentHashMap<>();

    public TmdbEnrichmentService(MovieMetadataClient movieMetadataClient, TmdbProperties tmdbProperties) {
        this.movieMetadataClient = movieMetadataClient;
        this.tmdbProperties = tmdbProperties;
    }

    public boolean isConfigured() {
        return movieMetadataClient.isConfigured();
    }

    public Optional<TmdbEnrichmentSummary> buildSummary(LetterboxdDataset dataset) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        int matchedEntries = 0;
        int totalRuntimeMinutes = 0;
        Map<String, Long> genreCounts = new HashMap<>();
        Map<String, Long> directorCounts = new HashMap<>();
        List<WatchedEntry> uniqueEntries = distinctEntries(dataset.getWatchedEntries());
        int totalCandidateEntries = uniqueEntries.size();
        int inspectedEntries = Math.min(totalCandidateEntries, tmdbProperties.getMaxLookupEntries());

        for (int index = 0; index < inspectedEntries; index++) {
            WatchedEntry entry = uniqueEntries.get(index);
            Optional<TmdbMovieDetails> maybeDetails = detailsCache.computeIfAbsent(
                    movieKey(entry.getTitle(), entry.getReleaseYear()),
                    ignored -> movieMetadataClient.findMovieDetails(entry.getTitle(), entry.getReleaseYear())
            );

            if (maybeDetails.isEmpty()) {
                continue;
            }

            matchedEntries++;
            TmdbMovieDetails details = maybeDetails.get();
            totalRuntimeMinutes += details.getRuntimeMinutes();

            for (String genre : details.getGenres()) {
                genreCounts.put(genre, genreCounts.getOrDefault(genre, 0L) + 1);
            }

            if (details.getDirector() != null && !details.getDirector().isBlank()) {
                directorCounts.put(details.getDirector(), directorCounts.getOrDefault(details.getDirector(), 0L) + 1);
            }
        }

        if (matchedEntries == 0) {
            return Optional.empty();
        }

        return Optional.of(new TmdbEnrichmentSummary(
                inspectedEntries,
                totalCandidateEntries,
                matchedEntries,
                totalRuntimeMinutes,
                sortCountsDescending(genreCounts),
                sortCountsDescending(directorCounts)
        ));
    }

    private Map<String, Long> sortCountsDescending(Map<String, Long> counts) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .collect(LinkedHashMap::new, (map, entry) -> map.put(entry.getKey(), entry.getValue()), Map::putAll);
    }

    private String movieKey(String title, Integer releaseYear) {
        return title + "::" + releaseYear;
    }

    private List<WatchedEntry> distinctEntries(List<WatchedEntry> watchedEntries) {
        Map<String, WatchedEntry> uniqueEntries = new LinkedHashMap<>();
        for (WatchedEntry entry : watchedEntries) {
            uniqueEntries.putIfAbsent(movieKey(entry.getTitle(), entry.getReleaseYear()), entry);
        }

        return new ArrayList<>(uniqueEntries.values());
    }
}
