package com.pixel.games.tetris;

/**
 * Tracks Tetris score, high score, cleared lines, level progression, and gravity speed.
 */
public class ScoreManager {

    private int score = 0;
    private int highScore = 0;
    private int linesCleared = 0;
    private int level = 1;

    public void resetForNewGame() {
        this.score = 0;
        this.linesCleared = 0;
        this.level = 1;
    }

    public void recordLineClears(int count) {
        if (count <= 0) {
            return;
        }
        int basePoints = switch (count) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 500;
            default -> 800; // 4 lines (Tetris)
        };
        addPoints(basePoints * level);
        this.linesCleared += count;
        this.level = 1 + (this.linesCleared / TetrisConfig.LINES_PER_LEVEL);
    }

    public void recordSoftDrop(int cells) {
        addPoints(cells);
    }

    public void recordHardDrop(int cells) {
        addPoints(cells * 2);
    }

    private void addPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.score += points;
        if (this.score > this.highScore) {
            this.highScore = this.score;
        }
    }

    public int getGravityIntervalMs() {
        int interval = TetrisConfig.BASE_GRAVITY_MS - ((level - 1) * TetrisConfig.LEVEL_SPEED_STEP_MS);
        return Math.max(TetrisConfig.MIN_GRAVITY_MS, interval);
    }

    public void setHighScore(int highScore) {
        this.highScore = Math.max(this.highScore, highScore);
    }

    public int getScore() { return score; }
    public int getHighScore() { return highScore; }
    public int getLinesCleared() { return linesCleared; }
    public int getLevel() { return level; }
}
