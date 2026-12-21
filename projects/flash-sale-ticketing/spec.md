# High-Concurrency Flash-Sale Ticketing Engine — Engineering Spec & Roadmap

Stack:
- Java 25 LTS (`C:\Program Files\Java\jdk-25.0.3`, Maven 3.9.16)
- Spring Boot 4.x (`spring-boot-starter-webmvc`, Spring Data JPA, Spring Security OAuth2 Resource Server / JWT)
- Oracle Database (`com.oracle.database.jdbc:ojdbc17` — compatible with Oracle 19c / 21c / 23ai / 26ai)
- Load Verification: Locust (Python 3.12 already installed) or Grafana k6 (user choice)

Official Sources:
- https://docs.spring.io/spring-boot/reference/index.html
- https://docs.spring.io/spring-boot/reference/howto/data-access.html#howto.data-access.datasource
- https://docs.spring.io/spring-boot/appendix/application-properties/index.html
- https://github.com/spring-projects/spring-boot/blob/main/MIGRATING.md
- https://docs.spring.io/spring-data/jpa/reference/getting-started.html
- https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html
- https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- https://docs.locust.io/
- https://grafana.com/docs/k6/latest/using-k6/thresholds/
- Oracle Database Concepts / SQL Language Reference (`FOR UPDATE` / `NOWAIT` / `SKIP LOCKED`, `ojdbc17`) — exact version URL to be pinned once Oracle DB version (19c / 21c / 23ai Free / Autonomous) is confirmed.

## The Domain & Core Engineering Problems

- **Domain:** Flash-sale concert ticketing API that sells **100 tickets** under a burst of **1,000 req/s** (up to **10,000 total concurrent requests**) targeting the exact same inventory window.
- **Problems This Forces:**
  1. **Oracle Concurrency & Locking:** Naive read-check-decrement code under Read Committed allows concurrent transactions to read stale remaining counts, causing **overselling** (e.g., 105 tickets sold for 100 seats) or **lock contention/timeouts** (`ORA-00054`). Must guarantee strict inventory conservation using Oracle-native locking (`SELECT ... FOR UPDATE` / `NOWAIT` / `SKIP LOCKED`), optimistic locking (`@Version`), or atomic conditional updates + DB `CHECK` constraints.
  2. **Stateless JWT Auth Under Load:** Every buy request must verify a signed JWT *before* touching inventory, without hitting the database per auth check or collapsing request latency under 1,000 req/s.
  3. **Connection Pool & Load Proof:** Naive defaults stall when HTTP threads outnumber Oracle JDBC connections. Must tune HikariCP (`spring.datasource.hikari.*`) and prove correctness via automated load verification.
- **Verification / Load Spec:**
  - Burst test at **1,000 requests/second** against an event seeded with **100 tickets**:
    - Exactly **100** HTTP `201 Created` responses (exact 100 rows in `TICKET_ORDER`)
    - Remaining requests return clean HTTP `409 Conflict` (`"Sold Out"`) — **0 oversells**, **0 negative inventory**
    - **0** unhandled HTTP `5xx` errors or server crashes
    - All unauthenticated / tampered JWT requests rejected with HTTP `401 Unauthorized` before DB access
- **Explicit Non-Goals (Anti-Bloat):**
  - No front-end, no HTML/CSS, no wireframes
  - No payment gateway, email service, user registration/CRUD, event search, or seat-map UI
  - Minimal schema only: `EVENTS` (inventory row) + `TICKET_ORDERS` (issued tickets) — no extra entities until a milestone demands it
  - No premature Redis / Kafka / microservices — solve concurrency honestly in **Spring Boot + Oracle** first

## Pace & ETA Dashboard

| Metric | Value |
| --- | --- |
| Start Date | 2026-12-21 |
| Total Milestones | 6 |
| Completed | 0 |
| Progress % | 0% |
| Current Pace (milestones/week) | Calibrating (need >= 1 completed milestone) |
| Estimated Time Remaining | Calibrating (need >= 1 completed milestone) |

- Formula: `Pace = Completed Milestones / max(1, Weeks Elapsed)`; `ETA = Remaining Milestones / Pace` (display `Calibrating (need >= 1 completed milestone)` until the first milestone finishes).

## Milestone Roadmap

- [ ] 01-minimal-skeleton | Status: In Progress | Started: 2026-12-21 | Completed: - | Avg Score: -
- [ ] 02-reproduce-overselling | Status: Not Started | Started: - | Completed: - | Avg Score: -
- [ ] 03-oracle-locking-and-isolation | Status: Not Started | Started: - | Completed: - | Avg Score: -
- [ ] 04-stateless-jwt-auth | Status: Not Started | Started: - | Completed: - | Avg Score: -
- [ ] 05-pool-tuning-and-load-proof | Status: Not Started | Started: - | Completed: - | Avg Score: -
- [ ] 06-idempotency-and-hardening | Status: Not Started | Started: - | Completed: - | Avg Score: -

## Session Log

| Date | Milestone | Checks / Runs | Avg Score | Notes |
| --- | --- | --- | --- | --- |
