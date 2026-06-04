# AI Prompts — Family League Backend

This document records all significant AI interactions used during development.
**Tool:** Claude (claude.ai / Claude Code — Anthropic)

---

## Session 1 — Project Understanding and Data Model

**Prompt:**
> "I am building a sports league prediction app as part of Divami's Technical Stack learning days.
> Help me design the data model. Entities include: leagues, seasons, teams, players, matches,
> predictions, results, scoring, leaderboard, email notifications, and audit logs.
> Key rules: predictions lock before match starts, points are system-calculated only,
> no permanent deletes, teams are independent of seasons."

**What was generated:** Full data model with 21 tables, relationships, cardinality, classification (lookup/master/config/transaction), and 16 design decisions with justifications.

**What was reviewed and changed:**
- Table names corrected from plural to singular (Day 2 review feedback)
- Added `sport` and `season_status` lookup tables (replacing VARCHAR fields)
- Added `venue` entity and `season_venue` junction (replaced plain VARCHAR on match)
- Added `player_skill` lookup scoped to sport
- Lock offset columns renamed to include unit (`_minutes`)

---

## Session 2 — Project Scaffold

**Prompt:**
> "Create a Spring Boot 3.3.6 project for the Family League app.
> Java 17, PostgreSQL, Flyway migrations, Spring Security with JWT, Lombok, OpenAPI/Swagger.
> Follow interface-driven development — controllers depend on service interfaces, not implementations.
> Package structure: controller, service/interfaces, service/impl, repository, entity, dto, common, config, security, scheduler."

**What was generated:** Full project skeleton including pom.xml, all 21 entity classes, 22 repositories, 10 Flyway migrations, JWT security layer (JwtUtil, JwtAuthFilter, SecurityConfig), BaseEntity with JPA auditing, GlobalExceptionHandler.

---

## Session 3 — Leagues, Seasons, Matches

**Prompt:**
> "Build CRUD APIs for leagues, seasons, teams, venues. Admin writes, public reads.
> Season must support status transitions: DRAFT → ACTIVE → IN_PROGRESS → COMPLETED → CLOSED.
> Closed seasons are read-only. Team and venue enrollment per season via junction tables."

**What was generated:** LeagueService, SeasonService, TeamService, VenueService with full implementations, DTOs, controllers. Status transition validation with VALID_TRANSITIONS map.

**Prompt (follow-up):**
> "Build match creation. Lock time must be auto-calculated as scheduledTime − matchLockOffsetMinutes.
> Both teams and venue must be enrolled in the season. Home ≠ away team check constraint."

**What was generated:** MatchService, MatchController, lock time calculation, business rule validations.

---

## Session 4 — Prediction Flow

**Prompt:**
> "Build match predictions and league predictions.
> Rules: predictions hidden before lock time (null fields in response), visible after lock.
> League predictions lock 4 hours before the first match of the season.
> Upsert pattern: create if first time, update if exists. No duplicate positions or teams in league predictions."

**What was generated:** MatchPredictionService with visibility masking, LeaguePredictionService with lock check, SecurityUtils for current user resolution, all DTOs and controllers.

---

## Session 5 — Results, Scoring, Leaderboard

**Prompt:**
> "Build result entry, async score calculation, leaderboard, prediction lock scheduler,
> email notifications, player management, profile management, audit logging, and all documentation.
> Complete everything without asking questions."

**What was generated:**
- MatchResultService (publish result, validate teams/player, trigger async scoring)
- ScoreCalculationService (async @Async, match scoring, league scoring, rank recalculation)
- LeaderboardService (paginated standings, per-user prediction history)
- PredictionLockScheduler (runs every minute, auto-locks SCHEDULED → LOCKED)
- EmailReminderScheduler (every 30 min, reminds users before lock)
- EmailService (creates EmailLog, sends via JavaMailSender, handles failures gracefully)
- AuditService (REQUIRES_NEW propagation, captures all key changes)
- PlayerService + PlayerController (CRUD + season team roster assignment)
- UserService + UserController (profile read/update)
- Decision log (15 documented decisions with justifications)
- README (setup guide, API overview, business rules)
- application.properties.sample

---

## Prompting Best Practices Applied

- AI was used as a **thinking partner**, not a code generator
- Every generated design decision was reviewed against the problem statement
- Day 2 review feedback (singular table names, lookup tables, configurability) was applied manually and documented in the decision log
- The `@Async` pattern, `REQUIRES_NEW` audit propagation, and visibility masking logic were all explained and justified before acceptance
