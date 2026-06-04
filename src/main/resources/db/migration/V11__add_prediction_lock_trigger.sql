-- DB-level enforcement of prediction lock (DL-005)
-- Prevents INSERT/UPDATE on match_prediction after lock_time regardless of how the DB is accessed.
-- Application-level check in MatchPredictionServiceImpl is the first line of defence;
-- this trigger is the last line — it cannot be bypassed.

CREATE OR REPLACE FUNCTION check_match_prediction_lock()
RETURNS TRIGGER AS $$
DECLARE
    v_lock_time TIMESTAMP;
BEGIN
    SELECT lock_time INTO v_lock_time
    FROM match
    WHERE id = NEW.match_id AND is_deleted = false;

    IF v_lock_time IS NULL THEN
        RAISE EXCEPTION 'Match % not found or is deleted', NEW.match_id;
    END IF;

    IF NOW() >= v_lock_time THEN
        RAISE EXCEPTION
            'Prediction window is closed for match %. Lock time was: %',
            NEW.match_id, v_lock_time;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_match_prediction_lock
    BEFORE INSERT OR UPDATE ON match_prediction
    FOR EACH ROW
    EXECUTE FUNCTION check_match_prediction_lock();
