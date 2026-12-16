package com.pixel.games;

/**
 * Availability status of a game entry in the PIXEL catalog.
 */
public enum GameStatus {
    COMING_SOON("Coming Soon"),
    AVAILABLE("Available");

    private final String label;

    GameStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isPlayable() {
        return this == AVAILABLE;
    }
}
