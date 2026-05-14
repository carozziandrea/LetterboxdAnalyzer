package com.andrea.letterboxdanalyzer.controller;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.Season;
import com.andrea.letterboxdanalyzer.model.TmdbEnrichmentSummary;
import com.andrea.letterboxdanalyzer.model.WatchlistEntry;
import com.andrea.letterboxdanalyzer.service.CsvImportService;
import com.andrea.letterboxdanalyzer.service.InsightService;
import com.andrea.letterboxdanalyzer.service.LetterboxdExportPayload;
import com.andrea.letterboxdanalyzer.service.LetterboxdZipService;
import com.andrea.letterboxdanalyzer.service.StatsService;
import com.andrea.letterboxdanalyzer.service.TmdbEnrichmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class UploadController {

    private final LetterboxdZipService letterboxdZipService;
    private final CsvImportService csvImportService;
    private final StatsService statsService;
    private final InsightService insightService;
    private final TmdbEnrichmentService tmdbEnrichmentService;

    public UploadController(
            LetterboxdZipService letterboxdZipService,
            CsvImportService csvImportService,
            StatsService statsService,
            InsightService insightService,
            TmdbEnrichmentService tmdbEnrichmentService
    ) {
        this.letterboxdZipService = letterboxdZipService;
        this.csvImportService = csvImportService;
        this.statsService = statsService;
        this.insightService = insightService;
        this.tmdbEnrichmentService = tmdbEnrichmentService;
    }

    @GetMapping("/")
    public String showUploadPage() {
        return "upload";
    }

    @PostMapping("/upload")
    public String uploadLetterboxdExport(
            @RequestParam("letterboxdZip") MultipartFile letterboxdZip,
            HttpSession session,
            Model model
    ) {
        if (letterboxdZip.isEmpty()) {
            model.addAttribute("errorMessage", "Please select a Letterboxd export ZIP file.");
            return "upload";
        }

        try {
            LetterboxdExportPayload payload = letterboxdZipService.extractRequiredCsvFiles(letterboxdZip.getBytes());
            LetterboxdDataset dataset = csvImportService.importDataset(payload);
            session.setAttribute("dataset", dataset);
            return "redirect:/summary";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "upload";
        }
    }

    @GetMapping("/summary")
    public String showSummaryPage(HttpSession session, Model model) {
        LetterboxdDataset dataset = (LetterboxdDataset) session.getAttribute("dataset");

        if (dataset == null) {
            return "redirect:/";
        }

        Map<Integer, Long> watchedByYear = statsService.countWatchedByYear(dataset);
        Map<Double, Long> ratingsDistribution = statsService.countRatingsDistribution(dataset);
        Map<Season, Long> watchedBySeason = statsService.countWatchedBySeason(dataset);
        Map<Integer, Long> watchlistByYear = statsService.countWatchlistByAddedYear(dataset);
        Map<Integer, Double> averageRatingByYear = statsService.averageRatingByWatchedYear(dataset);
        List<WatchlistEntry> oldestWatchlistEntries = statsService.findOldestWatchlistEntries(dataset, 5);
        TmdbEnrichmentSummary tmdbSummary = tmdbEnrichmentService.buildSummary(dataset).orElse(null);

        model.addAttribute("watchedCount", dataset.getWatchedEntries().size());
        model.addAttribute("ratingCount", dataset.getRatingEntries().size());
        model.addAttribute("watchlistCount", dataset.getWatchlistEntries().size());
        model.addAttribute("watchedByYear", watchedByYear);
        model.addAttribute("ratingsDistribution", ratingsDistribution);
        model.addAttribute("watchedBySeason", watchedBySeason);
        model.addAttribute("watchlistByYear", watchlistByYear);
        model.addAttribute("averageRatingByYear", formatAverageRatingsByYear(averageRatingByYear));
        model.addAttribute("oldestWatchlistEntries", oldestWatchlistEntries);
        model.addAttribute("watchlistOlderThanOneYear", statsService.countWatchlistEntriesOlderThan(dataset, 1, LocalDate.now()));
        model.addAttribute("watchlistOlderThanTwoYears", statsService.countWatchlistEntriesOlderThan(dataset, 2, LocalDate.now()));
        model.addAttribute("watchlistOlderThanThreeYears", statsService.countWatchlistEntriesOlderThan(dataset, 3, LocalDate.now()));
        model.addAttribute("highRatingPercentage", formatPercentage(statsService.percentageOfRatingsAtLeast(dataset, 4.0)));
        model.addAttribute("mostWatchedMonth", statsService.findMostWatchedMonth(dataset).map(this::formatYearMonthSummary).orElse("No viewing data"));
        model.addAttribute("favoriteDayOfWeek", statsService.findFavoriteDayOfWeek(dataset).map(this::formatFavoriteDay).orElse("No viewing data"));
        model.addAttribute("longestWatchedStreak", statsService.findLongestWatchedStreak(dataset));
        model.addAttribute("rewatchCount", statsService.countRewatches(dataset));
        model.addAttribute("taggedDiaryEntriesCount", statsService.countTaggedDiaryEntries(dataset));
        model.addAttribute("mostUsedTag", statsService.findMostUsedTag(dataset).map(Map.Entry::getKey).orElse("None yet"));
        model.addAttribute("tmdbConfigured", tmdbEnrichmentService.isConfigured());
        model.addAttribute("tmdbSummary", tmdbSummary);
        model.addAttribute("tmdbRuntimeSummary", tmdbSummary != null ? formatRuntime(tmdbSummary.getTotalRuntimeMinutes()) : "Unavailable");
        model.addAttribute("tmdbGenreBreakdown", tmdbSummary != null ? formatNamedCounts(tmdbSummary.getGenreCounts(), 5) : List.of());
        model.addAttribute("tmdbDirectorBreakdown", tmdbSummary != null ? formatNamedCounts(tmdbSummary.getDirectorCounts(), 5) : List.of());
        model.addAttribute("watchlistShameInsight", insightService.generateWatchlistShameInsight(dataset).orElse(null));
        model.addAttribute("personalRatingAverageInsight", insightService.generatePersonalRatingAverageInsight(dataset).orElse(null));
        model.addAttribute("bestRatedYearInsight", insightService.generateBestRatedYearInsight(dataset).orElse(null));
        model.addAttribute("seasonalityInsight", insightService.generateSeasonalityInsight(dataset).orElse(null));
        model.addAttribute("watchlistBacklogInsight", insightService.generateWatchlistBacklogInsight(dataset, LocalDate.now()).orElse(null));
        model.addAttribute("ratingBehaviorInsight", insightService.generateRatingBehaviorInsight(dataset).orElse(null));
        model.addAttribute("viewingCadenceInsight", insightService.generateViewingCadenceInsight(dataset).orElse(null));
        model.addAttribute("rewatchInsight", insightService.generateRewatchInsight(dataset).orElse(null));
        model.addAttribute("watchedByYearLabels", watchedByYear.keySet());
        model.addAttribute("watchedByYearValues", watchedByYear.values());
        model.addAttribute("ratingsDistributionLabels", ratingsDistribution.keySet());
        model.addAttribute("ratingsDistributionValues", ratingsDistribution.values());
        model.addAttribute("watchedBySeasonLabels", seasonLabels(watchedBySeason));
        model.addAttribute("watchedBySeasonValues", watchedBySeason.values());
        return "summary";
    }

    private List<String> seasonLabels(Map<Season, Long> watchedBySeason) {
        return watchedBySeason.keySet().stream()
                .map(season -> season.name().charAt(0) + season.name().substring(1).toLowerCase(Locale.ENGLISH))
                .toList();
    }

    private List<String> formatAverageRatingsByYear(Map<Integer, Double> averageRatingsByYear) {
        return averageRatingsByYear.entrySet().stream()
                .map(entry -> "%d: %.1f stars".formatted(entry.getKey(), entry.getValue()))
                .toList();
    }

    private String formatPercentage(double percentage) {
        return String.format(Locale.US, "%.0f%%", percentage);
    }

    private String formatYearMonthSummary(Map.Entry<YearMonth, Long> entry) {
        return "%s (%d films)".formatted(
                entry.getKey().format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH)),
                entry.getValue()
        );
    }

    private String formatFavoriteDay(Map.Entry<DayOfWeek, Long> entry) {
        String dayName = entry.getKey().name().charAt(0) + entry.getKey().name().substring(1).toLowerCase(Locale.ENGLISH);
        return "%s (%d entries)".formatted(dayName, entry.getValue());
    }

    private String formatRuntime(int totalRuntimeMinutes) {
        int days = totalRuntimeMinutes / (60 * 24);
        int hours = (totalRuntimeMinutes % (60 * 24)) / 60;

        if (days > 0) {
            return "%d days and %d hours".formatted(days, hours);
        }

        return "%d hours".formatted(hours);
    }

    private List<String> formatNamedCounts(Map<String, Long> counts, int limit) {
        return counts.entrySet().stream()
                .limit(limit)
                .map(entry -> "%s - %d".formatted(entry.getKey(), entry.getValue()))
                .toList();
    }
}
