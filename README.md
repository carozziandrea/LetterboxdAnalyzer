# Letterboxd Analyzer

Letterboxd Analyzer is a Spring Boot web application that turns a real Letterboxd export ZIP into a film report.

It reads the export locally, builds diary-led statistics, surfaces narrative insights, and can optionally enrich part of the dataset with TMDB metadata such as runtime, genres, and directors. TMDB lookups are cached in a persistent H2 database so repeated uploads do not keep re-fetching the same films.

## What it does

The application is built around a simple flow:

1. Upload a single Letterboxd ZIP export.
2. Extract the files the app needs from the archive.
3. Parse `diary.csv`, `ratings.csv`, and `watchlist.csv`.
4. Build a diary-centered dataset.
5. Render:
   - an interactive dashboard
   - yearly diary heatmaps
   - selected-year notes
   - a dedicated `Year in Review` page
6. Optionally enrich a subset of diary entries with TMDB metadata.

## Main features

### Import and parsing

- Single ZIP upload, based on the real Letterboxd export format
- Local parsing of:
  - `diary.csv`
  - `ratings.csv`
  - `watchlist.csv`
- Support for the real column structure used by Letterboxd exports

### Dashboard and diary analytics

- watched by year
- watched by season
- ratings distribution
- watchlist age and oldest watchlist entries
- watchlist added-by-year breakdown
- viewing cadence metrics such as busiest month, favorite day, and longest streak
- rewatch and tag summaries

### Diary heatmap and selected-year reading

- yearly diary heatmap with client-side year switching
- selected-year context, including:
  - average rating
  - percentage of ratings at `4.0+`
  - busiest month
  - favorite viewing day
  - rewatches
  - tagged entries
  - most used tag
  - active-day ratio
- selected-year narrative notes tied directly to the heatmap

### Year in Review

- dedicated route for a single selected year
- editorial layout distinct from the main dashboard
- print-friendly `Print / Save as PDF` flow
- heatmap-centered yearly report with ratings, rhythm, revisits, and optional TMDB notes

### Narrative insights

- whole-dataset insights such as:
  - watchlist shame
  - watchlist backlog
  - best rated year
  - seasonality
  - rewatch habit
- selected-year notes that focus on cadence, rating texture, intensity, and rewatches/tags

### Optional TMDB enrichment

- runtime
- genres
- directors
- persistent H2 cache for fetched metadata

## Screenshots

Placeholders until the UI is fully finalized:

- `[TODO] Upload page`
- `[TODO] Summary dashboard`
- `[TODO] Diary heatmap`
- `[TODO] Year in Review`
- `[TODO] TMDB enrichment section`

Later, this section can become something like:

```md
![Upload page](./docs/screenshots/upload-page.png)
![Summary dashboard](./docs/screenshots/summary-dashboard.png)
![Diary heatmap](./docs/screenshots/diary-heatmap.png)
![Year in Review](./docs/screenshots/year-in-review.png)
```

## Tech stack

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

### Run the app

```bash
mvn spring-boot:run
```

Then open:

- [http://localhost:8080](http://localhost:8080)

### Optional TMDB setup

TMDB is optional. If you want runtime, genres, and directors, create:

- [src/main/resources/application-local.properties](C:\Users\andrea\Documents\Codex\2026-05-13\files-mentioned-by-the-user-letterboxd\src\main\resources\application-local.properties)

with:

```properties
tmdb.api-read-token=YOUR_TMDB_READ_ACCESS_TOKEN
```

This file is ignored by Git and imported automatically if present.

### H2 cache

TMDB metadata is cached in a file-based H2 database at:

- `data/letterboxd-cache`

You can inspect it through:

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
- H2-backed metadata caching

## Notes on the approach

A few implementation choices are intentional:

- The app works with the real Letterboxd ZIP export rather than a custom input format.
- The diary is treated as the center of the analysis, so yearly viewing patterns are first-class.
- TMDB enrichment is optional and bounded for responsiveness.
- Persistent caching keeps enrichment useful across sessions instead of making every upload start from zero.
- The dashboard and the `Year in Review` serve different purposes:
  - `summary` is exploratory
  - `Year in Review` is more focused and printable

## Roadmap

Possible next steps:

- richer diary-led insights
- stronger genre/director storytelling from TMDB enrichment
- further polish for the printable annual report
- public deployment
