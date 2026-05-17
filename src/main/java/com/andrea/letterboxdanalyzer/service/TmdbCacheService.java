package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.model.TmdbMovieCacheEntity;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import com.andrea.letterboxdanalyzer.repository.TmdbMovieCacheRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TmdbCacheService implements TmdbCacheStore {

    private final TmdbMovieCacheRepository tmdbMovieCacheRepository;
    private final ObjectMapper objectMapper;

    public TmdbCacheService(TmdbMovieCacheRepository tmdbMovieCacheRepository, ObjectMapper objectMapper) {
        this.tmdbMovieCacheRepository = tmdbMovieCacheRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<TmdbMovieDetails> findMovieDetails(String movieKey) {
        return tmdbMovieCacheRepository.findById(movieKey)
                .map(this::toMovieDetails);
    }

    @Override
    public void saveMovieDetails(String movieKey, String title, Integer releaseYear, TmdbMovieDetails details) {
        TmdbMovieCacheEntity entity = new TmdbMovieCacheEntity(
                movieKey,
                title,
                releaseYear,
                details.getRuntimeMinutes(),
                details.getDirector(),
                serializeGenres(details.getGenres()),
                LocalDateTime.now()
        );

        tmdbMovieCacheRepository.save(entity);
    }

    private TmdbMovieDetails toMovieDetails(TmdbMovieCacheEntity entity) {
        return new TmdbMovieDetails(
                entity.getRuntimeMinutes(),
                deserializeGenres(entity.getGenresJson()),
                entity.getDirector()
        );
    }

    private String serializeGenres(List<String> genres) {
        try {
            return objectMapper.writeValueAsString(genres);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize TMDB genres", exception);
        }
    }

    private List<String> deserializeGenres(String genresJson) {
        try {
            return objectMapper.readValue(genresJson, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to deserialize TMDB genres", exception);
        }
    }
}
