-- Add created_by / updated_by to all tables that extend BaseEntity
-- but were missing these columns in earlier migrations

ALTER TABLE team           ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE team           ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE season_team    ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE season_team    ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE venue          ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE venue          ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE season_venue   ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE season_venue   ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE player         ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE player         ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE match_result   ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE match_result   ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE league_prediction  ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE league_prediction  ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE match_prediction   ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE match_prediction   ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);

ALTER TABLE user_season_score  ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES "user"(id);
ALTER TABLE user_season_score  ADD COLUMN IF NOT EXISTS updated_by BIGINT REFERENCES "user"(id);
