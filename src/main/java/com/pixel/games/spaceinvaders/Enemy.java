package com.pixel.games.spaceinvaders;

/**
 * Individual alien invader entity.
 */
public class Enemy extends GameEntity {

    private final EnemyType type;
    private int hp;

    public Enemy(double x, double y, EnemyType type) {
        super(x, y, 2, 1);
        this.type = type;
        this.hp = type.getMaxHp();
    }

    public EnemyType getType() {
        return type;
    }

    public int getHp() {
        return hp;
    }

    public boolean hit() {
        if (!active) {
            return false;
        }
        hp--;
        if (hp <= 0) {
            deactivate();
            return true;
        }
        return false;
    }

    public void translate(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }
}
