-- Sports
INSERT INTO sport (name, description) VALUES
    ('CRICKET',  'Cricket leagues and tournaments'),
    ('FOOTBALL', 'Football leagues and tournaments'),
    ('TENNIS',   'Tennis tournaments'),
    ('KABADDI',  'Kabaddi leagues');

-- Season statuses
INSERT INTO season_status (code, description) VALUES
    ('DRAFT',       'Season created but not yet open for predictions'),
    ('ACTIVE',      'Season is open — league predictions accepted'),
    ('IN_PROGRESS', 'First match has started'),
    ('COMPLETED',   'All matches done, results entered'),
    ('CLOSED',      'Admin verified and closed — read-only, no amendments');

-- Roles
INSERT INTO role (name, description) VALUES
    ('ADMIN', 'Platform administrator — manages league setup and enters results'),
    ('USER',  'Regular participant — makes predictions and views leaderboard');

-- Cricket skills
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'BATTER',      'Specialist batsman'     FROM sport WHERE name = 'CRICKET';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'BOWLER',      'Specialist bowler'      FROM sport WHERE name = 'CRICKET';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'ALL_ROUNDER', 'Bats and bowls'         FROM sport WHERE name = 'CRICKET';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'WICKET_KEEPER', 'Wicket keeper'        FROM sport WHERE name = 'CRICKET';

-- Football skills
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'GOALKEEPER', 'Goalkeeper'              FROM sport WHERE name = 'FOOTBALL';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'DEFENDER',   'Defensive player'        FROM sport WHERE name = 'FOOTBALL';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'MIDFIELDER', 'Midfield player'         FROM sport WHERE name = 'FOOTBALL';
INSERT INTO player_skill (sport_id, name, description)
SELECT id, 'FORWARD',    'Attacking player'        FROM sport WHERE name = 'FOOTBALL';
