-- PIXEL: Add PAC-MAN statistics columns while preserving historical schema compatibility

ALTER TABLE player_statistics ADD COLUMN pacman_high_score INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_highest_level INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_pellets_collected INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_ghosts_eaten INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_fruits_collected INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_games_played INTEGER NOT NULL DEFAULT 0;
ALTER TABLE player_statistics ADD COLUMN pacman_games_won INTEGER NOT NULL DEFAULT 0;
