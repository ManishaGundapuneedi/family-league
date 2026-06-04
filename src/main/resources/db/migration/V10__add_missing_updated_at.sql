ALTER TABLE season_venue ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;

-- CHAR(3) maps to bpchar in PostgreSQL but Hibernate expects VARCHAR; align them
ALTER TABLE venue ALTER COLUMN country TYPE VARCHAR(3);
