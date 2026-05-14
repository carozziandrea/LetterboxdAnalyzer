package com.andrea.letterboxdanalyzer.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class TmdbClient implements MovieMetadataClient {

    private final TmdbProperties tmdbProperties;
    private final RestClient restClient;

    @Autowired
    public TmdbClient(TmdbProperties tmdbProperties, RestClient.Builder restClientBuilder) {
        this.tmdbProperties = tmdbProperties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(tmdbProperties.getConnectTimeoutMillis());
        requestFactory.setReadTimeout(tmdbProperties.getReadTimeoutMillis());

        this.restClient = restClientBuilder
                .baseUrl(tmdbProperties.getBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .requestFactory(requestFactory)
                .build();
    }

    TmdbClient(TmdbProperties tmdbProperties, RestClient restClient) {
        this.tmdbProperties = tmdbProperties;
        this.restClient = restClient;
    }

    @Override
    public boolean isConfigured() {
        return !tmdbProperties.getApiReadToken().isBlank();
    }

    @Override
    public Optional<TmdbMovieDetails> findMovieDetails(String title, Integer releaseYear) {
        if (!isConfigured() || title == null || title.isBlank()) {
            return Optional.empty();
        }

        try {
            SearchResponse searchResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/movie")
                            .queryParam("query", title)
                            .queryParam("language", "en-US")
                            .queryParamIfPresent("year", Optional.ofNullable(releaseYear))
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tmdbProperties.getApiReadToken())
                    .retrieve()
                    .body(SearchResponse.class);

            if (searchResponse == null || searchResponse.results == null || searchResponse.results.isEmpty()) {
                return Optional.empty();
            }

            SearchMovieResult bestMatch = searchResponse.results.stream()
                    .min(Comparator.comparingInt(result -> scoreMatch(result, title, releaseYear)))
                    .orElse(null);

            if (bestMatch == null) {
                return Optional.empty();
            }

            MovieDetailsResponse detailsResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/{movieId}")
                            .queryParam("append_to_response", "credits")
                            .queryParam("language", "en-US")
                            .build(bestMatch.id))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tmdbProperties.getApiReadToken())
                    .retrieve()
                    .body(MovieDetailsResponse.class);

            if (detailsResponse == null) {
                return Optional.empty();
            }

            List<String> genres = detailsResponse.genres == null
                    ? List.of()
                    : detailsResponse.genres.stream()
                    .map(genre -> genre.name)
                    .toList();

            String director = null;
            if (detailsResponse.credits != null && detailsResponse.credits.crew != null) {
                director = detailsResponse.credits.crew.stream()
                        .filter(crew -> "Director".equalsIgnoreCase(crew.job))
                        .map(crew -> crew.name)
                        .findFirst()
                        .orElse(null);
            }

            return Optional.of(new TmdbMovieDetails(detailsResponse.runtime, genres, director));
        } catch (RestClientException exception) {
            return Optional.empty();
        }
    }

    private int scoreMatch(SearchMovieResult result, String expectedTitle, Integer expectedYear) {
        int score = 0;
        if (result.title == null || !result.title.equalsIgnoreCase(expectedTitle)) {
            score += 10;
        }

        Integer resultYear = extractYear(result.releaseDate);
        if (expectedYear != null && !expectedYear.equals(resultYear)) {
            score += 5;
        }

        return score;
    }

    private Integer extractYear(String releaseDate) {
        if (releaseDate == null || releaseDate.isBlank() || releaseDate.length() < 4) {
            return null;
        }

        return Integer.valueOf(releaseDate.substring(0, 4));
    }

    static class SearchResponse {
        public List<SearchMovieResult> results;
    }

    static class SearchMovieResult {
        public int id;
        public String title;
        @JsonProperty("release_date")
        public String releaseDate;
    }

    static class MovieDetailsResponse {
        public int runtime;
        public List<GenreResponse> genres;
        public CreditsResponse credits;
    }

    static class GenreResponse {
        public String name;
    }

    static class CreditsResponse {
        public List<CrewMemberResponse> crew;
    }

    static class CrewMemberResponse {
        public String job;
        public String name;
    }
}
