package com.pixel.games.spaceinvaders;

/**
 * Downward (or angled) projectile fired by enemies or the boss.
 */
public class EnemyProjectile extends GameEntity {

    private final double velocityX;
    private final double velocityY;

    public EnemyProjectile(double x, double y, double velocityX, double velocityY) {
        super(x, y, 1, 1);
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    public void update(double dtSeconds, int playfieldWidth, int playfieldHeight) {
        if (!active) {
            return;
        }
        this.x += velocityX * dtSeconds;
        this.y += velocityY * dtSeconds;
        if (this.x < 1.0 || this.x >= playfieldWidth - 1 || this.y >= playfieldHeight - 1) {
            deactivate();
        }
    }
}
