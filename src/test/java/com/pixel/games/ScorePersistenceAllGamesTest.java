package com.pixel.games;

import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.service.PlayerProfileService;
import com.pixel.persistence.service.ScorePersistenceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ScorePersistenceAllGamesTest {

    @Autowired private PlayerProfileService profileService;
    @Autowired private ScorePersistenceService scoreService;

    @Test
    void shouldPersistOutcomesForAllSixGamesAndPreventDuplicateSessions() {
        Player p = profileService.createProfile("All6_" + UUID.randomUUID().toString().substring(0, 5));

        String dupSession = "dup-" + UUID.randomUUID();
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                dupSession, "snake", GameMode.SINGLE_PLAYER, 100, 30L,
                GameOutcomeReport.Outcome.COMPLETED, Map.of("length", 10, "foodCollected", 7)));
        // Duplicate sessionId should be ignored
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                dupSession, "snake", GameMode.SINGLE_PLAYER, 999, 30L,
                GameOutcomeReport.Outcome.COMPLETED, Map.of("length", 99, "foodCollected", 99)));

        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                "s-" + UUID.randomUUID(), "tic-tac-toe", GameMode.HUMAN_VS_COMPUTER, 100, 15L,
                GameOutcomeReport.Outcome.WIN, Map.of()));
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                "s-" + UUID.randomUUID(), "space-invaders", GameMode.SINGLE_PLAYER, 500, 40L,
                GameOutcomeReport.Outcome.WIN, Map.of("wave", 3, "enemiesDestroyed", 20)));
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                "s-" + UUID.randomUUID(), "pac-man", GameMode.SINGLE_PLAYER, 1200, 60L,
                GameOutcomeReport.Outcome.COMPLETED, Map.of("level", 2, "pelletsCollected", 120, "ghostsEaten", 4, "fruitsCollected", 1)));
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                "s-" + UUID.randomUUID(), "connect-four", GameMode.HUMAN_VS_COMPUTER, 100, 25L,
                GameOutcomeReport.Outcome.DRAW, Map.of()));
        scoreService.recordGameOutcome(p.getId(), new GameOutcomeReport(
                "s-" + UUID.randomUUID(), "tetris", GameMode.SINGLE_PLAYER, 800, 45L,
                GameOutcomeReport.Outcome.COMPLETED, Map.of("linesCleared", 6, "level", 2)));

        PlayerStatistics stats = scoreService.getStatistics(p.getId());
        assertThat(stats.getTotalGamesPlayed()).isEqualTo(6);
        assertThat(stats.getSnakeHighScore()).isEqualTo(100);
        assertThat(stats.getTttWins()).isEqualTo(1);
        assertThat(stats.getSiHighScore()).isEqualTo(500);
        assertThat(stats.getPacmanHighScore()).isEqualTo(1200);
        assertThat(stats.getC4Draws()).isEqualTo(1);
        assertThat(stats.getTetrisHighScore()).isEqualTo(800);
    }
}
