package com.andrea.letterboxdanalyzer.controller;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.service.CsvImportService;
import com.andrea.letterboxdanalyzer.service.InsightService;
import com.andrea.letterboxdanalyzer.service.LetterboxdZipService;
import com.andrea.letterboxdanalyzer.service.MovieMetadataClient;
import com.andrea.letterboxdanalyzer.service.StatsService;
import com.andrea.letterboxdanalyzer.service.TmdbCacheStore;
import com.andrea.letterboxdanalyzer.service.TmdbEnrichmentService;
import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class UploadControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LetterboxdZipService letterboxdZipService = new LetterboxdZipService();
        CsvImportService csvImportService = new CsvImportService(
                new com.andrea.letterboxdanalyzer.parser.WatchedCsvParser(),
                new com.andrea.letterboxdanalyzer.parser.RatingsCsvParser(),
                new com.andrea.letterboxdanalyzer.parser.WatchlistCsvParser()
        );
        StatsService statsService = new StatsService();
        InsightService insightService = new InsightService();
        TmdbProperties tmdbProperties = new TmdbProperties();
        TmdbCacheStore tmdbCacheStore = new TmdbCacheStore() {
            @Override
            public java.util.Optional<com.andrea.letterboxdanalyzer.model.TmdbMovieDetails> findMovieDetails(String movieKey) {
                return java.util.Optional.empty();
            }

            @Override
            public void saveMovieDetails(
                    String movieKey,
                    String title,
                    Integer releaseYear,
                    com.andrea.letterboxdanalyzer.model.TmdbMovieDetails details
            ) {
            }
        };
        TmdbEnrichmentService tmdbEnrichmentService = new TmdbEnrichmentService(new MovieMetadataClient() {
            @Override
            public boolean isConfigured() {
                return false;
            }

            @Override
            public java.util.Optional<com.andrea.letterboxdanalyzer.model.TmdbMovieDetails> findMovieDetails(String title, Integer releaseYear) {
                return java.util.Optional.empty();
            }
        }, tmdbCacheStore, tmdbProperties);
        UploadController uploadController = new UploadController(
                letterboxdZipService,
                csvImportService,
                statsService,
                insightService,
                tmdbEnrichmentService
        );

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders.standaloneSetup(uploadController)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void shouldRenderUploadPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("upload"));
    }

    @Test
    void shouldRejectEmptyUpload() throws Exception {
        MockMultipartFile zipFile = new MockMultipartFile(
                "letterboxdZip",
                "letterboxd-export.zip",
                "application/zip",
                new byte[0]
        );

        mockMvc.perform(multipart("/upload").file(zipFile))
                .andExpect(status().isOk())
                .andExpect(view().name("upload"))
                .andExpect(model().attribute("errorMessage", "Please select a Letterboxd export ZIP file."));
    }

    @Test
    void shouldImportZipAndRedirectToSummary() throws Exception {
        MockMultipartFile zipFile = new MockMultipartFile(
                "letterboxdZip",
                "letterboxd-export.zip",
                "application/zip",
                createZip(Map.of(
                        "diary.csv", "Date,Name,Year,Letterboxd URI,Rating,Rewatch,Tags,Watched Date\n2019-01-15,A Quiet Place,2018,https://boxd.it/BXZKP,4,,,2019-01-14\n",
                        "ratings.csv", "Date,Name,Year,Letterboxd URI,Rating\n2023-01-03,The Favourite,2018,https://boxd.it/d2hI,4\n",
                        "watchlist.csv", "Date,Name,Year,Letterboxd URI\n2021-08-08,The Nest,2020,https://boxd.it/jTqq\n"
                ))
        );

        mockMvc.perform(multipart("/upload").file(zipFile))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/summary"))
                .andExpect(request().sessionAttribute("dataset", org.hamcrest.Matchers.instanceOf(LetterboxdDataset.class)));
    }

    @Test
    void shouldRenderSummaryPageWhenDatasetExistsInSession() throws Exception {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "La Haine",
                                1995,
                                java.time.LocalDate.of(2024, 2, 10)
                        ),
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "Heat",
                                1995,
                                java.time.LocalDate.of(2025, 1, 5)
                        )
                ),
                List.of(new com.andrea.letterboxdanalyzer.model.RatingEntry("La Haine", 1995, 4.5)),
                List.of()
        );

        mockMvc.perform(get("/summary").sessionAttr("dataset", dataset))
                .andExpect(status().isOk())
                .andExpect(view().name("summary"))
                .andExpect(model().attribute("watchedCount", 2))
                .andExpect(model().attribute("ratingCount", 1))
                .andExpect(model().attribute("watchlistCount", 0))
                .andExpect(model().attributeExists(
                        "availableDiaryYears",
                        "selectedDiaryYear",
                        "diaryYearSummary",
                        "diaryHeatmapWeeks",
                        "diaryYearContextData",
                        "selectedDiaryYearContext",
                        "diaryYearInsightsData",
                        "selectedDiaryYearInsights",
                        "curatedInsights",
                        "watchedByYearLabels",
                        "ratingsDistributionLabels",
                        "watchedBySeasonLabels"
                ))
                .andExpect(model().attribute("selectedDiaryYear", 2025))
                .andExpect(model().attribute("selectedDiaryYearContext", hasProperty("year", is(2025))))
                .andExpect(model().attribute("diaryYearContextData", allOf(
                        hasEntry(is(2024), hasProperty("year", is(2024))),
                        hasEntry(is(2025), hasProperty("year", is(2025)))
                )))
                .andExpect(model().attribute("selectedDiaryYearInsights", hasSize(greaterThan(0))))
                .andExpect(model().attribute("diaryYearInsightsData", allOf(
                        hasEntry(is(2024), hasSize(greaterThan(0))),
                        hasEntry(is(2025), hasSize(greaterThan(0)))
                )))
                .andExpect(model().attribute("curatedInsights", hasSize(1)))
                .andExpect(model().attribute("curatedInsights", hasItem(hasProperty("title", is("Best Rated Year")))))
                .andExpect(model().attribute("curatedInsights", not(hasItem(hasProperty("title", is("Rating Behavior"))))))
                .andExpect(model().attribute("curatedInsights", not(hasItem(hasProperty("title", is("Viewing Cadence"))))));
    }

    @Test
    void shouldRenderSummaryPageForSelectedDiaryYear() throws Exception {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "La Haine",
                                1995,
                                java.time.LocalDate.of(2024, 2, 10)
                        ),
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "Heat",
                                1995,
                                java.time.LocalDate.of(2025, 1, 5)
                        )
                ),
                List.of(),
                List.of()
        );

        mockMvc.perform(get("/summary").param("year", "2024").sessionAttr("dataset", dataset))
                .andExpect(status().isOk())
                .andExpect(view().name("summary"))
                .andExpect(model().attribute("selectedDiaryYear", 2024))
                .andExpect(model().attributeExists(
                        "diaryYearSummary",
                        "diaryHeatmapWeeks",
                        "selectedDiaryYearContext",
                        "selectedDiaryYearInsights"
                ))
                .andExpect(model().attribute("selectedDiaryYearContext", hasProperty("year", is(2024))))
                .andExpect(model().attribute("selectedDiaryYearInsights", hasSize(greaterThan(0))));
    }

    @Test
    void shouldRedirectSummaryPageWhenDatasetIsMissing() throws Exception {
        mockMvc.perform(get("/summary"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void shouldRenderYearInReviewPageWhenDatasetExistsInSession() throws Exception {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "La Haine",
                                1995,
                                java.time.LocalDate.of(2024, 2, 10)
                        ),
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "Heat",
                                1995,
                                java.time.LocalDate.of(2025, 1, 5)
                        )
                ),
                List.of(new com.andrea.letterboxdanalyzer.model.RatingEntry("La Haine", 1995, 4.5)),
                List.of()
        );

        mockMvc.perform(get("/year-in-review").sessionAttr("dataset", dataset))
                .andExpect(status().isOk())
                .andExpect(view().name("year-in-review"))
                .andExpect(model().attribute("selectedDiaryYear", 2025))
                .andExpect(model().attributeExists(
                        "availableDiaryYears",
                        "diaryYearSummary",
                        "selectedDiaryYearContext",
                        "selectedDiaryYearInsights",
                        "diaryHeatmapWeeks"
                ));
    }

    @Test
    void shouldFallbackToLatestYearForYearInReviewWhenRequestedYearIsInvalid() throws Exception {
        LetterboxdDataset dataset = new LetterboxdDataset(
                List.of(
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "La Haine",
                                1995,
                                java.time.LocalDate.of(2024, 2, 10)
                        ),
                        new com.andrea.letterboxdanalyzer.model.WatchedEntry(
                                "Heat",
                                1995,
                                java.time.LocalDate.of(2025, 1, 5)
                        )
                ),
                List.of(),
                List.of()
        );

        mockMvc.perform(get("/year-in-review").param("year", "2018").sessionAttr("dataset", dataset))
                .andExpect(status().isOk())
                .andExpect(view().name("year-in-review"))
                .andExpect(model().attribute("selectedDiaryYear", 2025));
    }

    @Test
    void shouldRedirectYearInReviewWhenDatasetIsMissing() throws Exception {
        mockMvc.perform(get("/year-in-review"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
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
