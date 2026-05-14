package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.WatchlistEntry;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class WatchlistCsvParser {

    public List<WatchlistEntry> parse(Reader reader) {
        try (CSVReader csvReader = new CSVReader(reader)) {
            List<WatchlistEntry> entries = new ArrayList<>();

            String[] header = csvReader.readNext();
            validateHeader(header);

            String[] row;
            while ((row = csvReader.readNext()) != null) {
                entries.add(mapRow(row));
            }

            return entries;
        } catch (IOException | CsvValidationException e) {
            throw new IllegalArgumentException("Failed to parse watchlist CSV", e);
        }
    }

    private void validateHeader(String[] header) {
        if (header == null || header.length < 4) {
            throw new IllegalArgumentException("watchlist CSV header is missing or invalid");
        }

        if (!"Date".equals(header[0])
                || !"Name".equals(header[1])
                || !"Year".equals(header[2])
                || !"Letterboxd URI".equals(header[3])) {
            throw new IllegalArgumentException("watchlist CSV header is missing or invalid");
        }
    }

    private WatchlistEntry mapRow(String[] row) {
        if (row.length < 4) {
            throw new IllegalArgumentException("watchlist CSV row is incomplete");
        }

        LocalDate addedDate = LocalDate.parse(row[0]);
        String title = row[1];
        Integer releaseYear = Integer.valueOf(row[2]);

        return new WatchlistEntry(title, releaseYear, addedDate);
    }
}
