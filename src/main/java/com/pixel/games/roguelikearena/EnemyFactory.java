package com.pixel.games.roguelikearena;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Spawns enemy waves and boss encounters for Roguelike Arena.
 */
public class EnemyFactory {

    private final Random random;

    public EnemyFactory(Random random) {
        this.random = random;
    }

    public List<Enemy> createWave(int waveNumber, int gridWidth, int gridHeight, int playerX, int playerY) {
        List<Enemy> enemies = new ArrayList<>();
        boolean bossWave = (waveNumber % ArenaConfig.BOSS_WAVE_INTERVAL == 0);

        if (bossWave) {
            int[] pos = pickSpawnPosition(gridWidth, gridHeight, playerX, playerY, enemies);
            enemies.add(new Enemy(Enemy.Type.BOSS, pos[0], pos[1], waveNumber));
            int escortCount = 2;
            for (int i = 0; i < escortCount; i++) {
                int[] ep = pickSpawnPosition(gridWidth, gridHeight, playerX, playerY, enemies);
                enemies.add(new Enemy(Enemy.Type.GOBLIN, ep[0], ep[1], waveNumber));
            }
            return enemies;
        }

        int count = Math.min(8, 2 + waveNumber);
        for (int i = 0; i < count; i++) {
            Enemy.Type type = pickTypeForWave(waveNumber);
            int[] pos = pickSpawnPosition(gridWidth, gridHeight, playerX, playerY, enemies);
            enemies.add(new Enemy(type, pos[0], pos[1], waveNumber));
        }
        return enemies;
    }

    private Enemy.Type pickTypeForWave(int wave) {
        int roll = random.nextInt(100);
        if (wave == 1) {
            return roll < 70 ? Enemy.Type.GOBLIN : Enemy.Type.SKELETON;
        }
        if (wave == 2) {
            if (roll < 40) return Enemy.Type.GOBLIN;
            if (roll < 80) return Enemy.Type.SKELETON;
            return Enemy.Type.ORC;
        }
        if (roll < 25) return Enemy.Type.GOBLIN;
        if (roll < 50) return Enemy.Type.SKELETON;
        if (roll < 75) return Enemy.Type.ORC;
        return Enemy.Type.ASSASSIN;
    }

    private int[] pickSpawnPosition(int w, int h, int playerX, int playerY, List<Enemy> existing) {
        for (int attempt = 0; attempt < 40; attempt++) {
            int x = random.nextInt(w);
            int y = random.nextInt(h);
            if (Math.abs(x - playerX) + Math.abs(y - playerY) < 3) {
                continue;
            }
            boolean occupied = existing.stream().anyMatch(e -> e.getX() == x && e.getY() == y);
            if (!occupied) {
                return new int[]{x, y};
            }
        }
        return new int[]{0, 0};
    }
}
