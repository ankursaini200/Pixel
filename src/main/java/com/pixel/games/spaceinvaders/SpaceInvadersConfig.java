package com.pixel.games.spaceinvaders;

/**
 * Configuration constants for Space Invaders playfield, timings, and difficulty progression.
 */
public final class SpaceInvadersConfig {

    public static final int DEFAULT_WIDTH = 56;
    public static final int DEFAULT_HEIGHT = 24;
    public static final int MIN_PLAYFIELD_WIDTH = 36;
    public static final int MIN_PLAYFIELD_HEIGHT = 18;

    public static final int TICK_INTERVAL_MS = 50;

    public static final int INITIAL_LIVES = 3;
    public static final double PLAYER_MOVE_STEP = 1.5;
    public static final double PLAYER_SHOOT_COOLDOWN_SEC = 0.28;
    public static final double PLAYER_INVULNERABILITY_SEC = 1.5;

    public static final double PLAYER_PROJECTILE_SPEED = 24.0;
    public static final double ENEMY_PROJECTILE_SPEED = 13.0;
    public static final int MAX_PLAYER_PROJECTILES = 5;

    public static final int WAVES_BEFORE_BOSS = 3;
    public static final double WAVE_TRANSITION_DURATION_SEC = 1.6;
    public static final double EXPLOSION_DURATION_SEC = 0.30;

    public static final int BOSS_MAX_HEALTH = 24;
    public static final int BOSS_SCORE_REWARD = 1000;
    public static final double BOSS_SPEED = 10.0;
    public static final double BOSS_ATTACK_INTERVAL_SEC = 1.1;

    private SpaceInvadersConfig() {
    }
}
