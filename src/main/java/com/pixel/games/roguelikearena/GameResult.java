package com.pixel.games.roguelikearena;

/**
 * Match outcome for Roguelike Arena.
 */
public enum GameResult {
    IN_PROGRESS,
    VICTORY,
    GAME_OVER;

    public boolean isTerminal() {
        return this != IN_PROGRESS;
    }
}
