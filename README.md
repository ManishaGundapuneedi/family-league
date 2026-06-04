# Family League — Backend API

A sports league prediction platform built with Java 17 + Spring Boot 3.

---

## Quick Start

### Prerequisites
- Java 17 or 21
- Maven 3.6+
- PostgreSQL 14+

### Setup

```bash
# 1. Clone the repo
git clone <repo-url>
cd family-league

# 2. Create the database
psql -U postgres -c "CREATE DATABASE family_league;"

# 3. Copy the sample properties and fill in your values
cp src/main/resources/application.properties.sample src/main/resources/application.properties
# Edit application.properties — set DB password and JWT secret

# 4. Run the app
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

---

## Documentation

| Doc | Location |
|-----|----------|
| API (Swagger UI) | `http://localhost:8080/swagger-ui.html` (when running) |
| API spec (JSON) | `http://localhost:8080/api-docs` |
| Data Model | [docs/data-model.md](docs/data-model.md) |
| Decision Log | [docs/decision-log.md](docs/decision-log.md) |
| AI Prompts Used | [docs/ai-prompts.md](docs/ai-prompts.md) |

---

## API Overview

### Authentication
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login, receive JWT |

Include the token in all protected requests:
```
Authorization: Bearer <token>
```

### Leagues & Seasons (Admin write, Public read)
| Method | Path | Auth |
|--------|------|------|
| GET | `/api/sports` | Public |
| GET/POST | `/api/leagues`, `/api/admin/leagues` | Public GET / Admin POST |
| GET/POST | `/api/leagues/{id}/seasons`, `/api/admin/seasons` | Public GET / Admin POST |
| PATCH | `/api/admin/seasons/{id}/status?status=ACTIVE` | Admin |
| PATCH | `/api/admin/seasons/{id}/teams/{teamId}/final-position?position=N` | Admin |

### Teams, Venues, Players (Admin write, Public read)
| Method | Path | Auth |
|--------|------|------|
| GET/POST | `/api/teams`, `/api/admin/teams` | Public GET / Admin POST |
| GET/POST | `/api/venues`, `/api/admin/venues` | Public GET / Admin POST |
| GET/POST | `/api/players`, `/api/admin/players` | Public GET / Admin POST |
| POST | `/api/admin/seasons/{id}/teams/{teamId}` | Admin — enroll team in season |
| POST | `/api/admin/seasons/{id}/venues/{venueId}` | Admin — enroll venue in season |
| POST | `/api/admin/seasons/{id}/teams/{teamId}/players/{playerId}` | Admin — add player to roster |

### Matches
| Method | Path | Auth |
|--------|------|------|
| GET | `/api/seasons/{id}/matches` | Public |
| GET | `/api/matches/{id}` | Public |
| POST | `/api/admin/seasons/{id}/matches` | Admin |
| PUT | `/api/admin/matches/{id}` | Admin |
| DELETE | `/api/admin/matches/{id}` | Admin |

### Results
| Method | Path | Auth |
|--------|------|------|
| POST | `/api/admin/matches/{id}/result` | Admin |
| GET | `/api/matches/{id}/result` | Public |

### Predictions (Auth required)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/predictions/matches/{matchId}` | Submit/update match prediction |
| GET | `/api/predictions/matches/{matchId}/mine` | Get my prediction |
| GET | `/api/predictions/matches/{matchId}/all` | All predictions (hidden before lock) |
| POST | `/api/predictions/seasons/{seasonId}` | Submit league predictions |
| GET | `/api/predictions/seasons/{seasonId}/mine` | My league predictions |
| GET | `/api/predictions/seasons/{seasonId}/all` | All league predictions (after lock) |

### Leaderboard (Public)
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/seasons/{id}/leaderboard` | Ranked leaderboard |
| GET | `/api/seasons/{id}/leaderboard/{userId}` | User prediction history |

### Profile (Auth required)
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/profile` | Get my profile |
| PUT | `/api/profile` | Update avatar/profile pic |

---

## Business Rules Summary

- Prediction window closes automatically via scheduler (`lock_time = scheduled_time − match_lock_offset_minutes`)
- League predictions lock 4 hours before the first match
- After lock: predictions are visible to all users
- Points are **always system-calculated** — never accepted via API
- No permanent deletes — all entities use soft delete (`is_deleted = false`)
- Closed seasons are read-only — no amendments by anyone including Admin

---

## Credentials

**Never commit real credentials.** The `application.properties` file is gitignored.
Put actual values in your own copy or in the Google Drive submissions folder.

See `src/main/resources/application.properties.sample` for the required keys.
