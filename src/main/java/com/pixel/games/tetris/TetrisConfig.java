package com.pixel.games.tetris;

/**
 * Configuration constants for Tetris playfield, scoring, and speed progression.
 */
public final class TetrisConfig {

    public static final int BOARD_WIDTH = 10;
    public static final int BOARD_HEIGHT = 20;

    public static final int LINES_PER_LEVEL = 10;
    public static final int BASE_GRAVITY_MS = 650;
    public static final int LEVEL_SPEED_STEP_MS = 55;
    public static final int MIN_GRAVITY_MS = 90;

    public static final int TICK_INTERVAL_MS = 40;

    private TetrisConfig() {
    }
}
