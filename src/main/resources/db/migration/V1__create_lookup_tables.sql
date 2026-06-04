-- Lookup tables: finite, rarely changing sets of values

CREATE TABLE sport (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE season_status (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(30)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE role (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(20)  NOT NULL UNIQUE,
    description VARCHAR(100)
);

CREATE TABLE player_skill (
    id          BIGSERIAL PRIMARY KEY,
    sport_id    BIGINT       NOT NULL REFERENCES sport(id),
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(255),
    UNIQUE (sport_id, name)
);
