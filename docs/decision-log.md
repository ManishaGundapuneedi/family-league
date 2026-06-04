# Decision Log — Family League Backend

Every significant technical decision is recorded here with justification.
This is required for evaluation and certification.

---

## DL-001 — Database: PostgreSQL over MySQL

**Decision:** PostgreSQL was chosen as the primary data store.

**Alternatives considered:** MySQL

**Justification:**
The Family League data model has multiple inter-entity relationships (league → season → season_team → match → prediction). PostgreSQL provides stricter foreign key enforcement and better JSONB support (used in `audit_log.old_values` / `new_values`). MySQL was considered but its default silent type coercions increase data integrity risk for a first implementation. PostgreSQL's `pg_isready` tooling also simplifies health-checks in deployment.

**Trade-off:** MySQL has wider hosting support. Acceptable given this is a learning/internal platform.

---

## DL-002 — ORM: Spring Data JPA with Hibernate

**Decision:** All DB access via JPA repositories and entities. No raw JDBC.

**Justification:**
ORM provides database portability — swapping PostgreSQL for MySQL requires only a driver change. Spring Data JPA eliminates boilerplate for standard CRUD queries. Hibernate handles schema validation (`ddl-auto=validate`), ensuring the migration-created schema stays in sync with entity definitions.

**Trade-off:** ORM adds overhead and hides SQL, requiring careful cascade configuration. Cascade rules are explicitly defined on every relationship to avoid data loss bugs.

---

## DL-003 — Schema Migrations: Flyway over Hibernate DDL

**Decision:** `spring.jpa.hibernate.ddl-auto=validate`. All schema changes via Flyway versioned migrations.

**Justification:**
`ddl-auto=create-drop` or `update` is acceptable for hello-world but catastrophic in any shared environment — it can silently drop or alter production data. Flyway provides an auditable, versioned, reproducible schema history. Any environment (dev, staging, prod) applies the same migrations in order, guaranteeing schema consistency.

**Trade-off:** More upfront work for each schema change. Worth it for traceability.

---

## DL-004 — JWT over Session-based Auth

**Decision:** Stateless JWT tokens issued on login. No server-side session storage.

**Justification:**
HTTP is stateless by design. Session-based auth requires sticky sessions or a shared session store (Redis/DB) — both add infrastructure complexity. JWT is self-contained: the server validates the signature without any lookup. Expiry is configurable (`app.jwt.expiration-ms`). Token signing uses HMAC-SHA256 with a 256-bit Base64 key.

**Trade-off:** JWT cannot be invalidated before expiry without a token blacklist. Acceptable for this scope — logout simply discards the client-side token.

---

## DL-005 — `lock_time` stored explicitly on `match`

**Decision:** `lock_time` is a stored column, calculated once as `scheduled_time − match_lock_offset_minutes`. It is not derived at runtime.

**Justification:**
The problem statement requires prediction lock to be enforced at the database level. A stored `lock_time` enables a DB-level CHECK constraint or trigger to prevent prediction inserts/updates after that timestamp. If `lock_time` were only calculated at runtime, DB-level enforcement would be impossible — only application-level enforcement would exist, which can be bypassed.

---

## DL-006 — Singular table names

**Decision:** All table names are singular (`league`, `season`, `match`).

**Justification:**
A table is a class definition — it describes the shape of one row. Naming it plural (`leagues`) creates a mismatch with the Java class name (`League`), forcing explicit `@Table(name = "leagues")` on every entity. Singular names map naturally from class to table via Hibernate's default convention, reducing annotation noise.

**Justification from session:** This was reviewed and corrected during Day 2 of the Technical Stack learning days.

---

## DL-007 — Lookup tables for sport type and season status

**Decision:** `sport_type` is not a VARCHAR on `league`. It references a `sport` lookup table. `status` on `season` references `season_status`.

**Justification:**
Any field with more than 2 possible values and a defined universe must be a lookup table — it makes the database self-describing and enforces referential integrity. A plain VARCHAR `"CRICKET"` in a column is invisible to anyone querying the DB without documentation. A FK to `sport(id)` makes the valid values explicit and joinable.

**Rule applied:** If it is binary, use BOOLEAN. If it has more than two values, use a lookup table.

---

## DL-008 — Soft deletes on all entities

**Decision:** No hard deletes. All entities have `is_deleted = false`. Deletion sets `is_deleted = true`.

**Justification:**
- Closed seasons must remain accessible (problem statement)
- Deleted predictions are needed for audit and score verification
- Hard deletes break FK chains and lose audit trail
- Reversible by design

**Exception:** `audit_log` has no `is_deleted` — audit records are append-only. Deleting an audit record defeats the purpose.

---

## DL-009 — Points never stored in prediction tables

**Decision:** `match_prediction` and `league_prediction` have no `points` column. All scores live in `user_season_score`.

**Justification:**
The problem statement explicitly states "Points must never be accepted via API — system calculates." Storing points in the prediction record creates a pathway for API manipulation (a malicious or buggy call setting points directly). Keeping points in a separate system-written table (`user_season_score`) structurally prevents this — the table is only written by `ScoreCalculationService`.

---

## DL-010 — Async score calculation after result publish

**Decision:** `ScoreCalculationService.calculateMatchScores()` is annotated `@Async`. Result publish returns immediately; score calculation runs in a background thread pool.

**Justification:**
The problem statement says "Leaderboard calculations must run in async mode." Score calculation iterates all predictions for a match — potentially hundreds of rows with DB reads and writes. Doing this synchronously on the result publish request would make the API slow and risk timeout. `@Async` with a dedicated `ThreadPoolTaskExecutor` (2 core, 5 max) handles this without blocking the caller.

---

## DL-011 — match.status kept as VARCHAR (not a lookup table)

**Decision:** `match.status` uses a plain VARCHAR with 3 values: SCHEDULED, LOCKED, COMPLETED.

**Justification:**
The lookup table rule says "more than 2 values → lookup." Three values is technically above the threshold. However, `match.status` follows a strictly linear, one-way flow (SCHEDULED → LOCKED → COMPLETED) with no user-configurable values. The three values are fixed in code and will never expand. Creating a lookup table adds a join on every match query for no practical benefit. This deviation is intentional and documented here.

---

## DL-012 — File handling: store URL/path, not BLOB

**Decision:** `team.logo_url`, `user.profile_pic_url` store a string path/URL. Binary file content is never stored in the DB.

**Justification:**
Storing BLOBs in the database forces the DB to stream a large binary on every row read — any query that touches the row incurs this cost even if the image is not needed. Storing the URL keeps rows compact and fast. Files live in the file system or object store (`uploads/` directory, configurable via `app.storage.upload-path`).

---

## DL-013 — Email failures are non-fatal

**Decision:** `EmailServiceImpl` wraps the actual send in try-catch. A failed email logs as FAILED in `email_log` but does not throw an exception or roll back the calling transaction.

**Justification:**
Email delivery is an auxiliary concern. If an SMTP server is unreachable, the core business operation (result published, match locked) must not fail. The `EmailLog` record is always persisted regardless of send outcome — the system has a complete record of what was attempted. Operations teams can query `email_log` for status and re-trigger if needed.

---

## DL-014 — Audit logging uses REQUIRES_NEW propagation

**Decision:** `AuditServiceImpl.log()` uses `@Transactional(propagation = REQUIRES_NEW)`.

**Justification:**
Audit logs must be written even if the main transaction rolls back. If the caller transaction fails (e.g., validation error), a `REQUIRED` propagation would roll back the audit entry too — leaving no record of the attempted operation. `REQUIRES_NEW` suspends the caller's transaction and commits the audit entry independently.

---

## DL-015 — `to_email` stored directly in `email_log`

**Decision:** `email_log.to_email VARCHAR` stores the email address alongside the user FK.

**Justification:**
If the user is later soft-deleted, querying their email via FK would return nothing — the email log would lose its address, making re-send and audit impossible. Storing the address directly in the log makes the record self-contained and survives user deletion.

---

## DL-016 — HTTPS: SSL termination at reverse proxy

**Decision:** HTTPS is not configured at the Spring Boot application layer. SSL termination is delegated to a reverse proxy (Nginx, AWS ALB, etc.).

**Justification:**
Configuring Spring Boot with a self-signed cert requires either committing the keystore file (a security violation) or generating it on every clean clone (setup friction). The accepted production pattern is: application runs HTTP internally; the proxy handles TLS. This keeps the application portable and cert management out of the codebase.

**How to enable HTTPS locally (optional):**
```bash
keytool -genkeypair -alias familyleague -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore src/main/resources/familyleague.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=localhost,O=Divami"
```
Then add to `application.properties`:
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:familyleague.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=familyleague
server.port=8443
```
Note: The generated `.p12` file must be added to `.gitignore` (already done).

---

## DL-005 (updated) — lock_time stored explicitly + DB trigger

**Decision (updated):** `lock_time` is stored explicitly on `match` AND enforced at the database level via a PostgreSQL trigger (`V11__add_prediction_lock_trigger.sql`).

**Implementation:** A `BEFORE INSERT OR UPDATE` trigger on `match_prediction` reads `lock_time` from the `match` table and raises a PostgreSQL exception if `NOW() >= lock_time`. This makes prediction lock bypass impossible regardless of which layer the write originates from — application code, direct SQL, or any admin tool.

**Two-layer enforcement:**
1. Application layer (`MatchPredictionServiceImpl.isBeforeLock()`) — provides user-friendly 423 error with message
2. Database layer (trigger) — hard block that cannot be bypassed
