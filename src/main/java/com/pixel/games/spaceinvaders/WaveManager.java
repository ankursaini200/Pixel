package com.pixel.games.spaceinvaders;

/**
 * Coordinates wave progression and triggers the boss encounter after configured waves.
 */
public class WaveManager {

    private final LevelManager levelManager;
    private final int wavesBeforeBoss;
    private int currentWave = 0;

    public WaveManager(LevelManager levelManager, int wavesBeforeBoss) {
        this.levelManager = levelManager;
        this.wavesBeforeBoss = Math.max(1, wavesBeforeBoss);
    }

    public void reset() {
        this.currentWave = 0;
    }

    public EnemyFormation spawnNextWave(int playfieldWidth) {
        currentWave++;
        LevelManager.WaveConfig cfg = levelManager.getConfigForWave(currentWave, playfieldWidth);
        EnemyFormation formation = new EnemyFormation(cfg.enemySpeed(), cfg.attackIntervalSec());
        formation.spawnWave(cfg.rows(), cfg.cols(), cfg.pattern(), playfieldWidth);
        return formation;
    }

    public boolean shouldTriggerBossAfterCurrentWave() {
        return currentWave >= wavesBeforeBoss;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public int getWavesBeforeBoss() {
        return wavesBeforeBoss;
    }
}
