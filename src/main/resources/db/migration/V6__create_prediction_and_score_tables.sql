CREATE TABLE league_prediction (
    id                 BIGSERIAL PRIMARY KEY,
    user_id            BIGINT    NOT NULL REFERENCES "user"(id),
    season_id          BIGINT    NOT NULL REFERENCES season(id),
    team_id            BIGINT    NOT NULL REFERENCES team(id),
    predicted_position INT       NOT NULL,
    is_deleted         BOOLEAN   NOT NULL DEFAULT false,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP,
    UNIQUE (user_id, season_id, predicted_position),
    UNIQUE (user_id, season_id, team_id)
);

CREATE TABLE match_prediction (
    id                             BIGSERIAL PRIMARY KEY,
    user_id                        BIGINT    NOT NULL REFERENCES "user"(id),
    match_id                       BIGINT    NOT NULL REFERENCES match(id),
    predicted_winner_team_id       BIGINT    REFERENCES team(id),
    predicted_toss_winner_team_id  BIGINT    REFERENCES team(id),
    predicted_player_of_match_id   BIGINT    REFERENCES player(id),
    is_deleted                     BOOLEAN   NOT NULL DEFAULT false,
    created_at                     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                     TIMESTAMP,
    UNIQUE (user_id, match_id)
);

CREATE INDEX idx_match_prediction_match ON match_prediction(match_id);
CREATE INDEX idx_match_prediction_user  ON match_prediction(user_id);

CREATE TABLE user_season_score (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT    NOT NULL REFERENCES "user"(id),
    season_id           BIGINT    NOT NULL REFERENCES season(id),
    total_points        INT       NOT NULL DEFAULT 0,
    rank                INT,
    last_calculated_at  TIMESTAMP,
    is_deleted          BOOLEAN   NOT NULL DEFAULT false,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP,
    UNIQUE (user_id, season_id)
);

CREATE INDEX idx_user_season_score_season ON user_season_score(season_id, total_points DESC);
