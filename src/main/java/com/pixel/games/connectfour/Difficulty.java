package com.pixel.games.connectfour;

/**
 * AI difficulty levels for Connect Four.
 */
public enum Difficulty {
    EASY("Easy", "Random valid column"),
    MEDIUM("Medium", "Win/block tactics & center preference"),
    HARD("Hard", "Minimax with Alpha-Beta Pruning");

    private final String label;
    private final String description;

    Difficulty(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
}
