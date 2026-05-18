package com.andrea.letterboxdanalyzer.controller;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.DiaryHeatmapCell;
import com.andrea.letterboxdanalyzer.model.DiaryHeatmapWeek;
import com.andrea.letterboxdanalyzer.model.DiaryHeatmapYearView;
import com.andrea.letterboxdanalyzer.model.DiaryYearContextView;
import com.andrea.letterboxdanalyzer.model.DiaryYearSummary;
import com.andrea.letterboxdanalyzer.model.Insight;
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
import java.time.Month;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class UploadController {

    private static final DateTimeFormatter LONG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("MMMM dd, uuuu", Locale.ENGLISH);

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
    public String showSummaryPage(
            @RequestParam(name = "year", required = false) Integer selectedYearParam,
            HttpSession session,
            Model model
    ) {
        LetterboxdDataset dataset = (LetterboxdDataset) session.getAttribute("dataset");

        if (dataset == null) {
            return "redirect:/";
        }

        List<Integer> availableDiaryYears = statsService.findAvailableDiaryYears(dataset);
        Integer selectedDiaryYear = resolveSelectedDiaryYear(selectedYearParam, availableDiaryYears);
        DiaryYearSummary diaryYearSummary = selectedDiaryYear != null
                ? statsService.summarizeDiaryYear(dataset, selectedDiaryYear)
                : new DiaryYearSummary(0, 0, 0, null, 0, 0);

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
        model.addAttribute("availableDiaryYears", availableDiaryYears);
        model.addAttribute("selectedDiaryYear", selectedDiaryYear);
        model.addAttribute("diaryYearSummary", diaryYearSummary);
        model.addAttribute("diaryHeatmapWeeks", selectedDiaryYear != null
                ? buildDiaryHeatmapWeeks(statsService.countWatchedByDateForYear(dataset, selectedDiaryYear), selectedDiaryYear)
                : List.of());
        model.addAttribute("diaryHeatmapData", buildDiaryHeatmapData(dataset, availableDiaryYears));
        Map<Integer, DiaryYearContextView> diaryYearContextData = buildDiaryYearContextData(dataset, availableDiaryYears);
        model.addAttribute("diaryYearContextData", diaryYearContextData);
        model.addAttribute("selectedDiaryYearContext", selectedDiaryYear != null
                ? diaryYearContextData.get(selectedDiaryYear)
                : null);
        Map<Integer, List<Insight>> diaryYearInsightsData = buildDiaryYearInsightsData(dataset, availableDiaryYears);
        model.addAttribute("diaryYearInsightsData", diaryYearInsightsData);
        model.addAttribute("selectedDiaryYearInsights", selectedDiaryYear != null
                ? diaryYearInsightsData.getOrDefault(selectedDiaryYear, List.of())
                : List.of());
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
        model.addAttribute("seasonalityInsight", insightService.generateSeasonalityInsight(dataset).orElse(null));
        model.addAttribute("curatedInsights", buildCuratedInsights(dataset));
        model.addAttribute("watchedByYearLabels", watchedByYear.keySet());
        model.addAttribute("watchedByYearValues", watchedByYear.values());
        model.addAttribute("ratingsDistributionLabels", ratingsDistribution.keySet());
        model.addAttribute("ratingsDistributionValues", ratingsDistribution.values());
        model.addAttribute("watchedBySeasonLabels", seasonLabels(watchedBySeason));
        model.addAttribute("watchedBySeasonValues", watchedBySeason.values());
        return "summary";
    }

    @GetMapping("/year-in-review")
    public String showYearInReviewPage(
            @RequestParam(name = "year", required = false) Integer selectedYearParam,
            HttpSession session,
            Model model
    ) {
        LetterboxdDataset dataset = (LetterboxdDataset) session.getAttribute("dataset");

        if (dataset == null) {
            return "redirect:/";
        }

        List<Integer> availableDiaryYears = statsService.findAvailableDiaryYears(dataset);
        Integer selectedDiaryYear = resolveSelectedDiaryYear(selectedYearParam, availableDiaryYears);
        DiaryYearSummary diaryYearSummary = selectedDiaryYear != null
                ? statsService.summarizeDiaryYear(dataset, selectedDiaryYear)
                : new DiaryYearSummary(0, 0, 0, null, 0, 0);
        Map<Integer, DiaryYearContextView> diaryYearContextData = buildDiaryYearContextData(dataset, availableDiaryYears);
        Map<Integer, List<Insight>> diaryYearInsightsData = buildDiaryYearInsightsData(dataset, availableDiaryYears);
        TmdbEnrichmentSummary tmdbSummary = tmdbEnrichmentService.buildSummary(dataset).orElse(null);

        model.addAttribute("availableDiaryYears", availableDiaryYears);
        model.addAttribute("selectedDiaryYear", selectedDiaryYear);
        model.addAttribute("diaryYearSummary", diaryYearSummary);
        model.addAttribute("selectedDiaryYearContext", selectedDiaryYear != null
                ? diaryYearContextData.get(selectedDiaryYear)
                : null);
        model.addAttribute("selectedDiaryYearInsights", selectedDiaryYear != null
                ? diaryYearInsightsData.getOrDefault(selectedDiaryYear, List.of())
                : List.of());
        model.addAttribute("diaryHeatmapWeeks", selectedDiaryYear != null
                ? buildDiaryHeatmapWeeks(statsService.countWatchedByDateForYear(dataset, selectedDiaryYear), selectedDiaryYear)
                : List.of());
        model.addAttribute("seasonalityInsight", insightService.generateSeasonalityInsight(dataset).orElse(null));
        model.addAttribute("tmdbConfigured", tmdbEnrichmentService.isConfigured());
        model.addAttribute("tmdbSummary", tmdbSummary);
        model.addAttribute("tmdbRuntimeSummary", tmdbSummary != null ? formatRuntime(tmdbSummary.getTotalRuntimeMinutes()) : "Unavailable");
        model.addAttribute("tmdbGenreBreakdown", tmdbSummary != null ? formatNamedCounts(tmdbSummary.getGenreCounts(), 5) : List.of());
        model.addAttribute("tmdbDirectorBreakdown", tmdbSummary != null ? formatNamedCounts(tmdbSummary.getDirectorCounts(), 5) : List.of());
        return "year-in-review";
    }

    private List<Insight> buildCuratedInsights(LetterboxdDataset dataset) {
        List<Insight> curatedInsights = new ArrayList<>();
        insightService.generateWatchlistShameInsight(dataset).ifPresent(curatedInsights::add);
        insightService.generateWatchlistBacklogInsight(dataset, LocalDate.now()).ifPresent(curatedInsights::add);
        insightService.generateBestRatedYearInsight(dataset).ifPresent(curatedInsights::add);
        insightService.generateRewatchInsight(dataset).ifPresent(curatedInsights::add);
        return curatedInsights;
    }

    private Integer resolveSelectedDiaryYear(Integer selectedYearParam, List<Integer> availableDiaryYears) {
        if (availableDiaryYears.isEmpty()) {
            return null;
        }

        if (selectedYearParam != null && availableDiaryYears.contains(selectedYearParam)) {
            return selectedYearParam;
        }

        return availableDiaryYears.getLast();
    }

    private Map<Integer, DiaryHeatmapYearView> buildDiaryHeatmapData(
            LetterboxdDataset dataset,
            List<Integer> availableDiaryYears
    ) {
        Map<Integer, DiaryHeatmapYearView> heatmapDataByYear = new LinkedHashMap<>();

        for (Integer year : availableDiaryYears) {
            DiaryYearSummary yearSummary = statsService.summarizeDiaryYear(dataset, year);
            List<DiaryHeatmapWeek> weeks = buildDiaryHeatmapWeeks(
                    statsService.countWatchedByDateForYear(dataset, year),
                    year
            );

            heatmapDataByYear.put(year, new DiaryHeatmapYearView(
                    year,
                    yearSummary.getWatchedCount(),
                    yearSummary.getActiveDays(),
                    formatBusiestDay(yearSummary),
                    yearSummary.getLongestStreak(),
                    weeks
            ));
        }

        return heatmapDataByYear;
    }

    private Map<Integer, DiaryYearContextView> buildDiaryYearContextData(
            LetterboxdDataset dataset,
            List<Integer> availableDiaryYears
    ) {
        Map<Integer, DiaryYearContextView> yearContextData = new LinkedHashMap<>();

        for (Integer year : availableDiaryYears) {
            yearContextData.put(year, new DiaryYearContextView(
                    year,
                    statsService.averageRatingForYear(dataset, year)
                            .map(this::formatAverageRating)
                            .orElse("Not enough rated entries yet"),
                    formatPercentage(statsService.percentageOfRatingsAtLeastForYear(dataset, year, 4.0)),
                    statsService.findMostWatchedMonthForYear(dataset, year)
                            .map(this::formatYearMonthSummary)
                            .orElse("No viewing data"),
                    statsService.findFavoriteDayOfWeekForYear(dataset, year)
                            .map(this::formatFavoriteDay)
                            .orElse("No viewing data"),
                    statsService.countRewatchesForYear(dataset, year),
                    statsService.countTaggedDiaryEntriesForYear(dataset, year),
                    statsService.findMostUsedTagForYear(dataset, year)
                            .map(Map.Entry::getKey)
                            .orElse("None yet"),
                    formatActiveDayRatio(statsService.activeDayRatioForYear(dataset, year))
            ));
        }

        return yearContextData;
    }

    private Map<Integer, List<Insight>> buildDiaryYearInsightsData(
            LetterboxdDataset dataset,
            List<Integer> availableDiaryYears
    ) {
        Map<Integer, List<Insight>> yearInsightsData = new LinkedHashMap<>();

        for (Integer year : availableDiaryYears) {
            yearInsightsData.put(year, insightService.generateYearInsights(dataset, year));
        }

        return yearInsightsData;
    }

    private List<DiaryHeatmapWeek> buildDiaryHeatmapWeeks(Map<LocalDate, Long> watchedByDate, int year) {
        LocalDate yearStart = LocalDate.of(year, Month.JANUARY, 1);
        LocalDate yearEnd = LocalDate.of(year, Month.DECEMBER, 31);
        LocalDate gridStart = yearStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate gridEnd = yearEnd.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        long maxCount = watchedByDate.values().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);

        List<DiaryHeatmapWeek> weeks = new ArrayList<>();
        List<DiaryHeatmapCell> currentWeek = new ArrayList<>();

        for (LocalDate date = gridStart; !date.isAfter(gridEnd); date = date.plusDays(1)) {
            int watchedCount = watchedByDate.getOrDefault(date, 0L).intValue();
            currentWeek.add(new DiaryHeatmapCell(
                    date,
                    formatHeatmapTooltip(date, watchedCount),
                    watchedCount,
                    toIntensityLevel(watchedCount, maxCount),
                    date.getYear() == year
            ));

            if (currentWeek.size() == 7) {
                weeks.add(new DiaryHeatmapWeek(resolveMonthLabel(currentWeek, year), currentWeek));
                currentWeek = new ArrayList<>();
            }
        }

        return weeks;
    }

    private String formatHeatmapTooltip(LocalDate date, int watchedCount) {
        return "%s - %d %s".formatted(
                date.format(LONG_DATE_FORMATTER),
                watchedCount,
                watchedCount == 1 ? "film" : "films"
        );
    }

    private String formatBusiestDay(DiaryYearSummary summary) {
        if (summary.getBusiestDay() == null) {
            return "No entries yet";
        }

        return "%s (%d)".formatted(
                summary.getBusiestDay().format(DateTimeFormatter.ofPattern("MMMM dd", Locale.ENGLISH)),
                summary.getBusiestDayCount()
        );
    }

    private String resolveMonthLabel(List<DiaryHeatmapCell> weekDays, int year) {
        return weekDays.stream()
                .map(DiaryHeatmapCell::getDate)
                .filter(date -> date.getYear() == year && date.getDayOfMonth() == 1)
                .findFirst()
                .map(date -> date.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH))
                .orElse("");
    }

    private int toIntensityLevel(int watchedCount, long maxCount) {
        if (watchedCount == 0 || maxCount == 0) {
            return 0;
        }

        if (watchedCount == maxCount) {
            return 4;
        }

        double normalizedValue = (watchedCount * 4.0) / maxCount;
        return Math.max(1, (int) Math.ceil(normalizedValue));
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

    private String formatAverageRating(double averageRating) {
        return String.format(Locale.US, "%.1f stars", averageRating);
    }

    private String formatActiveDayRatio(double activeDayRatio) {
        return String.format(Locale.US, "%.0f%% of days active", activeDayRatio * 100.0);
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
