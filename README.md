# Letterboxd Analyzer

Letterboxd Analyzer is a Spring Boot web application that imports Letterboxd CSV exports and turns them into personal statistics and narrative insights.

## Goals

- Practice Java and Spring Boot with a project that feels personal and portfolio-ready.
- Build the application incrementally with tests and small Git commits.
- Start from local CSV parsing and analytics, then grow into richer insights and external enrichments.

## Planned v1

- Upload `watched.csv`, `ratings.csv`, and `watchlist.csv`
- Parse and validate supported Letterboxd exports
- Compute personal stats and insights
- Render a small dashboard with Thymeleaf and Chart.js

## Stack

- Java 21
- Spring Boot
- Maven
- Thymeleaf
- OpenCSV
- JUnit 5 / Spring Boot Test / AssertJ

## Development roadmap

The repository follows an incremental roadmap:

1. Spring Boot project setup
2. CSV domain model and fixtures
3. CSV parsing and dataset assembly
4. Statistics and insight engine
5. Web upload flow and dashboard
6. UI polish and future TMDB enrichment
