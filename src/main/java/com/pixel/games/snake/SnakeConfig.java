package com.pixel.games.snake;

/**
 * Configuration constants for Snake board dimensions, scoring, and speed progression.
 */
public final class SnakeConfig {

    public static final int DEFAULT_WIDTH = 36;
    public static final int DEFAULT_HEIGHT = 18;
    public static final int INITIAL_LENGTH = 3;
    public static final int POINTS_PER_FOOD = 10;

    public static final int BASE_TICK_INTERVAL_MS = 160;
    public static final int SPEED_STEP_MS = 8;
    public static final int MIN_TICK_INTERVAL_MS = 55;

    private SnakeConfig() {
    }
}
