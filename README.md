# Letterboxd Analyzer

Letterboxd Analyzer is a Spring Boot web application that turns a real Letterboxd export ZIP into a personal film report.

The app parses the export locally, builds diary-focused statistics, surfaces narrative insights, and can optionally enrich entries with TMDB metadata such as runtime, genres, and directors. TMDB results are cached in a persistent H2 database so repeated uploads do not trigger the same lookups again and again.

## Overview

The project is built around a simple workflow:

1. Upload a single Letterboxd ZIP export.
2. Extract the CSV files the app needs.
3. Build a dataset around diary, ratings, and watchlist activity.
4. Render a dashboard with charts, yearly diary views, and curated observations.
5. Optionally enrich part of the dataset with TMDB metadata.

## Screenshots

Placeholders for the final screenshots:

- `[TODO] Upload page screenshot`
- `[TODO] Summary dashboard screenshot`
- `[TODO] Diary heatmap screenshot`
- `[TODO] TMDB enrichment section screenshot`

If you want, you can replace this section later with something like:

```md
![Upload page](./docs/screenshots/upload-page.png)
![Summary dashboard](./docs/screenshots/summary-dashboard.png)
![Diary heatmap](./docs/screenshots/diary-heatmap.png)
```

## Current features

### Import flow

- Upload a single Letterboxd ZIP export
- Extract and parse:
  - `diary.csv`
  - `ratings.csv`
  - `watchlist.csv`
- Support the real Letterboxd export column format

### Diary and dashboard analytics

- Watched by year
- Ratings distribution
- Watched by season
- Watchlist age and oldest watchlist entries
- Yearly diary heatmap with year selector
- Year-specific diary context:
  - average rating
  - high-rating share
  - busiest month
  - favorite viewing day
  - rewatches
  - tags
  - active-day ratio

### Narrative insights

- Whole-dataset insights such as:
  - watchlist shame
  - watchlist backlog
  - best rated year
  - rewatch habit
  - seasonality
- Selected-year diary notes tied to the heatmap

### Optional TMDB enrichment

- Runtime
- Genres
- Director
- Persistent H2 cache for fetched metadata

## Stack

- Java 21
- Spring Boot
- Maven
- Thymeleaf
- Chart.js
- OpenCSV
- Spring Data JPA
- H2
- JUnit 5
- AssertJ

## Local setup

### Run the application

```bash
mvn spring-boot:run
```

Then open:

- [http://localhost:8080](http://localhost:8080)

### TMDB configuration

TMDB is optional. If you want runtime, genres, and directors, create:

- [src/main/resources/application-local.properties](C:\Users\andrea\Documents\Codex\2026-05-13\files-mentioned-by-the-user-letterboxd\src\main\resources\application-local.properties)

Example:

```properties
tmdb.api-read-token=YOUR_TMDB_READ_ACCESS_TOKEN
```

This file is ignored by Git and imported automatically if present.

### H2 cache

TMDB metadata is cached in a file-based H2 database:

- `data/letterboxd-cache`

You can inspect it through the H2 console:

- [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

Use:

```text
JDBC URL: jdbc:h2:file:./data/letterboxd-cache
User Name: sa
Password: (leave empty)
```

## Testing

Run the full test suite with:

```bash
mvn test
```

The suite covers:

- domain models
- CSV parsing
- dataset assembly
- statistics
- insights
- upload flow
- TMDB enrichment
- H2 cache persistence

## Project notes

Some implementation choices are deliberate:

- The app works on the real Letterboxd ZIP export rather than a custom input format.
- The diary is the center of the analysis, so yearly viewing patterns and year-specific notes are treated as first-class features.
- TMDB enrichment is optional and constrained for responsiveness.
- Persistent caching avoids repeating the same third-party lookups across sessions.

## Roadmap

Possible next steps:

- richer heatmap interactions
- additional diary-led insights
- stronger TMDB-driven genre/director storytelling
- printable or exportable report view
- public deployment
