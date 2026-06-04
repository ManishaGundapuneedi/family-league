# Family League — Data Model
**Version 1.1** *(Updated after Day 2 review)*

### Changelog
| Version | Change |
|---------|--------|
| 1.0 | Initial design |
| 1.1 | Day 2 review: singular table names; `sport` and `season_status` lookup tables; `venue` entity; `player_skill` lookup; lock offset columns renamed with unit; `TEXT` → `VARCHAR` where searchable |

---

## How to Read This Document

Start with the entity overview to understand what exists. Then read the relationships section to understand how they connect. The table definitions give you the full column-level detail. The decision log at the end explains *why* each key design choice was made.

---

## Entity Overview

| Entity | What it represents | Type |
|--------|-------------------|------|
| `sport` | Lookup — cricket, football, etc. | Lookup |
| `season_status` | Lookup — DRAFT, ACTIVE, IN_PROGRESS, COMPLETED, CLOSED | Lookup |
| `league` | Umbrella concept — e.g., "IPL", "FIFA World Cup" | Master |
| `season` | One running instance of a league — e.g., "IPL 2026" | Configuration |
| `team` | A team, independent of any season — e.g., "CSK" | Master |
| `season_team` | Which teams participate in which season | Configuration |
| `player` | A player, independent of team or season | Master |
| `player_skill` | Lookup — batter, bowler, keeper, all-rounder (scoped to sport) | Lookup |
| `player_skill_assignment` | Which skills a player has | Configuration |
| `season_team_player` | Roster — which players are in which team for which season | Configuration |
| `venue` | A stadium/ground — independent of season | Master |
| `season_venue` | Which venues are used in which season | Configuration |
| `match` | A single match within a season, with schedule and lock time | Configuration |
| `match_result` | Actual result entered by Admin after the match | Transaction |
| `user` | App users (family/friends + admins) | Identity |
| `role` | ADMIN, USER | Lookup |
| `user_role` | Many-to-many: which user holds which role | Identity |
| `league_prediction` | User's prediction of final team standings in a season | Transaction |
| `match_prediction` | User's prediction for a specific match | Transaction |
| `user_season_score` | Cumulative score + rank per user per season | Transaction |
| `email_log` | Record of every email sent (or attempted) by the system | Transaction |
| `audit_log` | Record of every data change across all entities | Transaction |

---

## Entity Relationship Diagram

```mermaid
erDiagram
    sport ||--o{ league : "categorises"
    sport ||--o{ player_skill : "defines skills for"
    league ||--o{ season : "has many"
    season_status ||--o{ season : "classifies"
    season ||--o{ season_team : "includes"
    team ||--o{ season_team : "participates in"
    season_team ||--o{ season_team_player : "has roster"
    player ||--o{ season_team_player : "assigned to"
    player ||--o{ player_skill_assignment : "has"
    player_skill ||--o{ player_skill_assignment : "assigned via"
    season ||--o{ season_venue : "uses"
    venue ||--o{ season_venue : "participates in"
    season ||--o{ match : "has many"
    season_team ||--o{ match : "plays as home"
    season_team ||--o{ match : "plays as away"
    season_venue ||--o{ match : "hosted at"
    match ||--o| match_result : "has one result"
    user ||--o{ user_role : "assigned"
    role ||--o{ user_role : "given to"
    user ||--o{ league_prediction : "makes"
    season ||--o{ league_prediction : "receives"
    team ||--o{ league_prediction : "predicted in"
    user ||--o{ match_prediction : "makes"
    match ||--o{ match_prediction : "receives"
    user ||--o{ user_season_score : "has score in"
    season ||--o{ user_season_score : "tracks"
    user ||--o{ email_log : "receives"
```

---

## Table Definitions

### `sport` *(Lookup)*

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(50) | UNIQUE, NOT NULL | e.g., "CRICKET", "FOOTBALL" |
| description | VARCHAR(255) | | |

---

### `season_status` *(Lookup)*

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| code | VARCHAR(30) | UNIQUE, NOT NULL | DRAFT, ACTIVE, IN_PROGRESS, COMPLETED, CLOSED |
| description | VARCHAR(255) | | Human-readable meaning |

---

### `league`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(100) | NOT NULL | e.g., "IPL" |
| sport_id | BIGINT | FK → sport, NOT NULL | Replaces plain VARCHAR sport_type |
| description | VARCHAR(500) | | VARCHAR — not TEXT; descriptions are short and may be searched |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| created_by | BIGINT | FK → user | |
| updated_at | TIMESTAMP | | |
| updated_by | BIGINT | FK → user | |

---

### `season`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| league_id | BIGINT | FK → league, NOT NULL | |
| name | VARCHAR(100) | NOT NULL | e.g., "IPL 2026" |
| start_date | DATE | NOT NULL | |
| end_date | DATE | | Nullable until finalized |
| status_id | BIGINT | FK → season_status, NOT NULL | Replaces plain VARCHAR status |
| league_lock_offset_minutes | INT | NOT NULL, DEFAULT 240 | Minutes before first match to lock league predictions (4 hrs = 240) |
| match_lock_offset_minutes | INT | NOT NULL, DEFAULT 60 | Minutes before each match to lock predictions (1 hr = 60) |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| created_by | BIGINT | FK → user | |
| updated_at | TIMESTAMP | | |
| updated_by | BIGINT | FK → user | |

> **Column naming decision:** Lock offset columns include `_minutes` in the name to make the unit unambiguous. The value `60` means 60 minutes. No separate unit column needed.

---

### `team`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(100) | NOT NULL, UNIQUE | e.g., "Chennai Super Kings" |
| short_code | VARCHAR(10) | UNIQUE | e.g., "CSK" |
| logo_url | VARCHAR(500) | | Path/URL to file system or object store — not a BLOB |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `season_team`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| season_id | BIGINT | FK → season, NOT NULL | |
| team_id | BIGINT | FK → team, NOT NULL | |
| final_position | INT | | NULL until season ends; filled by Admin on close |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

**Unique constraint:** `(season_id, team_id)`

---

### `venue`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(150) | NOT NULL | e.g., "Wankhede Stadium" |
| city | VARCHAR(100) | NOT NULL | |
| country | CHAR(3) | NOT NULL | ISO country code — fixed length, CHAR is appropriate |
| capacity | INT | | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `season_venue`

Which venues are active for a season. A team's home ground is one of the season's venues.

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| season_id | BIGINT | FK → season, NOT NULL | |
| venue_id | BIGINT | FK → venue, NOT NULL | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |

**Unique constraint:** `(season_id, venue_id)`

---

### `player`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(100) | NOT NULL | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `player_skill` *(Lookup)*

Skills are sport-specific. A "keeper" only exists in cricket; a "goalkeeper" in football.

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| sport_id | BIGINT | FK → sport, NOT NULL | Skills belong to a sport |
| name | VARCHAR(50) | NOT NULL | e.g., "BATTER", "BOWLER", "KEEPER", "ALL_ROUNDER" |
| description | VARCHAR(255) | | |

**Unique constraint:** `(sport_id, name)`

---

### `player_skill_assignment`

A player can have multiple skills (keeper + batter). Skills are assigned globally, not per season.

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| player_id | BIGINT | FK → player, NOT NULL | |
| player_skill_id | BIGINT | FK → player_skill, NOT NULL | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |

**Unique constraint:** `(player_id, player_skill_id)`

---

### `season_team_player`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| season_team_id | BIGINT | FK → season_team, NOT NULL | |
| player_id | BIGINT | FK → player, NOT NULL | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |

**Unique constraint:** `(season_team_id, player_id)`

---

### `match`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| season_id | BIGINT | FK → season, NOT NULL | |
| home_team_id | BIGINT | FK → season_team, NOT NULL | |
| away_team_id | BIGINT | FK → season_team, NOT NULL | |
| venue_id | BIGINT | FK → season_venue, NOT NULL | Replaces plain VARCHAR venue |
| scheduled_time | TIMESTAMP | NOT NULL | |
| lock_time | TIMESTAMP | NOT NULL | Stored explicitly = scheduled_time − match_lock_offset. Enables DB-level enforcement. |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'SCHEDULED' | SCHEDULED, LOCKED, COMPLETED (binary-ish flow — kept as VARCHAR, not lookup) |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| created_by | BIGINT | FK → user | |
| updated_at | TIMESTAMP | | |
| updated_by | BIGINT | FK → user | |

**Check constraint:** `home_team_id <> away_team_id`

---

### `match_result`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| match_id | BIGINT | FK → match, UNIQUE | One-to-one with match |
| winner_team_id | BIGINT | FK → team | NULL if tie |
| toss_winner_team_id | BIGINT | FK → team, NOT NULL | |
| player_of_match_id | BIGINT | FK → player, NOT NULL | |
| is_tie | BOOLEAN | NOT NULL, DEFAULT false | |
| published_at | TIMESTAMP | | |
| published_by | BIGINT | FK → user | Admin who published |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `user`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| username | VARCHAR(50) | UNIQUE, NOT NULL | |
| email | VARCHAR(100) | UNIQUE, NOT NULL | |
| password_hash | VARCHAR(255) | NOT NULL | Never store plain text |
| avatar_name | VARCHAR(100) | | Display name |
| profile_pic_url | VARCHAR(500) | | Path/URL — not a BLOB |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `role` *(Lookup)*

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(20) | UNIQUE, NOT NULL | ADMIN, USER |
| description | VARCHAR(100) | | |

---

### `user_role`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| user_id | BIGINT | FK → user, NOT NULL | |
| role_id | BIGINT | FK → role, NOT NULL | |

**Unique constraint:** `(user_id, role_id)`

---

### `league_prediction`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| user_id | BIGINT | FK → user, NOT NULL | |
| season_id | BIGINT | FK → season, NOT NULL | |
| team_id | BIGINT | FK → team, NOT NULL | |
| predicted_position | INT | NOT NULL | 1 = champion, 2 = runner-up, … n |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

**Unique constraints:**
- `(user_id, season_id, predicted_position)` — one team per position
- `(user_id, season_id, team_id)` — one position per team

---

### `match_prediction`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| user_id | BIGINT | FK → user, NOT NULL | |
| match_id | BIGINT | FK → match, NOT NULL | |
| predicted_winner_team_id | BIGINT | FK → team | |
| predicted_toss_winner_team_id | BIGINT | FK → team | |
| predicted_player_of_match_id | BIGINT | FK → player | |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

**Unique constraint:** `(user_id, match_id)`

---

### `user_season_score`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| user_id | BIGINT | FK → user, NOT NULL | |
| season_id | BIGINT | FK → season, NOT NULL | |
| total_points | INT | NOT NULL, DEFAULT 0 | System-calculated; never accepted via API |
| rank | INT | | Recalculated after each confirmed result |
| last_calculated_at | TIMESTAMP | | Timestamp of last async recalculation |
| is_deleted | BOOLEAN | DEFAULT false | |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

**Unique constraint:** `(user_id, season_id)`

---

### `email_log`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| to_user_id | BIGINT | FK → user | Nullable for system/bulk emails |
| to_email | VARCHAR(100) | NOT NULL | Stored explicitly — user may be deleted later |
| subject | VARCHAR(255) | NOT NULL | |
| body | TEXT | NOT NULL | Email body — large, not searched → TEXT is appropriate here |
| event_type | VARCHAR(50) | NOT NULL | MATCH_REMINDER, RESULT_ALERT, LEADERBOARD_UPDATE, BULK |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | PENDING, SENT, FAILED |
| sent_at | TIMESTAMP | | NULL until successfully sent |
| created_at | TIMESTAMP | NOT NULL | |
| updated_at | TIMESTAMP | | |

---

### `audit_log`

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| id | BIGSERIAL | PK | |
| entity_name | VARCHAR(100) | NOT NULL | e.g., "match", "match_prediction" |
| entity_id | BIGINT | NOT NULL | |
| action | VARCHAR(20) | NOT NULL | CREATE, UPDATE, DELETE |
| changed_by | BIGINT | FK → user | NULL for system-triggered changes |
| old_values | JSONB | | NULL for CREATE |
| new_values | JSONB | | NULL for DELETE |
| changed_at | TIMESTAMP | NOT NULL | |

> Audit logs are append-only. No `is_deleted` column — deleting an audit record defeats the purpose.

---

## Table Classification

| Table | Class |
|-------|-------|
| `sport`, `season_status`, `role`, `player_skill` | Lookup |
| `league`, `team`, `player`, `venue` | Master |
| `season`, `season_team`, `season_team_player`, `season_venue`, `player_skill_assignment`, `match` | Configuration |
| `user`, `user_role` | Identity |
| `league_prediction`, `match_prediction`, `match_result`, `user_season_score`, `email_log`, `audit_log` | **Transaction** |

---

## Key Design Decisions

### 1. Singular table names
All tables use singular names (`league`, not `leagues`). A table is a class definition — one row is one object. Singular names keep ORM mapping natural without explicit `@Table(name=...)` overrides.

### 2. Lookup tables for sport type and status
`sport_type VARCHAR` and `status VARCHAR` replaced with FK references to `sport` and `season_status` lookup tables. Any field with more than 2 possible values and a defined universe is a lookup. This makes the database self-describing and enforces referential integrity.

### 3. Lock offset columns include unit in name
`league_lock_offset_minutes` and `match_lock_offset_minutes` — the unit is in the column name. A numeric field without its unit is ambiguous. No separate unit column needed when the name is clear.

### 4. League vs Season split
`league` is the umbrella ("IPL"). `season` is the instance ("IPL 2026"). Resolves the "who won IPL?" ambiguity Gopal raised in Day 1.

### 5. Teams independent of seasons — joined via `season_team`
Teams exist independently. Participation is captured per season. `final_position` is on `season_team`, set when Admin closes the season.

### 6. Player roster per season via `season_team_player`
Player transfers happen between seasons. A player must be on the correct roster for a season to be validly chosen as "player of the match."

### 7. `venue` as a separate entity + `season_venue` junction
A plain `venue VARCHAR` on `match` loses venue history and doesn't support the business reality that venues vary per season (availability, elections, weather). `season_venue` captures which grounds are active per season.

### 8. `player_skill` scoped to sport
Skills are sport-specific — "keeper" belongs to cricket, "goalkeeper" to football. The `sport_id` on `player_skill` ensures skills cannot be assigned across sports.

### 9. `lock_time` stored explicitly on `match`
Enables DB-level enforcement of prediction locks. If derived at runtime only, a DB trigger or CHECK constraint cannot reference it.

### 10. `match.status` kept as VARCHAR (not lookup)
Match status has exactly 3 values in a linear flow (SCHEDULED → LOCKED → COMPLETED). It is effectively binary at each transition. A lookup table here would add a join for no practical benefit. Documented as an intentional deviation from the lookup rule.

### 11. `email_log.body` uses TEXT
Email body is large content that will never be searched or joined on. TEXT is the correct choice here. All other VARCHAR/TEXT choices are based on the same principle: VARCHAR for fields that will be searched; TEXT for large content that won't.

### 12. `match_prediction` uses one row per (user, match) — edited in place
Edit history is covered by `audit_log`. The unique constraint on `(user_id, match_id)` enforces this at the DB level.

### 13. `user_season_score` — rank stored, not derived
Derived rank requires a full sort on every leaderboard read. Storing it and updating asynchronously keeps reads fast and satisfies the async recalculation requirement.

### 14. Soft delete on all tables except `audit_log`
`audit_log` is append-only by design — it has no `is_deleted`.

### 15. Points never in prediction tables
No `points` column on `match_prediction` or `league_prediction`. All score data lives in `user_season_score`, written only by the system. This structurally prevents API manipulation of scores.

### 16. Files stored as URL/path — no BLOBs
`team.logo_url`, `user.profile_pic_url` store paths to the file system or object store. Storing BLOBs forces the DB to stream large binaries on every row read, degrading performance. File naming convention: `{context}_{entityId}_{timestamp}.{ext}`.
