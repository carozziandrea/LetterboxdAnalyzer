package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.WatchedEntry;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class WatchedCsvParser {

    public List<WatchedEntry> parse(Reader reader) {
        try (CSVReader csvReader = new CSVReader(reader)) {
            List<WatchedEntry> entries = new ArrayList<>();

            String[] header = csvReader.readNext();
            validateHeader(header);

            String[] row;
            while ((row = csvReader.readNext()) != null) {
                entries.add(mapRow(row));
            }

            return entries;
        } catch (IOException | CsvValidationException e) {
            throw new IllegalArgumentException("Failed to parse watched CSV", e);
        }
    }

    private void validateHeader(String[] header) {
        if (header == null || header.length < 3) {
            throw new IllegalArgumentException("watched CSV header is missing or invalid");
        }

        if (!"Name".equals(header[0]) || !"Year".equals(header[1]) || !"Watched Date".equals(header[2])) {
            throw new IllegalArgumentException("watched CSV header is missing or invalid");
        }
    }

    private WatchedEntry mapRow(String[] row) {
        if (row.length < 3) {
            throw new IllegalArgumentException("watched CSV row is incomplete");
        }

        String title = row[0];
        Integer releaseYear = Integer.valueOf(row[1]);
        LocalDate watchedDate = LocalDate.parse(row[2]);

        return new WatchedEntry(title, releaseYear, watchedDate);
    }
}
