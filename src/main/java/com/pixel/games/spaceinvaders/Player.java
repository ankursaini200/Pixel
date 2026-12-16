package com.pixel.games.spaceinvaders;

/**
 * Represents the player's defending starfighter.
 */
public class Player extends GameEntity {

    private int lives;
    private double shootCooldownTimer = 0.0;
    private double invulnerabilityTimer = 0.0;
    private int playfieldWidth;

    public Player(int playfieldWidth, int playfieldHeight) {
        super(Math.max(1, (playfieldWidth - 3) / 2.0), playfieldHeight - 2, 3, 1);
        this.playfieldWidth = playfieldWidth;
        this.lives = SpaceInvadersConfig.INITIAL_LIVES;
    }

    public void updateTimers(double dtSeconds) {
        if (shootCooldownTimer > 0.0) {
            shootCooldownTimer = Math.max(0.0, shootCooldownTimer - dtSeconds);
        }
        if (invulnerabilityTimer > 0.0) {
            invulnerabilityTimer = Math.max(0.0, invulnerabilityTimer - dtSeconds);
        }
    }

    public void moveLeft(double delta) {
        this.x = Math.max(1.0, this.x - Math.abs(delta));
    }

    public void moveRight(double delta) {
        double maxX = Math.max(1.0, playfieldWidth - 1 - width);
        this.x = Math.min(maxX, this.x + Math.abs(delta));
    }

    public void clampToWidth(int newWidth, int newHeight) {
        this.playfieldWidth = newWidth;
        this.y = newHeight - 2;
        double maxX = Math.max(1.0, newWidth - 1 - width);
        this.x = Math.max(1.0, Math.min(maxX, this.x));
    }

    public boolean canShoot() {
        return shootCooldownTimer <= 0.0 && active;
    }

    public void triggerShootCooldown() {
        this.shootCooldownTimer = SpaceInvadersConfig.PLAYER_SHOOT_COOLDOWN_SEC;
    }

    public boolean isInvulnerable() {
        return invulnerabilityTimer > 0.0;
    }

    public boolean takeDamage() {
        if (isInvulnerable() || !active) {
            return false;
        }
        lives = Math.max(0, lives - 1);
        if (lives > 0) {
            invulnerabilityTimer = SpaceInvadersConfig.PLAYER_INVULNERABILITY_SEC;
            respawnAtCenter();
        } else {
            active = false;
        }
        return true;
    }

    public void respawnAtCenter() {
        this.x = Math.max(1.0, (playfieldWidth - width) / 2.0);
    }

    public int getLives() {
        return lives;
    }

    public double getShootCooldownTimer() {
        return shootCooldownTimer;
    }

    public double getInvulnerabilityTimer() {
        return invulnerabilityTimer;
    }
}
