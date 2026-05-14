package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.WatchedEntry;

import java.util.Map;
import java.util.TreeMap;

public class StatsService {

    public Map<Integer, Long> countWatchedByYear(LetterboxdDataset dataset) {
        Map<Integer, Long> watchedByYear = new TreeMap<>();

        for (WatchedEntry entry : dataset.getWatchedEntries()) {
            int year = entry.getWatchedDate().getYear();
            watchedByYear.put(year, watchedByYear.getOrDefault(year, 0L) + 1);
        }

        return watchedByYear;
    }
}
