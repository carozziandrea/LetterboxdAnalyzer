package com.andrea.letterboxdanalyzer.model;

import java.util.List;
import java.util.Objects;

public class TmdbMovieDetails {

    private final int runtimeMinutes;
    private final List<String> genres;
    private final String director;

    public TmdbMovieDetails(int runtimeMinutes, List<String> genres, String director) {
        this.runtimeMinutes = runtimeMinutes;
        this.genres = List.copyOf(Objects.requireNonNull(genres, "genres must not be null"));
        this.director = director;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public List<String> getGenres() {
        return genres;
    }

    public String getDirector() {
        return director;
    }
}
