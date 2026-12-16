package com.pixel.games.spaceinvaders;

/**
 * Upward-moving projectile fired by the player.
 */
public class Projectile extends GameEntity {

    private final double velocityY;

    public Projectile(double x, double y) {
        super(x, y, 1, 1);
        this.velocityY = -SpaceInvadersConfig.PLAYER_PROJECTILE_SPEED;
    }

    public void update(double dtSeconds) {
        if (!active) {
            return;
        }
        this.y += velocityY * dtSeconds;
        if (this.y < 1.0) {
            deactivate();
        }
    }
}
