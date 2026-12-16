package com.pixel.games.spaceinvaders;

/**
 * Tracks current score, session high score, and kill/wave counters.
 */
public class ScoreManager {

    private int score = 0;
    private int highScore = 0;
    private int enemiesDestroyed = 0;
    private int wavesCleared = 0;

    public void resetForNewGame() {
        this.score = 0;
        this.enemiesDestroyed = 0;
        this.wavesCleared = 0;
    }

    public void addEnemyKill(int points) {
        this.enemiesDestroyed++;
        addPoints(points);
    }

    public void addPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.score += points;
        if (this.score > this.highScore) {
            this.highScore = this.score;
        }
    }

    public void recordWaveCleared() {
        this.wavesCleared++;
    }

    public void setHighScore(int highScore) {
        this.highScore = Math.max(this.highScore, highScore);
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getEnemiesDestroyed() {
        return enemiesDestroyed;
    }

    public int getWavesCleared() {
        return wavesCleared;
    }
}
