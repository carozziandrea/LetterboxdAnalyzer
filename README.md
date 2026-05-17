# Letterboxd Analyzer

Letterboxd Analyzer is a Spring Boot web app that turns a real Letterboxd export ZIP into a personal film report.

Upload your export once, and the app builds a dashboard around your diary: yearly viewing patterns, rating behavior, watchlist backlog, rewatch habits, and a curated set of narrative insights. When TMDB is configured, it also enriches entries with runtime, genres, and directors, with a persistent H2 cache to avoid repeated lookups across sessions.

## Why this project stands out

- It works on a **real-world export format**, not synthetic mock data.
- It combines **CSV parsing, data modeling, analytics, web UI, external APIs, and persistent caching**.
- It produces something immediately demoable: a **personal movie dashboard** with both charts and narrative observations.
- It is intentionally built in **small, test-backed increments**, which makes the codebase easier to discuss in an interview.

## Current features

### Import and parsing

- Upload a single **Letterboxd ZIP export**
- Extract and parse:
  - `diary.csv`
  - `ratings.csv`
  - `watchlist.csv`
- Handle the real Letterboxd column format used in exported files

### Dashboard and analytics

- Yearly, monthly, weekday, and seasonal viewing breakdowns
- Ratings distribution
- Watchlist age and oldest entries
- Viewing cadence:
  - busiest month
  - favorite day of the week
  - longest streak
- Diary details:
  - rewatches
  - tagged entries
  - most used tag
- **Yearly diary heatmap** with year selector

### Curated insights

- Watchlist shame
- Watchlist backlog
- Best rated year
- Rating behavior
- Viewing cadence
- Rewatch habit
- Seasonal viewing observation

### TMDB enrichment

- Optional enrichment with:
  - runtime
  - genres
  - director
- Persistent **H2 cache** for TMDB results
- Cache survives application restarts and machine reboots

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

### 1. Run the app

```bash
mvn spring-boot:run
```

Then open:

- [http://localhost:8080](http://localhost:8080)

### 2. Optional TMDB configuration

Create a local-only file at:

- [src/main/resources/application-local.properties](C:\Users\andrea\Documents\Codex\2026-05-13\files-mentioned-by-the-user-letterboxd\src\main\resources\application-local.properties)

Example:

```properties
tmdb.api-read-token=YOUR_TMDB_READ_ACCESS_TOKEN
```

This file is ignored by Git and imported automatically by Spring Boot.

### 3. H2 cache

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

## Portfolio highlights

This project is designed to be portfolio-ready because it demonstrates:

- backend development in Spring Boot
- parsing and validation of user-supplied files
- modeling of real data workflows
- data aggregation and insight generation
- UI rendering with Thymeleaf and Chart.js
- integration with a third-party movie API
- persistent caching with H2
- iterative, test-driven development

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

## Roadmap

Possible next steps:

- richer diary heatmap interactions
- more selective and original narrative insights
- stronger TMDB-based genre/director storytelling
- printable/exportable report view
- deployable online demo
