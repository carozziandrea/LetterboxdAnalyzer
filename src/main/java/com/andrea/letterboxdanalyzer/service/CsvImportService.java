package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.LetterboxdDataset;
import com.andrea.letterboxdanalyzer.parser.RatingsCsvParser;
import com.andrea.letterboxdanalyzer.parser.WatchedCsvParser;
import com.andrea.letterboxdanalyzer.parser.WatchlistCsvParser;

import java.io.Reader;

public class CsvImportService {

    private final WatchedCsvParser watchedCsvParser;
    private final RatingsCsvParser ratingsCsvParser;
    private final WatchlistCsvParser watchlistCsvParser;

    public CsvImportService(
            WatchedCsvParser watchedCsvParser,
            RatingsCsvParser ratingsCsvParser,
            WatchlistCsvParser watchlistCsvParser
    ) {
        this.watchedCsvParser = watchedCsvParser;
        this.ratingsCsvParser = ratingsCsvParser;
        this.watchlistCsvParser = watchlistCsvParser;
    }

    public LetterboxdDataset importDataset(
            Reader watchedReader,
            Reader ratingsReader,
            Reader watchlistReader
    ) {
        return new LetterboxdDataset(
                watchedCsvParser.parse(watchedReader),
                ratingsCsvParser.parse(ratingsReader),
                watchlistCsvParser.parse(watchlistReader)
        );
    }
}
