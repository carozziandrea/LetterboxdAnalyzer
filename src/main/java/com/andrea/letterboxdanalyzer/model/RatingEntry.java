package com.andrea.letterboxdanalyzer.model;

import java.util.Objects;

public class RatingEntry {

    private final String title;
    private final Integer releaseYear;
    private final double rating;

    public RatingEntry(String title, Integer releaseYear, double rating) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        validateRating(rating);
        this.releaseYear = releaseYear;
        this.rating = rating;
    }

    private void validateRating(double rating) {
        if (rating < 0.5 || rating > 5.0) {
            throw new IllegalArgumentException("rating must be between 0.5 and 5.0");
        }
    }

    public String getTitle() {
        return title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public double getRating() {
        return rating;
    }
}
