# 🔍 Smart Database Query Optimizer

A Java Spring Boot application that analyzes SQL queries against a live PostgreSQL
database, reads real table statistics from the system catalog, runs `EXPLAIN ANALYZE`,
and recommends indexes with an estimated performance impact — plus a query history
dashboard.

## Features

- **SQL query analyzer** — lightweight parser extracts tables, WHERE/JOIN columns, ORDER BY columns, `SELECT *`, missing `LIMIT`, leading-wildcard `LIKE`.
- **Live table statistics** — reads `pg_class.reltuples` and `pg_indexes` from PostgreSQL's catalog (no full table scan).
- **Index recommendation engine** — suggests composite indexes, skips columns already indexed, estimates improvement (LOW/MEDIUM/HIGH).
- **EXPLAIN ANALYZE integration** — runs real `EXPLAIN (ANALYZE, BUFFERS)` for SELECTs and extracts execution time.
- **Query history** — every analysis is persisted (JPA/PostgreSQL) and browsable via API + dashboard.
- **Performance dashboard** — single-page HTML/JS UI served by Spring Boot at `/`.
- **REST API** — clean endpoints, validation, global exception handling.
- **Dockerized** — `docker-compose up` runs the app + Postgres with a 500k-row seed dataset.

## Tech stack

Java 17 · Spring Boot 3 · Spring Data JPA · PostgreSQL · JDBC · REST · vanilla JS dashboard · Docker · Maven

## Project structure

```
sql-optimizer/
├── src/main/java/com/optimizer/
│   ├── controller/      # REST controllers (analyze, history, health)
│   ├── service/         # MetadataService, ExplainService, IndexAdvisorService, QueryAnalyzerService
│   ├── model/            # JPA entities
│   ├── repository/       # Spring Data repositories
│   ├── dto/               # Request/response DTOs
│   └── util/              # SqlParser (lightweight SQL tokenizer)
├── src/main/resources/
│   ├── application.yml
│   └── static/index.html # Dashboard UI
├── src/test/java/         # JUnit tests for SqlParser
├── db/seed.sql            # Sample schema + 500k seeded orders
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Running locally

### Option A — Docker (recommended, zero setup)

```bash
docker-compose up --build
```

This starts PostgreSQL (seeded with 20k customers / 500k orders) and the app.
Visit **http://localhost:8080**.

### Option B — Manual

1. Start PostgreSQL and create a database:
   ```bash
   createdb optimizer_db
   psql optimizer_db < db/seed.sql
   ```
2. Update credentials in `src/main/resources/application.yml` if needed.
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Visit **http://localhost:8080**.

## API

| Method | Endpoint                  | Description                          |
|--------|----------------------------|---------------------------------------|
| POST   | `/api/v1/query/analyze`    | Analyze a SQL query, returns recommendations |
| GET    | `/api/v1/history`          | Last 50 analyzed queries             |
| GET    | `/api/v1/history/stats`    | Dashboard summary stats              |
| DELETE | `/api/v1/history/{id}`     | Remove a history entry               |
| GET    | `/api/v1/health`           | App + DB connectivity status         |

### Example

```bash
curl -X POST http://localhost:8080/api/v1/query/analyze \
  -H "Content-Type: application/json" \
  -d '{"sql": "SELECT * FROM orders WHERE customer_id = 102 AND order_date > '\''2026-01-01'\'';"}'
```

## Running tests

```bash
mvn test
```

## Roadmap ideas

- Support MySQL/SQL Server dialects
- Detect N+1 query patterns from repeated similar queries in history
- Suggest partial/covering indexes
- Auth + multi-user workspaces
