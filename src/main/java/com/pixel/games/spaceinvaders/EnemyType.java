package com.pixel.games.spaceinvaders;

import com.pixel.engine.GameColor;

/**
 * Enemy archetypes with distinct glyphs, hit points, and score values.
 */
public enum EnemyType {
    SCOUT("<>", 30, 1, GameColor.BRIGHT_CYAN),
    RAIDER("MW", 20, 1, GameColor.BRIGHT_GREEN),
    TANK("##", 40, 2, GameColor.YELLOW);

    private final String glyph;
    private final int scoreValue;
    private final int maxHp;
    private final GameColor color;

    EnemyType(String glyph, int scoreValue, int maxHp, GameColor color) {
        this.glyph = glyph;
        this.scoreValue = scoreValue;
        this.maxHp = maxHp;
        this.color = color;
    }

    public String getGlyph() {
        return glyph;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public GameColor getColor() {
        return color;
    }
}
