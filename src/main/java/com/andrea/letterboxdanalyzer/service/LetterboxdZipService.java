package com.andrea.letterboxdanalyzer.service;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class LetterboxdZipService {

    public LetterboxdExportPayload extractRequiredCsvFiles(byte[] zipBytes) {
        String watchedCsv = null;
        String ratingsCsv = null;
        String watchlistCsv = null;

        try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(zipBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;

            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }

                String fileName = entry.getName();

                if (fileName.equals("watched.csv")) {
                    watchedCsv = readEntryContent(zipInputStream);
                } else if (fileName.equals("ratings.csv")) {
                    ratingsCsv = readEntryContent(zipInputStream);
                } else if (fileName.equals("watchlist.csv")) {
                    watchlistCsv = readEntryContent(zipInputStream);
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read Letterboxd export ZIP", e);
        }

        validateRequiredFiles(watchedCsv, ratingsCsv, watchlistCsv);

        return new LetterboxdExportPayload(watchedCsv, ratingsCsv, watchlistCsv);
    }

    private void validateRequiredFiles(String watchedCsv, String ratingsCsv, String watchlistCsv) {
        if (watchedCsv == null) {
            throw new IllegalArgumentException("Letterboxd export is missing watched.csv");
        }

        if (ratingsCsv == null) {
            throw new IllegalArgumentException("Letterboxd export is missing ratings.csv");
        }

        if (watchlistCsv == null) {
            throw new IllegalArgumentException("Letterboxd export is missing watchlist.csv");
        }
    }

    private String readEntryContent(InputStream inputStream) throws IOException {
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
}
