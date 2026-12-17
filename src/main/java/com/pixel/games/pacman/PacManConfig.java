package com.pixel.games.pacman;

/**
 * Configuration constants for PAC-MAN gameplay, scoring, and level progression.
 */
public final class PacManConfig {

    public static final int INITIAL_LIVES = 3;
    public static final int MAX_LEVELS = 3;

    public static final int PELLET_POINTS = 10;
    public static final int POWER_PELLET_POINTS = 50;
    public static final int BASE_GHOST_POINTS = 200;
    public static final int LEVEL_CLEAR_BONUS = 500;

    public static final int POWER_MODE_TICKS = 45;
    public static final int POWER_FLASH_THRESHOLD = 12;
    public static final int SCATTER_TICKS = 28;
    public static final int CHASE_TICKS = 65;

    public static final int DYING_ANIM_TICKS = 10;
    public static final int LEVEL_CLEAR_ANIM_TICKS = 14;
    public static final int FRUIT_DURATION_TICKS = 55;

    public static final int BASE_TICK_INTERVAL_MS = 145;
    public static final int LEVEL_SPEED_STEP_MS = 15;
    public static final int MIN_TICK_INTERVAL_MS = 95;

    private PacManConfig() {
    }
}
