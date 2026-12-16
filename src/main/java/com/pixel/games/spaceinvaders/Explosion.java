package com.pixel.games.spaceinvaders;

/**
 * Short-lived explosion particle effect rendered on enemy or boss destruction.
 */
public class Explosion {

    private final int x;
    private final int y;
    private double remainingSec;

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
        this.remainingSec = SpaceInvadersConfig.EXPLOSION_DURATION_SEC;
    }

    public void update(double dtSeconds) {
        this.remainingSec -= dtSeconds;
    }

    public boolean isExpired() {
        return remainingSec <= 0.0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getGlyph() {
        if (remainingSec > SpaceInvadersConfig.EXPLOSION_DURATION_SEC * 0.6) {
            return "*";
        }
        if (remainingSec > SpaceInvadersConfig.EXPLOSION_DURATION_SEC * 0.3) {
            return "+";
        }
        return ".";
    }
}
