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
            throw new IllegalArgumentException("Failed to parse diary CSV", e);
        }
    }

    private void validateHeader(String[] header) {
        if (header == null || header.length < 8) {
            throw new IllegalArgumentException("diary CSV header is missing or invalid");
        }

        if (!"Date".equals(header[0])
                || !"Name".equals(header[1])
                || !"Year".equals(header[2])
                || !"Letterboxd URI".equals(header[3])
                || !"Rating".equals(header[4])
                || !"Rewatch".equals(header[5])
                || !"Tags".equals(header[6])
                || !"Watched Date".equals(header[7])) {
            throw new IllegalArgumentException("diary CSV header is missing or invalid");
        }
    }

    private WatchedEntry mapRow(String[] row) {
        if (row.length < 8) {
            throw new IllegalArgumentException("diary CSV row is incomplete");
        }

        if (row[1].isBlank() || row[2].isBlank() || row[7].isBlank()) {
            throw new IllegalArgumentException("diary CSV row is incomplete");
        }

        String title = row[1];
        Integer releaseYear = Integer.valueOf(row[2]);
        LocalDate watchedDate = LocalDate.parse(row[7]);

        return new WatchedEntry(title, releaseYear, watchedDate);
    }
}
