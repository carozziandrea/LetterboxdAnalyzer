package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;

import java.util.Optional;

public interface TmdbCacheStore {

    Optional<TmdbMovieDetails> findMovieDetails(String movieKey);

    void saveMovieDetails(String movieKey, String title, Integer releaseYear, TmdbMovieDetails details);
}
