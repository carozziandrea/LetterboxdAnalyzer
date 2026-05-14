package com.andrea.letterboxdanalyzer.parser;

import com.andrea.letterboxdanalyzer.model.RatingEntry;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

@Component
public class RatingsCsvParser {

    public List<RatingEntry> parse(Reader reader) {
        try (CSVReader csvReader = new CSVReader(reader)) {
            List<RatingEntry> entries = new ArrayList<>();

            String[] header = csvReader.readNext();
            validateHeader(header);

            String[] row;
            while ((row = csvReader.readNext()) != null) {
                entries.add(mapRow(row));
            }

            return entries;
        } catch (IOException | CsvValidationException e) {
            throw new IllegalArgumentException("Failed to parse ratings CSV", e);
        }
    }

    private void validateHeader(String[] header) {
        if (header == null || header.length < 5) {
            throw new IllegalArgumentException("ratings CSV header is missing or invalid");
        }

        if (!"Date".equals(header[0])
                || !"Name".equals(header[1])
                || !"Year".equals(header[2])
                || !"Letterboxd URI".equals(header[3])
                || !"Rating".equals(header[4])) {
            throw new IllegalArgumentException("ratings CSV header is missing or invalid");
        }
    }

    private RatingEntry mapRow(String[] row) {
        if (row.length < 5) {
            throw new IllegalArgumentException("ratings CSV row is incomplete");
        }

        String title = row[1];
        Integer releaseYear = Integer.valueOf(row[2]);
        double rating = Double.parseDouble(row[4]);

        return new RatingEntry(title, releaseYear, rating);
    }
}
