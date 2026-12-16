package com.pixel.games.spaceinvaders;

import java.util.List;

/**
 * Pure collision detection logic for Space Invaders entities.
 */
public class CollisionDetector {

    public int resolvePlayerProjectilesVsEnemies(
            List<Projectile> projectiles,
            List<Enemy> enemies,
            ScoreManager scoreManager,
            List<Explosion> explosions
    ) {
        int hits = 0;
        for (Projectile proj : projectiles) {
            if (!proj.isActive()) {
                continue;
            }
            for (Enemy enemy : enemies) {
                if (!enemy.isActive()) {
                    continue;
                }
                if (proj.intersects(enemy)) {
                    proj.deactivate();
                    hits++;
                    boolean destroyed = enemy.hit();
                    if (destroyed) {
                        scoreManager.addEnemyKill(enemy.getType().getScoreValue());
                        explosions.add(new Explosion(enemy.gridX(), enemy.gridY()));
                    }
                    break; // Each projectile hits at most one enemy
                }
            }
        }
        return hits;
    }

    public boolean resolvePlayerProjectilesVsBoss(
            List<Projectile> projectiles,
            Boss boss,
            ScoreManager scoreManager,
            List<Explosion> explosions
    ) {
        if (boss == null || !boss.isActive()) {
            return false;
        }
        for (Projectile proj : projectiles) {
            if (!proj.isActive()) {
                continue;
            }
            if (proj.intersects(boss)) {
                proj.deactivate();
                explosions.add(new Explosion(proj.gridX(), proj.gridY()));
                boolean defeated = boss.takeDamage(1);
                if (defeated) {
                    scoreManager.addPoints(SpaceInvadersConfig.BOSS_SCORE_REWARD);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean resolveEnemyProjectilesVsPlayer(
            List<EnemyProjectile> enemyProjectiles,
            Player player,
            List<Explosion> explosions
    ) {
        if (player == null || !player.isActive()) {
            return false;
        }
        for (EnemyProjectile proj : enemyProjectiles) {
            if (!proj.isActive()) {
                continue;
            }
            if (proj.intersects(player)) {
                proj.deactivate();
                if (player.takeDamage()) {
                    explosions.add(new Explosion(player.gridX() + 1, player.gridY()));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean checkEnemiesBreachedPlayerLine(List<Enemy> enemies, Player player) {
        if (player == null) {
            return false;
        }
        int defenseY = player.gridY();
        for (Enemy enemy : enemies) {
            if (enemy.isActive() && (enemy.intersects(player) || enemy.gridY() >= defenseY)) {
                return true;
            }
        }
        return false;
    }
}
