package com.andrea.letterboxdanalyzer.controller;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.model.Season;
import com.andrea.letterboxdanalyzer.service.CsvImportService;
import com.andrea.letterboxdanalyzer.service.InsightService;
import com.andrea.letterboxdanalyzer.service.LetterboxdExportPayload;
import com.andrea.letterboxdanalyzer.service.LetterboxdZipService;
import com.andrea.letterboxdanalyzer.service.StatsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class UploadController {

    private final LetterboxdZipService letterboxdZipService;
    private final CsvImportService csvImportService;
    private final StatsService statsService;
    private final InsightService insightService;

    public UploadController(
            LetterboxdZipService letterboxdZipService,
            CsvImportService csvImportService,
            StatsService statsService,
            InsightService insightService
    ) {
        this.letterboxdZipService = letterboxdZipService;
        this.csvImportService = csvImportService;
        this.statsService = statsService;
        this.insightService = insightService;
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

        model.addAttribute("watchedCount", dataset.getWatchedEntries().size());
        model.addAttribute("ratingCount", dataset.getRatingEntries().size());
        model.addAttribute("watchlistCount", dataset.getWatchlistEntries().size());
        model.addAttribute("watchedByYear", statsService.countWatchedByYear(dataset));
        model.addAttribute("ratingsDistribution", statsService.countRatingsDistribution(dataset));
        model.addAttribute("watchedBySeason", statsService.countWatchedBySeason(dataset));
        model.addAttribute("watchlistShameInsight", insightService.generateWatchlistShameInsight(dataset).orElse(null));
        model.addAttribute("personalRatingAverageInsight", insightService.generatePersonalRatingAverageInsight(dataset).orElse(null));
        model.addAttribute("bestRatedYearInsight", insightService.generateBestRatedYearInsight(dataset).orElse(null));
        model.addAttribute("seasonalityInsight", insightService.generateSeasonalityInsight(dataset).orElse(null));
        model.addAttribute("watchedByYearLabels", statsService.countWatchedByYear(dataset).keySet());
        model.addAttribute("watchedByYearValues", statsService.countWatchedByYear(dataset).values());
        model.addAttribute("ratingsDistributionLabels", statsService.countRatingsDistribution(dataset).keySet());
        model.addAttribute("ratingsDistributionValues", statsService.countRatingsDistribution(dataset).values());
        model.addAttribute("watchedBySeasonLabels", seasonLabels(statsService.countWatchedBySeason(dataset)));
        model.addAttribute("watchedBySeasonValues", statsService.countWatchedBySeason(dataset).values());
        return "summary";
    }

    private List<String> seasonLabels(Map<Season, Long> watchedBySeason) {
        return watchedBySeason.keySet().stream()
                .map(season -> season.name().charAt(0) + season.name().substring(1).toLowerCase(Locale.ENGLISH))
                .toList();
    }
}
