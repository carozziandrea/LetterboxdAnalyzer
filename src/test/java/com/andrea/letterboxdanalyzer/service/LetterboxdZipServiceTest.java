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
                "diary.csv", "Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date\n2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14\n",
                "ratings.csv", "Date,Name,Year,Letterboxd URI,Rating\n2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4\n",
                "watchlist.csv", "Date,Name,Year,Letterboxd URI\n2021-08-08,The Nest,2020,https://boxd.it/jTqq\n"
        ));

        LetterboxdExportPayload payload = zipService.extractRequiredCsvFiles(zipBytes);

        assertThat(payload.getDiaryCsv()).contains("A Quiet Place");
        assertThat(payload.getRatingsCsv()).contains("The Favourite");
        assertThat(payload.getWatchlistCsv()).contains("The Nest");
    }

    @Test
    void shouldIgnoreUnrelatedFilesInsideZip() throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("profile.csv", "profile");
        entries.put("diary.csv", "Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date\n2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14\n");
        entries.put("lists/top-10.csv", "something");
        entries.put("ratings.csv", "Date,Name,Year,Letterboxd URI,Rating\n2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4\n");
        entries.put("watchlist.csv", "Date,Name,Year,Letterboxd URI\n2021-08-08,The Nest,2020,https://boxd.it/jTqq\n");

        byte[] zipBytes = createZip(entries);

        LetterboxdExportPayload payload = zipService.extractRequiredCsvFiles(zipBytes);

        assertThat(payload.getDiaryCsv()).contains("A Quiet Place");
        assertThat(payload.getRatingsCsv()).contains("The Favourite");
        assertThat(payload.getWatchlistCsv()).contains("The Nest");
    }

    @Test
    void shouldRejectZipWithoutDiaryCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "ratings.csv", "Date,Name,Year,Letterboxd URI,Rating\n2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4\n",
                "watchlist.csv", "Date,Name,Year,Letterboxd URI\n2021-08-08,The Nest,2020,https://boxd.it/jTqq\n"
        ));

        assertThatThrownBy(() -> zipService.extractRequiredCsvFiles(zipBytes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Letterboxd export is missing diary.csv");
    }

    @Test
    void shouldRejectZipWithoutRatingsCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "diary.csv", "Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date\n2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14\n",
                "watchlist.csv", "Date,Name,Year,Letterboxd URI\n2021-08-08,The Nest,2020,https://boxd.it/jTqq\n"
        ));

        assertThatThrownBy(() -> zipService.extractRequiredCsvFiles(zipBytes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Letterboxd export is missing ratings.csv");
    }

    @Test
    void shouldRejectZipWithoutWatchlistCsv() throws IOException {
        byte[] zipBytes = createZip(Map.of(
                "diary.csv", "Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date\n2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14\n",
                "ratings.csv", "Date,Name,Year,Letterboxd URI,Rating\n2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4\n"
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
