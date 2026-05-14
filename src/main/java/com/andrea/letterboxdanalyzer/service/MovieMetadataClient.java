package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;

import java.util.Optional;

public interface MovieMetadataClient {

    boolean isConfigured();

    Optional<TmdbMovieDetails> findMovieDetails(String title, Integer releaseYear);
}
