package com.pixel.games.spaceinvaders;

/**
 * Base entity representation for Space Invaders playfield objects.
 */
public abstract class GameEntity {

    protected double x;
    protected double y;
    protected final int width;
    protected final int height;
    protected boolean active = true;

    protected GameEntity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int gridX() {
        return (int) Math.round(x);
    }

    public int gridY() {
        return (int) Math.round(y);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean intersects(GameEntity other) {
        if (other == null || !this.active || !other.active) {
            return false;
        }
        int ax1 = this.gridX();
        int ay1 = this.gridY();
        int ax2 = ax1 + this.width - 1;
        int ay2 = ay1 + this.height - 1;

        int bx1 = other.gridX();
        int by1 = other.gridY();
        int bx2 = bx1 + other.width - 1;
        int by2 = by1 + other.height - 1;

        return ax1 <= bx2 && ax2 >= bx1 && ay1 <= by2 && ay2 >= by1;
    }
}
