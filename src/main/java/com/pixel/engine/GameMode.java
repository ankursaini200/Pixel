package com.pixel.engine;

/**
 * Supported play modes for PIXEL games.
 */
public enum GameMode {
    SINGLE_PLAYER("Single Player"),
    HUMAN_VS_HUMAN("Human vs Human"),
    HUMAN_VS_COMPUTER("Human vs Computer");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
