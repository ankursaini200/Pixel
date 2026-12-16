package com.pixel.games.tictactoe;

/**
 * Outcome state of a Tic-Tac-Toe match.
 */
public enum GameResult {
    IN_PROGRESS,
    X_WINS,
    O_WINS,
    DRAW;

    public boolean isTerminal() {
        return this != IN_PROGRESS;
    }
}
