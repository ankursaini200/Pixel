package com.pixel.games.connectfour;

/**
 * Match outcome for Connect Four.
 */
public enum GameResult {
    IN_PROGRESS,
    PLAYER_ONE_WINS,
    PLAYER_TWO_WINS,
    DRAW;

    public boolean isTerminal() {
        return this != IN_PROGRESS;
    }
}
