package com.pixel.games.spaceinvaders;

/**
 * Computes balanced wave difficulty parameters with bounded progression.
 */
public class LevelManager {

    public record WaveConfig(
            int waveNumber,
            int rows,
            int cols,
            double enemySpeed,
            double attackIntervalSec,
            EnemyFormation.Pattern pattern
    ) {
    }

    public WaveConfig getConfigForWave(int waveNumber, int playfieldWidth) {
        int safeWave = Math.max(1, waveNumber);
        int rows = Math.min(4, 2 + (safeWave - 1) / 2);
        int maxColsForWidth = Math.max(4, (playfieldWidth - 8) / 4);
        int cols = Math.min(maxColsForWidth, Math.min(9, 5 + safeWave));

        double speed = Math.min(12.0, 4.5 + (safeWave - 1) * 1.4);
        double attackInterval = Math.max(0.55, 1.55 - (safeWave - 1) * 0.22);

        EnemyFormation.Pattern[] patterns = EnemyFormation.Pattern.values();
        EnemyFormation.Pattern pattern = patterns[(safeWave - 1) % patterns.length];

        return new WaveConfig(safeWave, rows, cols, speed, attackInterval, pattern);
    }
}
