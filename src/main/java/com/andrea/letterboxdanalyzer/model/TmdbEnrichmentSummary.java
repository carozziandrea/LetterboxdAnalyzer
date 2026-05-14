package com.andrea.letterboxdanalyzer.model;

import java.util.Map;
import java.util.Objects;

public class TmdbEnrichmentSummary {

    private final int inspectedEntries;
    private final int totalCandidateEntries;
    private final int matchedEntries;
    private final int totalRuntimeMinutes;
    private final Map<String, Long> genreCounts;
    private final Map<String, Long> directorCounts;

    public TmdbEnrichmentSummary(
            int inspectedEntries,
            int totalCandidateEntries,
            int matchedEntries,
            int totalRuntimeMinutes,
            Map<String, Long> genreCounts,
            Map<String, Long> directorCounts
    ) {
        this.inspectedEntries = inspectedEntries;
        this.totalCandidateEntries = totalCandidateEntries;
        this.matchedEntries = matchedEntries;
        this.totalRuntimeMinutes = totalRuntimeMinutes;
        this.genreCounts = Map.copyOf(Objects.requireNonNull(genreCounts, "genreCounts must not be null"));
        this.directorCounts = Map.copyOf(Objects.requireNonNull(directorCounts, "directorCounts must not be null"));
    }

    public int getInspectedEntries() {
        return inspectedEntries;
    }

    public int getTotalCandidateEntries() {
        return totalCandidateEntries;
    }

    public int getMatchedEntries() {
        return matchedEntries;
    }

    public int getTotalRuntimeMinutes() {
        return totalRuntimeMinutes;
    }

    public Map<String, Long> getGenreCounts() {
        return genreCounts;
    }

    public Map<String, Long> getDirectorCounts() {
        return directorCounts;
    }
}
