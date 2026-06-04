# Employee Performance Tracker API

A Spring Boot REST API for HR teams to track employee performance reviews, goals, and cycle summaries.

---

## Running Locally

```bash
./mvnw spring-boot:run
```

App starts on `http://localhost:8080`. Uses H2 in-memory by default — no setup needed.  
H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:performancedb`)

---

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/employees` | Create an employee |
| POST | `/reviews` | Submit a performance review |
| GET | `/employees/{id}/reviews` | All reviews for an employee with cycle details |
| GET | `/cycles/{id}/summary` | Avg rating, top performer, goal counts |
| GET | `/employees?department=X&minRating=Y` | Filter by dept and min avg rating |

### Sample requests

**Create Employee**
```json
POST /employees
{
  "name": "Priya Sharma",
  "department": "Engineering",
  "role": "SDE-2",
  "joiningDate": "2022-03-15"
}
```

**Submit Review**
```json
POST /reviews
{
  "employeeId": 1,
  "cycleId": 1,
  "rating": 4,
  "reviewerNotes": "Delivered Promotions API epic ahead of schedule."
}
```

---

## Assumptions

- Review cycles are created directly via DB/seed data (no CRUD endpoint specified; trivial to add if needed).
- An employee **can** have multiple reviews in the same cycle (e.g. mid-cycle check-in + final review). The summary averages all of them.
- `GET /employees?department=X&minRating=Y` — employees with **no reviews** are excluded since they have no meaningful rating.
- `joiningDate` must be today or in the past.

---

## System Design

### How would you scale this for 500 concurrent managers running reports?

The bottleneck during peak performance season is the summary/reporting queries, not writes. A few practical steps:

1. **Read replicas** — route all `GET` endpoints to a PostgreSQL read replica. Spring's `@Transactional(readOnly = true)` already marks those paths; adding a routing datasource is straightforward.
2. **Connection pooling** — tune HikariCP pool size appropriately; default of 10 is too low for 500 concurrent users.
3. **Horizontal scaling** — run 2–3 instances behind a load balancer (the app is stateless, so this is zero-effort). Session affinity is not needed.
4. **Async reporting** — for heavy cross-cycle reports, accept the request and return a job ID; compute async and let the manager poll or receive a notification. Avoids timeout under load.

### If `GET /cycles/{id}/summary` gets slow at 100k+ reviews?

The query aggregates AVG and GROUP BY across a large table. Fixes in order of effort:

1. **Indexes already in place** — `idx_reviews_cycle` and `idx_goals_cycle_status` cover the WHERE clause. Verify EXPLAIN ANALYZE isn't doing a seq scan.
2. **Materialized summary table** — maintain a `cycle_summary_cache` table updated by a scheduled job (or trigger) every few minutes. The GET endpoint reads from this instead of scanning 100k rows.
3. **Partial indexes** — if querying only active cycles, a partial index on `cycle_id WHERE submitted_at > '...'` shrinks the scan.
4. **Pagination on sub-queries** — for top-performer calculation across many employees, limit candidates using a covering index before sorting.

### Where would you add caching?

| What to cache | Where | TTL |
|---|---|---|
| `GET /cycles/{id}/summary` | Redis (Spring Cache `@Cacheable`) | 5–10 min; evict on new review for that cycle |
| `GET /employees/{id}/reviews` | Redis | 2 min; evict on new review for that employee |
| `GET /employees?department=X&minRating=Y` | In-process (Caffeine) | 1 min; acceptable stale window for filter results |

Key insight: cache at the **service layer** (`@Cacheable` on service methods), not the controller, so cache hits never reach the DB. For summary data that's expensive to compute, Redis with a short TTL gives a good freshness/performance balance. Don't cache `POST` responses.

---

## Tech Stack

- Java 17, Spring Boot 3.2, Spring Data JPA
- H2 (default) / PostgreSQL (production)
- Lombok, Bean Validation
- JUnit 5 + MockMvc for integration tests
