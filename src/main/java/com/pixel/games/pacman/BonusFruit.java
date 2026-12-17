package com.pixel.games.pacman;

import com.pixel.engine.GameColor;

/**
 * Bonus fruits that spawn mid-level in PAC-MAN.
 */
public enum BonusFruit {
    CHERRY("Cherry", "%", GameColor.RED, 100),
    STRAWBERRY("Strawberry", "@", GameColor.MAGENTA, 300),
    ORANGE("Orange", "O", GameColor.ORANGE, 500),
    APPLE("Apple", "Q", GameColor.BRIGHT_GREEN, 700);

    private final String label;
    private final String symbol;
    private final GameColor color;
    private final int points;

    BonusFruit(String label, String symbol, GameColor color, int points) {
        this.label = label;
        this.symbol = symbol;
        this.color = color;
        this.points = points;
    }

    public String getLabel() { return label; }
    public String getSymbol() { return symbol; }
    public GameColor getColor() { return color; }
    public int getPoints() { return points; }

    public static BonusFruit forLevel(int level) {
        BonusFruit[] values = values();
        return values[Math.min(values.length - 1, Math.max(0, level - 1))];
    }
}
