package com.pixel.games.spaceinvaders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Manages a coordinated formation of enemies, boundary reversal, downward drops, and firing.
 */
public class EnemyFormation {

    public enum Pattern {
        STANDARD_GRID,
        STAGGERED_WAVE,
        V_FORMATION
    }

    private final List<Enemy> enemies = new ArrayList<>();
    private int direction = 1; // +1 right, -1 left
    private double horizontalSpeed;
    private double attackIntervalSec;
    private double attackTimer = 0.0;

    public EnemyFormation(double horizontalSpeed, double attackIntervalSec) {
        this.horizontalSpeed = horizontalSpeed;
        this.attackIntervalSec = attackIntervalSec;
    }

    public void spawnWave(int rows, int cols, Pattern pattern, int playfieldWidth) {
        enemies.clear();
        direction = 1;
        attackTimer = attackIntervalSec * 0.6;

        int spacingX = 4;
        int totalFormationWidth = (cols - 1) * spacingX + 2;
        int startX = Math.max(2, (playfieldWidth - totalFormationWidth) / 2);
        int startY = 2;

        for (int r = 0; r < rows; r++) {
            EnemyType type = resolveTypeForRow(r, rows);
            for (int c = 0; c < cols; c++) {
                if (pattern == Pattern.V_FORMATION && Math.abs(c - cols / 2) < r && r > 0) {
                    continue;
                }
                int xOffset = (pattern == Pattern.STAGGERED_WAVE && r % 2 == 1) ? 2 : 0;
                int x = Math.min(playfieldWidth - 4, startX + c * spacingX + xOffset);
                int y = startY + r * 2;
                enemies.add(new Enemy(x, y, type));
            }
        }
    }

    private EnemyType resolveTypeForRow(int row, int totalRows) {
        if (row == 0) {
            return EnemyType.SCOUT;
        }
        if (row == totalRows - 1 && totalRows >= 3) {
            return EnemyType.TANK;
        }
        return EnemyType.RAIDER;
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void update(
            double dtSeconds,
            int playfieldWidth,
            double playerX,
            Random random,
            List<EnemyProjectile> outProjectiles
    ) {
        if (enemies.isEmpty()) {
            return;
        }

        double dx = direction * horizontalSpeed * dtSeconds;
        boolean hitBoundary = false;

        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }
            double nextX = enemy.getX() + dx;
            if (nextX < 1.0 || nextX + enemy.getWidth() > playfieldWidth - 1.0) {
                hitBoundary = true;
                break;
            }
        }

        if (hitBoundary) {
            direction = -direction;
            for (Enemy enemy : enemies) {
                if (enemy.isActive()) {
                    enemy.translate(0.0, 1.0);
                }
            }
        } else {
            for (Enemy enemy : enemies) {
                if (enemy.isActive()) {
                    enemy.translate(dx, 0.0);
                }
            }
        }

        attackTimer -= dtSeconds;
        if (attackTimer <= 0.0) {
            attackTimer = attackIntervalSec;
            fireFromFormation(playerX, random, outProjectiles);
        }
    }

    private void fireFromFormation(double playerX, Random random, List<EnemyProjectile> outProjectiles) {
        List<Enemy> active = enemies.stream().filter(Enemy::isActive).toList();
        if (active.isEmpty()) {
            return;
        }
        Enemy shooter = active.get(random.nextInt(active.size()));
        double vx = 0.0;
        if (shooter.getType() == EnemyType.SCOUT) {
            double delta = playerX - shooter.getX();
            vx = Math.max(-4.0, Math.min(4.0, delta * 0.25));
        }
        outProjectiles.add(new EnemyProjectile(
                shooter.getX(),
                shooter.getY() + 1.0,
                vx,
                SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED
        ));
    }

    public void cleanupDestroyed() {
        enemies.removeIf(enemy -> !enemy.isActive());
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public boolean isEmpty() {
        return enemies.stream().noneMatch(Enemy::isActive);
    }

    public int getDirection() {
        return direction;
    }

    public double getLowestEnemyY() {
        double maxY = 0.0;
        for (Enemy enemy : enemies) {
            if (enemy.isActive() && enemy.getY() > maxY) {
                maxY = enemy.getY();
            }
        }
        return maxY;
    }
}
