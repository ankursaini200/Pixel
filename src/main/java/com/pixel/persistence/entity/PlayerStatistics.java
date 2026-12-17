package com.pixel.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Aggregated general, competitive, and per-game statistics for a player profile.
 */
@Entity
@Table(name = "player_statistics")
public class PlayerStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false, unique = true)
    private Player player;

    @Column(name = "total_games_played", nullable = false)
    private int totalGamesPlayed;

    @Column(name = "total_playtime_seconds", nullable = false)
    private long totalPlaytimeSeconds;

    @Column(name = "total_wins", nullable = false)
    private int totalWins;

    @Column(name = "total_losses", nullable = false)
    private int totalLosses;

    @Column(name = "total_draws", nullable = false)
    private int totalDraws;

    @Column(name = "highest_score", nullable = false)
    private int highestScore;

    @Column(name = "total_score", nullable = false)
    private long totalScore;

    // Snake
    @Column(name = "snake_high_score", nullable = false)
    private int snakeHighScore;

    @Column(name = "snake_longest_length", nullable = false)
    private int snakeLongestLength;

    @Column(name = "snake_total_food", nullable = false)
    private int snakeTotalFood;

    // Tic-Tac-Toe
    @Column(name = "ttt_wins", nullable = false)
    private int tttWins;

    @Column(name = "ttt_losses", nullable = false)
    private int tttLosses;

    @Column(name = "ttt_draws", nullable = false)
    private int tttDraws;

    @Column(name = "ttt_hvh_wins", nullable = false)
    private int tttHvhWins;

    @Column(name = "ttt_hvh_losses", nullable = false)
    private int tttHvhLosses;

    @Column(name = "ttt_hvh_draws", nullable = false)
    private int tttHvhDraws;

    @Column(name = "ttt_hvc_wins", nullable = false)
    private int tttHvcWins;

    @Column(name = "ttt_hvc_losses", nullable = false)
    private int tttHvcLosses;

    @Column(name = "ttt_hvc_draws", nullable = false)
    private int tttHvcDraws;

    // Space Invaders
    @Column(name = "si_high_score", nullable = false)
    private int siHighScore;

    @Column(name = "si_highest_wave", nullable = false)
    private int siHighestWave;

    @Column(name = "si_enemies_destroyed", nullable = false)
    private int siEnemiesDestroyed;

    // Roguelike Arena
    @Column(name = "ra_highest_wave", nullable = false)
    private int raHighestWave;

    @Column(name = "ra_enemies_defeated", nullable = false)
    private int raEnemiesDefeated;

    @Column(name = "ra_bosses_defeated", nullable = false)
    private int raBossesDefeated;

    @Column(name = "ra_highest_score", nullable = false)
    private int raHighestScore;

    // Connect Four
    @Column(name = "c4_wins", nullable = false)
    private int c4Wins;

    @Column(name = "c4_losses", nullable = false)
    private int c4Losses;

    @Column(name = "c4_draws", nullable = false)
    private int c4Draws;

    @Column(name = "c4_hvh_wins", nullable = false)
    private int c4HvhWins;

    @Column(name = "c4_hvh_losses", nullable = false)
    private int c4HvhLosses;

    @Column(name = "c4_hvh_draws", nullable = false)
    private int c4HvhDraws;

    @Column(name = "c4_hvc_wins", nullable = false)
    private int c4HvcWins;

    @Column(name = "c4_hvc_losses", nullable = false)
    private int c4HvcLosses;

    @Column(name = "c4_hvc_draws", nullable = false)
    private int c4HvcDraws;

    // Tetris
    @Column(name = "tetris_high_score", nullable = false)
    private int tetrisHighScore;

    @Column(name = "tetris_total_lines", nullable = false)
    private int tetrisTotalLines;

    @Column(name = "tetris_highest_level", nullable = false)
    private int tetrisHighestLevel;

    @Column(name = "tetris_longest_duration_seconds", nullable = false)
    private long tetrisLongestDurationSeconds;

    // PAC-MAN
    @Column(name = "pacman_high_score", nullable = false)
    private int pacmanHighScore;

    @Column(name = "pacman_highest_level", nullable = false)
    private int pacmanHighestLevel;

    @Column(name = "pacman_pellets_collected", nullable = false)
    private int pacmanPelletsCollected;

    @Column(name = "pacman_ghosts_eaten", nullable = false)
    private int pacmanGhostsEaten;

    @Column(name = "pacman_fruits_collected", nullable = false)
    private int pacmanFruitsCollected;

    @Column(name = "pacman_games_played", nullable = false)
    private int pacmanGamesPlayed;

    @Column(name = "pacman_games_won", nullable = false)
    private int pacmanGamesWon;

    protected PlayerStatistics() {
    }

    public PlayerStatistics(Player player) {
        this.player = player;
    }

    public double getAverageScore() {
        return totalGamesPlayed == 0 ? 0.0 : (double) totalScore / totalGamesPlayed;
    }

    public Integer getId() { return id; }
    public Player getPlayer() { return player; }
    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public void setTotalGamesPlayed(int totalGamesPlayed) { this.totalGamesPlayed = totalGamesPlayed; }
    public long getTotalPlaytimeSeconds() { return totalPlaytimeSeconds; }
    public void setTotalPlaytimeSeconds(long totalPlaytimeSeconds) { this.totalPlaytimeSeconds = totalPlaytimeSeconds; }
    public int getTotalWins() { return totalWins; }
    public void setTotalWins(int totalWins) { this.totalWins = totalWins; }
    public int getTotalLosses() { return totalLosses; }
    public void setTotalLosses(int totalLosses) { this.totalLosses = totalLosses; }
    public int getTotalDraws() { return totalDraws; }
    public void setTotalDraws(int totalDraws) { this.totalDraws = totalDraws; }
    public int getHighestScore() { return highestScore; }
    public void setHighestScore(int highestScore) { this.highestScore = highestScore; }
    public long getTotalScore() { return totalScore; }
    public void setTotalScore(long totalScore) { this.totalScore = totalScore; }

    public int getSnakeHighScore() { return snakeHighScore; }
    public void setSnakeHighScore(int snakeHighScore) { this.snakeHighScore = snakeHighScore; }
    public int getSnakeLongestLength() { return snakeLongestLength; }
    public void setSnakeLongestLength(int snakeLongestLength) { this.snakeLongestLength = snakeLongestLength; }
    public int getSnakeTotalFood() { return snakeTotalFood; }
    public void setSnakeTotalFood(int snakeTotalFood) { this.snakeTotalFood = snakeTotalFood; }

    public int getTttWins() { return tttWins; }
    public void setTttWins(int tttWins) { this.tttWins = tttWins; }
    public int getTttLosses() { return tttLosses; }
    public void setTttLosses(int tttLosses) { this.tttLosses = tttLosses; }
    public int getTttDraws() { return tttDraws; }
    public void setTttDraws(int tttDraws) { this.tttDraws = tttDraws; }
    public int getTttHvhWins() { return tttHvhWins; }
    public void setTttHvhWins(int tttHvhWins) { this.tttHvhWins = tttHvhWins; }
    public int getTttHvhLosses() { return tttHvhLosses; }
    public void setTttHvhLosses(int tttHvhLosses) { this.tttHvhLosses = tttHvhLosses; }
    public int getTttHvhDraws() { return tttHvhDraws; }
    public void setTttHvhDraws(int tttHvhDraws) { this.tttHvhDraws = tttHvhDraws; }
    public int getTttHvcWins() { return tttHvcWins; }
    public void setTttHvcWins(int tttHvcWins) { this.tttHvcWins = tttHvcWins; }
    public int getTttHvcLosses() { return tttHvcLosses; }
    public void setTttHvcLosses(int tttHvcLosses) { this.tttHvcLosses = tttHvcLosses; }
    public int getTttHvcDraws() { return tttHvcDraws; }
    public void setTttHvcDraws(int tttHvcDraws) { this.tttHvcDraws = tttHvcDraws; }

    public int getSiHighScore() { return siHighScore; }
    public void setSiHighScore(int siHighScore) { this.siHighScore = siHighScore; }
    public int getSiHighestWave() { return siHighestWave; }
    public void setSiHighestWave(int siHighestWave) { this.siHighestWave = siHighestWave; }
    public int getSiEnemiesDestroyed() { return siEnemiesDestroyed; }
    public void setSiEnemiesDestroyed(int siEnemiesDestroyed) { this.siEnemiesDestroyed = siEnemiesDestroyed; }

    public int getRaHighestWave() { return raHighestWave; }
    public void setRaHighestWave(int raHighestWave) { this.raHighestWave = raHighestWave; }
    public int getRaEnemiesDefeated() { return raEnemiesDefeated; }
    public void setRaEnemiesDefeated(int raEnemiesDefeated) { this.raEnemiesDefeated = raEnemiesDefeated; }
    public int getRaBossesDefeated() { return raBossesDefeated; }
    public void setRaBossesDefeated(int raBossesDefeated) { this.raBossesDefeated = raBossesDefeated; }
    public int getRaHighestScore() { return raHighestScore; }
    public void setRaHighestScore(int raHighestScore) { this.raHighestScore = raHighestScore; }

    public int getC4Wins() { return c4Wins; }
    public void setC4Wins(int c4Wins) { this.c4Wins = c4Wins; }
    public int getC4Losses() { return c4Losses; }
    public void setC4Losses(int c4Losses) { this.c4Losses = c4Losses; }
    public int getC4Draws() { return c4Draws; }
    public void setC4Draws(int c4Draws) { this.c4Draws = c4Draws; }
    public int getC4HvhWins() { return c4HvhWins; }
    public void setC4HvhWins(int c4HvhWins) { this.c4HvhWins = c4HvhWins; }
    public int getC4HvhLosses() { return c4HvhLosses; }
    public void setC4HvhLosses(int c4HvhLosses) { this.c4HvhLosses = c4HvhLosses; }
    public int getC4HvhDraws() { return c4HvhDraws; }
    public void setC4HvhDraws(int c4HvhDraws) { this.c4HvhDraws = c4HvhDraws; }
    public int getC4HvcWins() { return c4HvcWins; }
    public void setC4HvcWins(int c4HvcWins) { this.c4HvcWins = c4HvcWins; }
    public int getC4HvcLosses() { return c4HvcLosses; }
    public void setC4HvcLosses(int c4HvcLosses) { this.c4HvcLosses = c4HvcLosses; }
    public int getC4HvcDraws() { return c4HvcDraws; }
    public void setC4HvcDraws(int c4HvcDraws) { this.c4HvcDraws = c4HvcDraws; }

    public int getTetrisHighScore() { return tetrisHighScore; }
    public void setTetrisHighScore(int tetrisHighScore) { this.tetrisHighScore = tetrisHighScore; }
    public int getTetrisTotalLines() { return tetrisTotalLines; }
    public void setTetrisTotalLines(int tetrisTotalLines) { this.tetrisTotalLines = tetrisTotalLines; }
    public int getTetrisHighestLevel() { return tetrisHighestLevel; }
    public void setTetrisHighestLevel(int tetrisHighestLevel) { this.tetrisHighestLevel = tetrisHighestLevel; }
    public long getTetrisLongestDurationSeconds() { return tetrisLongestDurationSeconds; }
    public void setTetrisLongestDurationSeconds(long tetrisLongestDurationSeconds) {
        this.tetrisLongestDurationSeconds = tetrisLongestDurationSeconds;
    }

    public int getPacmanHighScore() { return pacmanHighScore; }
    public void setPacmanHighScore(int pacmanHighScore) { this.pacmanHighScore = pacmanHighScore; }
    public int getPacmanHighestLevel() { return pacmanHighestLevel; }
    public void setPacmanHighestLevel(int pacmanHighestLevel) { this.pacmanHighestLevel = pacmanHighestLevel; }
    public int getPacmanPelletsCollected() { return pacmanPelletsCollected; }
    public void setPacmanPelletsCollected(int pacmanPelletsCollected) { this.pacmanPelletsCollected = pacmanPelletsCollected; }
    public int getPacmanGhostsEaten() { return pacmanGhostsEaten; }
    public void setPacmanGhostsEaten(int pacmanGhostsEaten) { this.pacmanGhostsEaten = pacmanGhostsEaten; }
    public int getPacmanFruitsCollected() { return pacmanFruitsCollected; }
    public void setPacmanFruitsCollected(int pacmanFruitsCollected) { this.pacmanFruitsCollected = pacmanFruitsCollected; }
    public int getPacmanGamesPlayed() { return pacmanGamesPlayed; }
    public void setPacmanGamesPlayed(int pacmanGamesPlayed) { this.pacmanGamesPlayed = pacmanGamesPlayed; }
    public int getPacmanGamesWon() { return pacmanGamesWon; }
    public void setPacmanGamesWon(int pacmanGamesWon) { this.pacmanGamesWon = pacmanGamesWon; }
}
