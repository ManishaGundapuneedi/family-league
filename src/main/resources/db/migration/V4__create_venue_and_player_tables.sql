CREATE TABLE venue (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    city       VARCHAR(100) NOT NULL,
    country    CHAR(3)      NOT NULL,
    capacity   INT,
    is_deleted BOOLEAN      NOT NULL DEFAULT false,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE TABLE season_venue (
    id         BIGSERIAL PRIMARY KEY,
    season_id  BIGINT    NOT NULL REFERENCES season(id),
    venue_id   BIGINT    NOT NULL REFERENCES venue(id),
    is_deleted BOOLEAN   NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (season_id, venue_id)
);

CREATE TABLE player (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    is_deleted BOOLEAN      NOT NULL DEFAULT false,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE TABLE player_skill_assignment (
    id              BIGSERIAL PRIMARY KEY,
    player_id       BIGINT    NOT NULL REFERENCES player(id),
    player_skill_id BIGINT    NOT NULL REFERENCES player_skill(id),
    is_deleted      BOOLEAN   NOT NULL DEFAULT false,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (player_id, player_skill_id)
);

CREATE TABLE season_team_player (
    id             BIGSERIAL PRIMARY KEY,
    season_team_id BIGINT    NOT NULL REFERENCES season_team(id),
    player_id      BIGINT    NOT NULL REFERENCES player(id),
    is_deleted     BOOLEAN   NOT NULL DEFAULT false,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (season_team_id, player_id)
);
