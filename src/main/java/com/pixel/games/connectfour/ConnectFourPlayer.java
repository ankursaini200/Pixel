package com.pixel.games.connectfour;

/**
 * Represents the two players in Connect Four.
 */
public enum ConnectFourPlayer {
    ONE("Player 1", "●"),
    TWO("Player 2", "◎");

    private final String label;
    private final String token;

    ConnectFourPlayer(String label, String token) {
        this.label = label;
        this.token = token;
    }

    public String getLabel() {
        return label;
    }

    public String getToken() {
        return token;
    }

    public ConnectFourPlayer opposite() {
        return this == ONE ? TWO : ONE;
    }
}
