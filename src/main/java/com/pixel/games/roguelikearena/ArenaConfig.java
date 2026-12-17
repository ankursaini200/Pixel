package com.pixel.games.roguelikearena;

/**
 * Configuration constants for Roguelike Arena.
 */
public final class ArenaConfig {

    public static final int GRID_WIDTH = 22;
    public static final int GRID_HEIGHT = 12;

    public static final int INITIAL_PLAYER_HP = 100;
    public static final int INITIAL_PLAYER_STAMINA = 50;
    public static final int STAMINA_REGEN_PER_TURN = 5;
    public static final int ABILITY_STAMINA_COST = 20;

    public static final int BOSS_WAVE_INTERVAL = 3;
    public static final double BASE_CRIT_CHANCE = 0.15;

    private ArenaConfig() {
    }
}
