package com.pixel.persistence.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.persistence.entity.GameHistory;
import com.pixel.persistence.entity.GameScore;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.repository.GameHistoryRepository;
import com.pixel.persistence.repository.GameScoreRepository;
import com.pixel.persistence.repository.PlayerRepository;
import com.pixel.persistence.repository.PlayerStatisticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Transactional persistence service for game scores, match history, player statistics,
 * and achievement evaluation.
 */
@Service
public class ScorePersistenceService {

    private final PlayerRepository playerRepository;
    private final PlayerStatisticsRepository statisticsRepository;
    private final GameScoreRepository scoreRepository;
    private final GameHistoryRepository historyRepository;
    private final AchievementService achievementService;
    private final ObjectMapper objectMapper;

    public ScorePersistenceService(
            PlayerRepository playerRepository,
            PlayerStatisticsRepository statisticsRepository,
            GameScoreRepository scoreRepository,
            GameHistoryRepository historyRepository,
            AchievementService achievementService,
            ObjectMapper objectMapper
    ) {
        this.playerRepository = playerRepository;
        this.statisticsRepository = statisticsRepository;
        this.scoreRepository = scoreRepository;
        this.historyRepository = historyRepository;
        this.achievementService = achievementService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<AchievementNotification> recordGameOutcome(Integer playerId, GameOutcomeReport report) {
        if (report == null) {
            return List.of();
        }
        // Prevent duplicate score submissions for the same session
        if (scoreRepository.existsBySessionId(report.sessionId())) {
            return List.of();
        }

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ProfileException("Player not found: " + playerId));
        player.touchLastActive();
        playerRepository.save(player);

        String now = Instant.now().toString();
        String metadataJson = serializeMetrics(report);

        scoreRepository.save(new GameScore(
                report.sessionId(),
                player,
                report.gameId(),
                report.mode().name(),
                report.score(),
                report.durationSeconds(),
                report.outcome().name(),
                metadataJson,
                now
        ));

        String summary = buildSummary(report);
        historyRepository.save(new GameHistory(
                report.sessionId(),
                player,
                report.gameId(),
                report.mode().name(),
                report.score(),
                report.durationSeconds(),
                report.outcome().name(),
                summary,
                now
        ));

        PlayerStatistics stats = statisticsRepository.findByPlayerId(playerId)
                .orElseGet(() -> statisticsRepository.save(new PlayerStatistics(player)));

        updateStatistics(stats, report);
        statisticsRepository.save(stats);

        return achievementService.evaluateAfterGame(player, stats, report);
    }

    @Transactional(readOnly = true)
    public PlayerStatistics getStatistics(Integer playerId) {
        return statisticsRepository.findByPlayerId(playerId)
                .orElseThrow(() -> new ProfileException("Statistics not found for player: " + playerId));
    }

    @Transactional(readOnly = true)
    public List<GameHistory> getRecentHistory(Integer playerId) {
        return historyRepository.findTop15ByPlayerIdOrderByPlayedAtDesc(playerId);
    }

    private void updateStatistics(PlayerStatistics stats, GameOutcomeReport report) {
        stats.setTotalGamesPlayed(stats.getTotalGamesPlayed() + 1);
        stats.setTotalPlaytimeSeconds(stats.getTotalPlaytimeSeconds() + Math.max(0L, report.durationSeconds()));
        stats.setTotalScore(stats.getTotalScore() + Math.max(0, report.score()));
        if (report.score() > stats.getHighestScore()) {
            stats.setHighestScore(report.score());
        }

        switch (report.outcome()) {
            case WIN -> stats.setTotalWins(stats.getTotalWins() + 1);
            case LOSS -> stats.setTotalLosses(stats.getTotalLosses() + 1);
            case DRAW -> stats.setTotalDraws(stats.getTotalDraws() + 1);
            default -> {
            }
        }

        switch (report.gameId()) {
            case "snake" -> {
                stats.setSnakeHighScore(Math.max(stats.getSnakeHighScore(), report.score()));
                stats.setSnakeLongestLength(Math.max(stats.getSnakeLongestLength(), report.metric("snakeLength")));
                stats.setSnakeTotalFood(stats.getSnakeTotalFood() + report.metric("foodEaten"));
            }
            case "tic-tac-toe" -> updateTicTacToeStats(stats, report);
            case "space-invaders" -> {
                stats.setSiHighScore(Math.max(stats.getSiHighScore(), report.score()));
                stats.setSiHighestWave(Math.max(stats.getSiHighestWave(), report.metric("wave")));
                stats.setSiEnemiesDestroyed(stats.getSiEnemiesDestroyed() + report.metric("enemiesDestroyed"));
            }
            case "roguelike-arena" -> {
                stats.setRaHighestWave(Math.max(stats.getRaHighestWave(), report.metric("wave")));
                stats.setRaEnemiesDefeated(stats.getRaEnemiesDefeated() + report.metric("enemiesDefeated"));
                stats.setRaBossesDefeated(stats.getRaBossesDefeated() + report.metric("bossesDefeated"));
                stats.setRaHighestScore(Math.max(stats.getRaHighestScore(), report.score()));
            }
            case "pac-man" -> {
                stats.setPacmanHighScore(Math.max(stats.getPacmanHighScore(), report.score()));
                stats.setPacmanHighestLevel(Math.max(stats.getPacmanHighestLevel(), report.metric("level")));
                stats.setPacmanPelletsCollected(stats.getPacmanPelletsCollected() + report.metric("pelletsCollected"));
                stats.setPacmanGhostsEaten(stats.getPacmanGhostsEaten() + report.metric("ghostsEaten"));
                stats.setPacmanFruitsCollected(stats.getPacmanFruitsCollected() + report.metric("fruitsCollected"));
                stats.setPacmanGamesPlayed(stats.getPacmanGamesPlayed() + 1);
                if (report.outcome() == GameOutcomeReport.Outcome.WIN) {
                    stats.setPacmanGamesWon(stats.getPacmanGamesWon() + 1);
                }
            }
            case "connect-four" -> updateConnectFourStats(stats, report);
            case "tetris" -> {
                stats.setTetrisHighScore(Math.max(stats.getTetrisHighScore(), report.score()));
                stats.setTetrisTotalLines(stats.getTetrisTotalLines() + report.metric("linesCleared"));
                stats.setTetrisHighestLevel(Math.max(stats.getTetrisHighestLevel(), report.metric("level")));
                stats.setTetrisLongestDurationSeconds(
                        Math.max(stats.getTetrisLongestDurationSeconds(), report.durationSeconds()));
            }
            default -> {
            }
        }
    }

    private void updateTicTacToeStats(PlayerStatistics stats, GameOutcomeReport report) {
        boolean hvh = report.mode() == GameMode.HUMAN_VS_HUMAN;
        switch (report.outcome()) {
            case WIN -> {
                stats.setTttWins(stats.getTttWins() + 1);
                if (hvh) stats.setTttHvhWins(stats.getTttHvhWins() + 1);
                else stats.setTttHvcWins(stats.getTttHvcWins() + 1);
            }
            case LOSS -> {
                stats.setTttLosses(stats.getTttLosses() + 1);
                if (hvh) stats.setTttHvhLosses(stats.getTttHvhLosses() + 1);
                else stats.setTttHvcLosses(stats.getTttHvcLosses() + 1);
            }
            case DRAW -> {
                stats.setTttDraws(stats.getTttDraws() + 1);
                if (hvh) stats.setTttHvhDraws(stats.getTttHvhDraws() + 1);
                else stats.setTttHvcDraws(stats.getTttHvcDraws() + 1);
            }
            default -> {
            }
        }
    }

    private void updateConnectFourStats(PlayerStatistics stats, GameOutcomeReport report) {
        boolean hvh = report.mode() == GameMode.HUMAN_VS_HUMAN;
        switch (report.outcome()) {
            case WIN -> {
                stats.setC4Wins(stats.getC4Wins() + 1);
                if (hvh) stats.setC4HvhWins(stats.getC4HvhWins() + 1);
                else stats.setC4HvcWins(stats.getC4HvcWins() + 1);
            }
            case LOSS -> {
                stats.setC4Losses(stats.getC4Losses() + 1);
                if (hvh) stats.setC4HvhLosses(stats.getC4HvhLosses() + 1);
                else stats.setC4HvcLosses(stats.getC4HvcLosses() + 1);
            }
            case DRAW -> {
                stats.setC4Draws(stats.getC4Draws() + 1);
                if (hvh) stats.setC4HvhDraws(stats.getC4HvhDraws() + 1);
                else stats.setC4HvcDraws(stats.getC4HvcDraws() + 1);
            }
            default -> {
            }
        }
    }

    private String serializeMetrics(GameOutcomeReport report) {
        try {
            return objectMapper.writeValueAsString(report.metrics());
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String buildSummary(GameOutcomeReport report) {
        return report.gameId() + " (" + report.mode().name() + ") - "
                + report.outcome().name() + ", Score: " + report.score();
    }
}
