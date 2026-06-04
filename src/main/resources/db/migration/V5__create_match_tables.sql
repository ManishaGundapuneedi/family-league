CREATE TABLE match (
    id             BIGSERIAL    PRIMARY KEY,
    season_id      BIGINT       NOT NULL REFERENCES season(id),
    home_team_id   BIGINT       NOT NULL REFERENCES season_team(id),
    away_team_id   BIGINT       NOT NULL REFERENCES season_team(id),
    venue_id       BIGINT       NOT NULL REFERENCES season_venue(id),
    scheduled_time TIMESTAMP    NOT NULL,
    lock_time      TIMESTAMP    NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    is_deleted     BOOLEAN      NOT NULL DEFAULT false,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP,
    created_by     BIGINT       REFERENCES "user"(id),
    updated_by     BIGINT       REFERENCES "user"(id),
    CONSTRAINT chk_different_teams CHECK (home_team_id <> away_team_id)
);

CREATE INDEX idx_match_season ON match(season_id);
CREATE INDEX idx_match_status ON match(status);
CREATE INDEX idx_match_lock_time ON match(lock_time);

CREATE TABLE match_result (
    id                   BIGSERIAL PRIMARY KEY,
    match_id             BIGINT    NOT NULL UNIQUE REFERENCES match(id),
    winner_team_id       BIGINT    REFERENCES team(id),
    toss_winner_team_id  BIGINT    NOT NULL REFERENCES team(id),
    player_of_match_id   BIGINT    NOT NULL REFERENCES player(id),
    is_tie               BOOLEAN   NOT NULL DEFAULT false,
    published_at         TIMESTAMP,
    published_by         BIGINT    REFERENCES "user"(id),
    is_deleted           BOOLEAN   NOT NULL DEFAULT false,
    created_at           TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP
);
