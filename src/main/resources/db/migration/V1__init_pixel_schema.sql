-- PIXEL Phase 6: Normalized SQLite Schema

CREATE TABLE players (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    is_default BOOLEAN NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL,
    last_active_at TEXT NOT NULL
);

CREATE TABLE player_statistics (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL UNIQUE,
    total_games_played INTEGER NOT NULL DEFAULT 0,
    total_playtime_seconds BIGINT NOT NULL DEFAULT 0,
    total_wins INTEGER NOT NULL DEFAULT 0,
    total_losses INTEGER NOT NULL DEFAULT 0,
    total_draws INTEGER NOT NULL DEFAULT 0,
    highest_score INTEGER NOT NULL DEFAULT 0,
    total_score BIGINT NOT NULL DEFAULT 0,

    snake_high_score INTEGER NOT NULL DEFAULT 0,
    snake_longest_length INTEGER NOT NULL DEFAULT 0,
    snake_total_food INTEGER NOT NULL DEFAULT 0,

    ttt_wins INTEGER NOT NULL DEFAULT 0,
    ttt_losses INTEGER NOT NULL DEFAULT 0,
    ttt_draws INTEGER NOT NULL DEFAULT 0,
    ttt_hvh_wins INTEGER NOT NULL DEFAULT 0,
    ttt_hvh_losses INTEGER NOT NULL DEFAULT 0,
    ttt_hvh_draws INTEGER NOT NULL DEFAULT 0,
    ttt_hvc_wins INTEGER NOT NULL DEFAULT 0,
    ttt_hvc_losses INTEGER NOT NULL DEFAULT 0,
    ttt_hvc_draws INTEGER NOT NULL DEFAULT 0,

    si_high_score INTEGER NOT NULL DEFAULT 0,
    si_highest_wave INTEGER NOT NULL DEFAULT 0,
    si_enemies_destroyed INTEGER NOT NULL DEFAULT 0,

    ra_highest_wave INTEGER NOT NULL DEFAULT 0,
    ra_enemies_defeated INTEGER NOT NULL DEFAULT 0,
    ra_bosses_defeated INTEGER NOT NULL DEFAULT 0,
    ra_highest_score INTEGER NOT NULL DEFAULT 0,

    c4_wins INTEGER NOT NULL DEFAULT 0,
    c4_losses INTEGER NOT NULL DEFAULT 0,
    c4_draws INTEGER NOT NULL DEFAULT 0,
    c4_hvh_wins INTEGER NOT NULL DEFAULT 0,
    c4_hvh_losses INTEGER NOT NULL DEFAULT 0,
    c4_hvh_draws INTEGER NOT NULL DEFAULT 0,
    c4_hvc_wins INTEGER NOT NULL DEFAULT 0,
    c4_hvc_losses INTEGER NOT NULL DEFAULT 0,
    c4_hvc_draws INTEGER NOT NULL DEFAULT 0,

    tetris_high_score INTEGER NOT NULL DEFAULT 0,
    tetris_total_lines INTEGER NOT NULL DEFAULT 0,
    tetris_highest_level INTEGER NOT NULL DEFAULT 0,
    tetris_longest_duration_seconds BIGINT NOT NULL DEFAULT 0,

    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

CREATE TABLE player_settings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL UNIQUE,
    theme_name TEXT NOT NULL DEFAULT 'Neon Arcade',
    animations_enabled BOOLEAN NOT NULL DEFAULT 1,
    sound_enabled BOOLEAN NOT NULL DEFAULT 1,
    ttt_default_difficulty TEXT NOT NULL DEFAULT 'MEDIUM',
    c4_default_difficulty TEXT NOT NULL DEFAULT 'MEDIUM',
    updated_at TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

CREATE TABLE game_scores (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id TEXT NOT NULL UNIQUE,
    player_id INTEGER NOT NULL,
    game_id TEXT NOT NULL,
    game_mode TEXT NOT NULL,
    score INTEGER NOT NULL DEFAULT 0,
    duration_seconds BIGINT NOT NULL DEFAULT 0,
    outcome TEXT NOT NULL,
    metadata_json TEXT,
    played_at TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

CREATE INDEX idx_game_scores_game_score ON game_scores (game_id, score DESC);
CREATE INDEX idx_game_scores_player_game ON game_scores (player_id, game_id);

CREATE TABLE game_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id TEXT NOT NULL UNIQUE,
    player_id INTEGER NOT NULL,
    game_id TEXT NOT NULL,
    game_mode TEXT NOT NULL,
    score INTEGER NOT NULL DEFAULT 0,
    duration_seconds BIGINT NOT NULL DEFAULT 0,
    outcome TEXT NOT NULL,
    summary TEXT,
    played_at TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

CREATE INDEX idx_game_history_player_played ON game_history (player_id, played_at DESC);

CREATE TABLE achievements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    code TEXT NOT NULL UNIQUE,
    game_id TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    target_value INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL
);

CREATE TABLE player_achievements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    achievement_id INTEGER NOT NULL,
    progress_value INTEGER NOT NULL DEFAULT 0,
    unlocked BOOLEAN NOT NULL DEFAULT 0,
    unlocked_at TEXT,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (achievement_id) REFERENCES achievements(id) ON DELETE CASCADE,
    UNIQUE (player_id, achievement_id)
);

CREATE INDEX idx_player_achievements_player ON player_achievements (player_id, unlocked);

CREATE TABLE game_saves (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    game_id TEXT NOT NULL,
    save_version INTEGER NOT NULL DEFAULT 1,
    state_json TEXT NOT NULL,
    saved_at TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    UNIQUE (player_id, game_id)
);
