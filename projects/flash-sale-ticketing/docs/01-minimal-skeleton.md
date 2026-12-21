# 01 — Minimal Skeleton (Spring Boot 4 + Oracle DB)

Official References:
- https://docs.spring.io/spring-boot/reference/index.html
- https://docs.spring.io/spring-boot/reference/howto/data-access.html#howto.data-access.datasource
- https://docs.spring.io/spring-boot/appendix/application-properties/index.html
- https://github.com/spring-projects/spring-boot/blob/main/MIGRATING.md
- https://docs.spring.io/spring-data/jpa/reference/getting-started.html
- https://www.oracle.com/database/technologies/oracle-ai-database-software-downloads.html

## 1. First Principles (Beginner-Friendly Guide: Why This Exists & How It Works)

### Imagine a Real Concert Box Office
Think of your Spring Boot app as a **concert ticket counter** and Oracle Database as the **master ledger book** locked in the back room:
- A fan walks up (`HTTP POST /api/tickets/buy`) and says *"Give me 1 ticket for Event #1."*
- Before we hire security guards (JWT auth), buy velvet ropes (locking), or test a 1,000-person stampede (k6), we first prove **one single fan** can walk up, buy **one ticket**, and have the ledger update from `100` to `99` without errors.

That tiny end-to-end working slice is called a **vertical slice**.

### The Problem With Building Everything at Once
If you build JWT login, database locking, retries, and caching all on day one and something breaks, you won't know **which layer** is broken:
- Did Oracle refuse the password?
- Did Spring Boot 4 fail to find a library?
- Did a security rule silently block your request?
- Did your SQL table fail to create?

Building a **minimal, "dumb" baseline first** gives you two superpowers:
1. If something breaks, there are only a few moving parts — easy to pinpoint and fix.
2. In **Milestone 2**, you will *watch* this naive version accidentally sell **more than 100 tickets** under k6 load. Seeing the bug with your own eyes makes Oracle locking in Milestone 3 click instantly.

### Journey of One Single Request (Every Layer Explained)

```text
Fan / k6
  │  1. Sends HTTP POST with JSON: { "eventId": 1, "buyerId": "user-1" }
  ▼
Tomcat (built into Spring Boot — spring-boot-starter-webmvc)
  │  2. Listens on port 8080, receives the raw network bytes, hands off to a thread
  ▼
Spring MVC Controller
  │  3. Turns the JSON text into a Java object and calls your Service method
  ▼
Service (@Transactional)
  │  4. Wraps the work in an "all-or-nothing" envelope:
  │     BOTH (decrement available_seats) AND (insert ticket order) succeed,
  │     OR both are undone (rolled back) if anything crashes halfway.
  ▼
Spring Data JPA + Hibernate
  │  5. Translates your Java classes/methods into real Oracle SQL
  │     (SELECT, UPDATE, INSERT) so you don't hand-write boilerplate JDBC code.
  ▼
HikariCP (Connection Pool)
  │  6. Opening a brand-new connection to Oracle is slow (network handshake + auth).
  │     HikariCP keeps a small set of ALREADY-OPEN connections waiting to be borrowed.
  ▼
Oracle JDBC Thin Driver (ojdbc17)
  │  7. The translator that speaks Oracle's binary network protocol over TCP port 1521.
  ▼
Oracle Database (FREEPDB1)
     8. Actually checks, updates, and permanently writes the bytes to disk.
```

### Oracle's Building Analogy: `FREE` (CDB) vs. `FREEPDB1` (PDB)
When you install Oracle AI Database Free (26ai), it doesn't just give you one flat database — it builds a **2-level apartment building**:
- **`FREE` (Container Database / CDB):** The **whole apartment building** (shared elevators, water, plumbing, building manager `SYS`/`SYSTEM`). **You never live in the hallway (`CDB$ROOT`).**
- **`FREEPDB1` (Pluggable Database / PDB):** **Your own apartment** inside the building where your app's users and tables actually live.
- **Dedicated User (`flashsale`):** You create your own front-door key for this project instead of using the building master key (`SYS`/`SYSTEM`). If your app has a bug, it can only touch the `flashsale` tables — not break Oracle itself.
- **`CONNECT` & `RESOURCE`:** `CONNECT` = permission to walk in the door (log in). `RESOURCE` = permission to build furniture (create tables/sequences).
- **`QUOTA UNLIMITED ON USERS`:** Think of `USERS` as the storage room inside your apartment. `RESOURCE` lets you *design* tables, while `QUOTA` actually gives you *shelf space* to put rows inside them! (Without it, `INSERT` fails with `ORA-01950`.)

### Why `spring.jpa.open-in-view=false` Matters (Even on Day 1)
By default, Spring Boot leaves `open-in-view=true` — meaning your app keeps the database **phone line (HikariCP connection)** open even *after* the database work finishes, while Java is still formatting the JSON reply.
- For 1 user, you never notice.
- For **1,000 requests/second**, holding scarce phone lines idle causes everyone else to wait in line and crash. Setting it to `false` hangs up the database line the instant the transaction finishes.

### Plain-English Mini-Glossary

| Term | Plain-English Meaning |
| --- | --- |
| **HTTP `POST`** | A request that asks the server to *create/change* something (here: buy a ticket) |
| **JSON** | Simple text format for sending data (`{ "eventId": 1, "buyerId": "user-1" }`) |
| **Maven (`pom.xml`)** | Java's shopping list + builder — downloads libraries and compiles your project |
| **Starter** | A pre-bundled Spring Boot dependency pack (e.g., `spring-boot-starter-webmvc` brings Tomcat + Spring MVC + JSON tools in one line) |
| **JDBC** | Java's standard plug for talking to *any* SQL database |
| **`ojdbc17`** | Oracle's specific adapter cable for that JDBC plug (works on Java 17, 21, and **25**) |
| **JPA / Hibernate** | Lets you work with Java classes (`Event`, `TicketOrder`) while Hibernate generates the Oracle SQL |
| **Connection Pool (HikariCP)** | Reusable pool of already-open database connections so every request isn't slow |
| **Transaction (`@Transactional`)** | All-or-nothing rule: either the seat count drops **and** the order is saved, or *neither* happens |
| **Schema / DDL** | The blueprint of your tables (`CREATE TABLE ...`) — columns, types, and links (foreign keys) |
| **Status `201` / `409`** | `201 Created` = ticket bought! `409 Conflict` = request was valid, but tickets are sold out |

## 2. Official Specification & Key APIs

### Local Toolchain Verified
- **Java:** 25 LTS (`C:\Program Files\Java\jdk-25.0.3`)
- **Maven:** 3.9.16
- **Load Generator:** Grafana `k6` v2.4.0 (`windows/amd64`)

### Maven Coordinates (Spring Boot 4.0.x + Java 25 + Oracle)
- Parent: `org.springframework.boot:spring-boot-starter-parent:4.0.10`
- `<java.version>25</java.version>`
- Core dependencies:
  - `org.springframework.boot:spring-boot-starter-webmvc`
  - `org.springframework.boot:spring-boot-starter-data-jpa`
  - `com.oracle.database.jdbc:ojdbc17` (runtime; JDK 17/21/25 compatible, JDBC 4.3)
  - Optional later (not required for M1): `org.springframework.boot:spring-boot-starter-validation`
- Build plugin: `org.springframework.boot:spring-boot-maven-plugin`

### Oracle `FREEPDB1` Local App User Setup (SQL*Plus)
```sql
-- Connect directly to the pluggable database FREEPDB1
sqlplus system@localhost:1521/FREEPDB1

CREATE USER flashsale IDENTIFIED BY "YourStrongPassword1"
  DEFAULT TABLESPACE USERS
  TEMPORARY TABLESPACE TEMP;

GRANT CONNECT, RESOURCE TO flashsale;
ALTER USER flashsale QUOTA UNLIMITED ON USERS;
```

### Core `application.properties` Keys
- `spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/FREEPDB1`
- `spring.datasource.username=flashsale`
- `spring.datasource.password=${DB_PASSWORD}` *(prefer env var so secrets are never committed to Git)*
- `spring.datasource.driver-class-name=oracle.jdbc.OracleDriver`
- `spring.jpa.hibernate.ddl-auto=validate` *(or `update` only while prototyping; prefer explicit SQL DDL or `none`/`validate` once tables are created)*
- `spring.jpa.show-sql=true`
- `spring.jpa.open-in-view=false` *(critical for high concurrency — avoids holding DB connections open during JSON serialization!)*

### Minimal Schema Concept (2 Tables Only)
- `EVENTS` — Holds one inventory row per concert (`id`, `name`, `total_seats`, `available_seats`).
- `TICKET_ORDERS` — Holds one row per successful purchase (`id`, `event_id` FK, `buyer_id`, `created_at`).
- *(Notice: NO `CHECK (available_seats >= 0)` yet if you want Milestone 2 to cleanly demonstrate raw overselling, OR add it in Milestone 3 as the DB-level safety net — we will explicitly contrast both!)*

## 3. Edge Cases & Common Pitfalls

- **`spring-boot-starter-web` vs. `spring-boot-starter-webmvc`:** In Spring Boot 4.0, using the old `web` starter name breaks dependency resolution or pulls deprecated mappings. Use `spring-boot-starter-webmvc`.
- **Connecting to `FREE` instead of `FREEPDB1`:** Connecting as a local user to the CDB root (`localhost:1521/FREE`) throws `ORA-01017: invalid username/password` or `ORA-65096: invalid common user or role name`. Always target service name **`FREEPDB1`**.
- **Forgetting `QUOTA` on `USERS`:** `GRANT CONNECT, RESOURCE` creates the user, but inserting rows without a tablespace quota fails with `ORA-01950: no privileges on tablespace 'USERS'`.
- **Hardcoding DB passwords in `application.properties`:** Never commit real passwords to Git; read `${DB_PASSWORD}` from your environment.
- **OSIV trap (`spring.jpa.open-in-view` defaults to `true`):** Leaving it `true` warns on startup and holds JDBC connections across view/JSON rendering — under 1,000 req/s this exhausts HikariCP far earlier. Set it to `false` from day one.
- **Oracle reserved keywords & naming:** Avoid naming tables `ORDER` or `USER` (SQL reserved words — `ORA-00903: invalid table name`). Use `EVENTS` and `TICKET_ORDERS`.
- **JDK/Driver mismatch:** Do not pull legacy `ojdbc8` on Java 25; use **`ojdbc17`** (`com.oracle.database.jdbc:ojdbc17`).
