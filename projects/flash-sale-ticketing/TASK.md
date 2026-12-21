# TASK — Milestone 01: Minimal Skeleton

Build the **smallest runnable vertical slice** inside `projects/flash-sale-ticketing/app/`.
Read [docs/01-minimal-skeleton.md](./docs/01-minimal-skeleton.md) first for official Spring Boot 4 + Oracle specs and pitfalls.

## Deliverables (Build Inside `app/`)

1. **Local Oracle DB (`FREEPDB1`):**
   - Install **Oracle AI Database Free (26ai)** on Windows.
   - Connect to `localhost:1521/FREEPDB1` as `system` and create a dedicated local user (e.g., `flashsale`) with `CONNECT`, `RESOURCE`, and `QUOTA UNLIMITED ON USERS`.
   - Set `DB_PASSWORD` in your shell environment (never commit passwords to Git).

2. **Maven Project (`app/pom.xml`):**
   - `spring-boot-starter-parent` **4.0.10**, `<java.version>25</java.version>`.
   - Dependencies: `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `com.oracle.database.jdbc:ojdbc17`.

3. **Config (`app/src/main/resources/application.properties`):**
   - Oracle Thin JDBC URL targeting `FREEPDB1`.
   - Credentials via `${DB_PASSWORD}` (no hardcoded secrets).
   - `spring.jpa.open-in-view=false`.

4. **Minimal 2-Table Schema + Entities:**
   - `EVENTS` (`id`, `name`, `total_seats`, `available_seats`) — seed **1** event row with `100` seats.
   - `TICKET_ORDERS` (`id`, `event_id` FK, `buyer_id`, `created_at`).
   - Do **NOT** add locking yet — keep the naive read-check-decrement logic so Milestone 2 can prove overselling!

5. **Single Critical-Path Endpoint:**
   - `POST /api/tickets/buy` accepting JSON body `{ "eventId": 1, "buyerId": "user-1" }`.
   - Reads the event, checks `availableSeats > 0`, decrements `availableSeats` by 1, inserts 1 row into `TICKET_ORDERS`:
     - If sold: return HTTP `201 Created` with order info + remaining seats.
     - If `availableSeats <= 0`: return HTTP `409 Conflict` with `"Sold Out"`.

## Explicit Non-Goals (Do NOT Build in M1)
- No Spring Security / JWT yet (that's Milestone 4).
- No `@Lock`, `@Version`, or `FOR UPDATE` yet (we need the naive bug to reproduce in Milestone 2).
- No extra entities, no front-end, no payment/email/user CRUD, no Redis.

## Acceptance Criteria (for `check`)
- `mvn -f projects/flash-sale-ticketing/app/pom.xml clean compile` succeeds on Java 25.
- App boots cleanly and connects to Oracle `FREEPDB1` (no `ORA-01017`, `ORA-01950`, or `open-in-view` warning).
- Calling `POST /api/tickets/buy` once returns `201 Created`, decrements `EVENTS.AVAILABLE_SEATS` from `100` to `99`, and inserts exactly `1` row into `TICKET_ORDERS`.
- When `AVAILABLE_SEATS` is `0`, `POST /api/tickets/buy` returns `409 Conflict`.

Type `check` once your files are saved (or `check` after installing Oracle + running the smoke test).
