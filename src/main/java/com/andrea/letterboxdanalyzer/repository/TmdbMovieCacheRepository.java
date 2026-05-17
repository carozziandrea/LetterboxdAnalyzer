package com.andrea.letterboxdanalyzer.repository;

import com.andrea.letterboxdanalyzer.model.TmdbMovieCacheEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TmdbMovieCacheRepository extends JpaRepository<TmdbMovieCacheEntity, String> {
}
