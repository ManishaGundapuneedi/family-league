CREATE TABLE league (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    sport_id    BIGINT       NOT NULL REFERENCES sport(id),
    description VARCHAR(500),
    is_deleted  BOOLEAN      NOT NULL DEFAULT false,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP,
    created_by  BIGINT       REFERENCES "user"(id),
    updated_by  BIGINT       REFERENCES "user"(id)
);

CREATE TABLE season (
    id                          BIGSERIAL    PRIMARY KEY,
    league_id                   BIGINT       NOT NULL REFERENCES league(id),
    name                        VARCHAR(100) NOT NULL,
    start_date                  DATE         NOT NULL,
    end_date                    DATE,
    status_id                   BIGINT       NOT NULL REFERENCES season_status(id),
    league_lock_offset_minutes  INT          NOT NULL DEFAULT 240,
    match_lock_offset_minutes   INT          NOT NULL DEFAULT 60,
    is_deleted                  BOOLEAN      NOT NULL DEFAULT false,
    created_at                  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP,
    created_by                  BIGINT       REFERENCES "user"(id),
    updated_by                  BIGINT       REFERENCES "user"(id)
);

CREATE TABLE team (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    short_code  VARCHAR(10)  UNIQUE,
    logo_url    VARCHAR(500),
    is_deleted  BOOLEAN      NOT NULL DEFAULT false,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP
);

CREATE TABLE season_team (
    id             BIGSERIAL PRIMARY KEY,
    season_id      BIGINT    NOT NULL REFERENCES season(id),
    team_id        BIGINT    NOT NULL REFERENCES team(id),
    final_position INT,
    is_deleted     BOOLEAN   NOT NULL DEFAULT false,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP,
    UNIQUE (season_id, team_id)
);
