package com.andrea.letterboxdanalyzer.controller;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.service.CsvImportService;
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

@Controller
public class UploadController {

    private final LetterboxdZipService letterboxdZipService;
    private final CsvImportService csvImportService;
    private final StatsService statsService;

    public UploadController(
            LetterboxdZipService letterboxdZipService,
            CsvImportService csvImportService,
            StatsService statsService
    ) {
        this.letterboxdZipService = letterboxdZipService;
        this.csvImportService = csvImportService;
        this.statsService = statsService;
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
        return "summary";
    }
}
