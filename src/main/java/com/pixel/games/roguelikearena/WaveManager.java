package com.pixel.games.roguelikearena;

import java.util.List;

/**
 * Manages wave counter and wave spawning for Roguelike Arena.
 */
public class WaveManager {

    private final EnemyFactory enemyFactory;
    private int currentWave = 0;

    public WaveManager(EnemyFactory enemyFactory) {
        this.enemyFactory = enemyFactory;
    }

    public void reset() {
        this.currentWave = 0;
    }

    public List<Enemy> nextWave(int gridWidth, int gridHeight, int playerX, int playerY) {
        currentWave++;
        return enemyFactory.createWave(currentWave, gridWidth, gridHeight, playerX, playerY);
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public boolean isBossWave() {
        return currentWave > 0 && currentWave % ArenaConfig.BOSS_WAVE_INTERVAL == 0;
    }
}
