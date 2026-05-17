package com.andrea.letterboxdanalyzer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "tmdb_movie_cache")
public class TmdbMovieCacheEntity {

    @Id
    @Column(name = "movie_key", nullable = false, length = 300)
    private String movieKey;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "release_year")
    private Integer releaseYear;

    @Column(name = "runtime_minutes", nullable = false)
    private int runtimeMinutes;

    @Column(length = 200)
    private String director;

    @Column(name = "genres_json", nullable = false, columnDefinition = "CLOB")
    private String genresJson;

    @Column(name = "cached_at", nullable = false)
    private LocalDateTime cachedAt;

    protected TmdbMovieCacheEntity() {
    }

    public TmdbMovieCacheEntity(
            String movieKey,
            String title,
            Integer releaseYear,
            int runtimeMinutes,
            String director,
            String genresJson,
            LocalDateTime cachedAt
    ) {
        this.movieKey = movieKey;
        this.title = title;
        this.releaseYear = releaseYear;
        this.runtimeMinutes = runtimeMinutes;
        this.director = director;
        this.genresJson = genresJson;
        this.cachedAt = cachedAt;
    }

    public String getMovieKey() {
        return movieKey;
    }

    public String getTitle() {
        return title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public String getDirector() {
        return director;
    }

    public String getGenresJson() {
        return genresJson;
    }

    public LocalDateTime getCachedAt() {
        return cachedAt;
    }
}
