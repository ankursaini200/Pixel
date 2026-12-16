package com.pixel.games.tictactoe;

/**
 * AI difficulty levels for Human vs Computer Tic-Tac-Toe.
 */
public enum Difficulty {
    EASY("Easy", "Random valid moves"),
    MEDIUM("Medium", "Tactical win/block + center/corner heuristics"),
    HARD("Hard", "Optimal Minimax with Alpha-Beta Pruning");

    private final String label;
    private final String description;

    Difficulty(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
