# USDS eCFR Analyzer (Demo)

**Stack:** Java 17, Spring Boot 3, H2 (swap to Postgres), REST API + static HTML.

## What it does
- Ingests (mock) eCFR-by-agency data and stores a **Snapshot**.
- Computes per-agency metrics:
  - `wordCount`
  - `checksumSha256`
  - `readability` (Flesch Reading Ease approx)
  - `churn` (custom): Jaccard distance vs previous snapshot to flag *regulatory churn*.
- Exposes APIs for agencies, metrics by snapshot, and trend per agency.
- Tiny UI at `/` to run mock ingest and view results.

> Replace the mock ingestion in `EcfrService.ingestTodayMock()` with real eCFR API aggregation.

## Run
```bash
./mvnw spring-boot:run  # or: mvn spring-boot:run
# open http://localhost:8080
```

## Future Enhancements
- The history view is not fully functional. With more time, we would like to implement the following:
  - Ingest data for multiple dates to create a history of metric snapshots.
  - Create a new endpoint, `/api/history/wordcount/{agencyId}`, that returns a list of word counts over time.
  - Visualize the word count history in a chart on the frontend.
