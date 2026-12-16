package com.pixel.games.spaceinvaders;

import java.util.List;

/**
 * Final boss encounter with dedicated health, sweeping movement, and multi-pattern attacks.
 */
public class Boss extends GameEntity {

    public static final String ROW_TOP = "/=[O]=\\";
    public static final String ROW_BOT = "\\=====/";

    private int hp;
    private final int maxHp;
    private int direction = 1;
    private double attackTimer = SpaceInvadersConfig.BOSS_ATTACK_INTERVAL_SEC;
    private int attackPatternIndex = 0;

    public Boss(int playfieldWidth) {
        super(Math.max(2, (playfieldWidth - 7) / 2.0), 3.0, 7, 2);
        this.maxHp = SpaceInvadersConfig.BOSS_MAX_HEALTH;
        this.hp = maxHp;
    }

    public void update(
            double dtSeconds,
            int playfieldWidth,
            double playerX,
            List<EnemyProjectile> outProjectiles
    ) {
        if (!active) {
            return;
        }

        double nextX = x + direction * SpaceInvadersConfig.BOSS_SPEED * dtSeconds;
        if (nextX < 2.0) {
            x = 2.0;
            direction = 1;
        } else if (nextX + width > playfieldWidth - 2.0) {
            x = Math.max(2.0, playfieldWidth - 2.0 - width);
            direction = -1;
        } else {
            x = nextX;
        }

        attackTimer -= dtSeconds;
        if (attackTimer <= 0.0) {
            attackTimer = SpaceInvadersConfig.BOSS_ATTACK_INTERVAL_SEC;
            firePattern(playerX, outProjectiles);
            attackPatternIndex = (attackPatternIndex + 1) % 3;
        }
    }

    private void firePattern(double playerX, List<EnemyProjectile> outProjectiles) {
        double centerX = x + width / 2.0;
        double spawnY = y + height;

        switch (attackPatternIndex) {
            case 0 -> {
                // 3-way spread shot
                outProjectiles.add(new EnemyProjectile(centerX, spawnY, -5.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
                outProjectiles.add(new EnemyProjectile(centerX, spawnY, 0.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
                outProjectiles.add(new EnemyProjectile(centerX, spawnY, 5.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
            }
            case 1 -> {
                // Aimed twin burst
                double vx = Math.max(-6.0, Math.min(6.0, (playerX - centerX) * 0.4));
                outProjectiles.add(new EnemyProjectile(centerX - 1, spawnY, vx, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED + 2.0));
                outProjectiles.add(new EnemyProjectile(centerX + 1, spawnY, vx, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED + 2.0));
            }
            default -> {
                // Wide 4-shot barrage
                outProjectiles.add(new EnemyProjectile(x, spawnY, 0.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
                outProjectiles.add(new EnemyProjectile(x + 2, spawnY, 0.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
                outProjectiles.add(new EnemyProjectile(x + 4, spawnY, 0.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
                outProjectiles.add(new EnemyProjectile(x + 6, spawnY, 0.0, SpaceInvadersConfig.ENEMY_PROJECTILE_SPEED));
            }
        }
    }

    public boolean takeDamage(int amount) {
        if (!active || amount <= 0) {
            return false;
        }
        hp = Math.max(0, hp - amount);
        if (hp == 0) {
            deactivate();
            return true;
        }
        return false;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }
}
