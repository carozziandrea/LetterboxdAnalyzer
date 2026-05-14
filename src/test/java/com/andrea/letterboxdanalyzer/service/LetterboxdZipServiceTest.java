package com.andrea.letterboxdanalyzer.service;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LetterboxdZipServiceTest {

    private final LetterboxdZipService zipService = new LetterboxdZipService();

    @Test
    void shouldExtractRequiredCsvFilesFromZip() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "watched.csv", "Name,Year,Watched Date\nLa Haine,1995,2024-02-10\n",
                "ratings.csv", "Name,Year,Rating\nLa Haine,1995,4.5\n",
                "watchlist.csv", "Name,Year,Added Date\nHeat,1995,2024-01-10\n"
        ));

        LetterboxdExportPayload payload = zipService.extractRequiredCsvFiles(zipBytes);

        assertThat(payload.getWatchedCsv()).contains("La Haine");
        assertThat(payload.getRatingsCsv()).contains("4.5");
        assertThat(payload.getWatchlistCsv()).contains("Heat");
    }

    @Test
    void shouldIgnoreUnrelatedFilesInsideZip() throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("profile.csv", "profile");
        entries.put("watched.csv", "Name,Year,Watched Date\nLa Haine,1995,2024-02-10\n");
        entries.put("lists/top-10.csv", "something");
        entries.put("ratings.csv", "Name,Year,Rating\nLa Haine,1995,4.5\n");
        entries.put("watchlist.csv", "Name,Year,Added Date\nHeat,1995,2024-01-10\n");

        byte[] zipBytes = createZip(entries);

        LetterboxdExportPayload payload = zipService.extractRequiredCsvFiles(zipBytes);

        assertThat(payload.getWatchedCsv()).contains("La Haine");
        assertThat(payload.getRatingsCsv()).contains("4.5");
        assertThat(payload.getWatchlistCsv()).contains("Heat");
    }

    @Test
    void shouldRejectZipWithoutWatchedCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "ratings.csv", "Name,Year,Rating\nLa Haine,1995,4.5\n",
                "watchlist.csv", "Name,Year,Added Date\nHeat,1995,2024-01-10\n"
        ));

        assertThatThrownBy(() -> zipService.extractRequiredCsvFiles(zipBytes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Letterboxd export is missing watched.csv");
    }

    @Test
    void shouldRejectZipWithoutRatingsCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "watched.csv", "Name,Year,Watched Date\nLa Haine,1995,2024-02-10\n",
                "watchlist.csv", "Name,Year,Added Date\nHeat,1995,2024-01-10\n"
        ));

        assertThatThrownBy(() -> zipService.extractRequiredCsvFiles(zipBytes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Letterboxd export is missing ratings.csv");
    }

    @Test
    void shouldRejectZipWithoutWatchlistCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "watched.csv", "Name,Year,Watched Date\nLa Haine,1995,2024-02-10\n",
                "ratings.csv", "Name,Year,Rating\nLa Haine,1995,4.5\n"
        ));

        assertThatThrownBy(() -> zipService.extractRequiredCsvFiles(zipBytes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Letterboxd export is missing watchlist.csv");
    }

    private byte[] createZip(Map<String, String> entries) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                zipOutputStream.putNextEntry(new ZipEntry(entry.getKey()));
                zipOutputStream.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zipOutputStream.closeEntry();
            }
        }

        return outputStream.toByteArray();
    }
}
