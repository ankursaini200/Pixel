package com.pixel.performance;

import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.service.AchievementService;
import com.pixel.persistence.service.LeaderboardService;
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
class Phase10DatabasePerformanceTest {

    @Autowired private PlayerProfileService profileService;
    @Autowired private ScorePersistenceService scoreService;
    @Autowired private LeaderboardService leaderboardService;
    @Autowired private AchievementService achievementService;

    @Test
    void benchmarkRepeatedDatabaseOperations() {
        Player p1 = profileService.createProfile("DbBench1_" + UUID.randomUUID().toString().substring(0, 5));
        Player p2 = profileService.createProfile("DbBench2_" + UUID.randomUUID().toString().substring(0, 5));

        long tWrite0 = System.nanoTime();
        for (int i = 0; i < 50; i++) {
            scoreService.recordGameOutcome(p1.getId(), new GameOutcomeReport(
                    "db-bench-" + i + "-" + UUID.randomUUID(),
                    "snake",
                    GameMode.SINGLE_PLAYER,
                    100 + i,
                    20L,
                    GameOutcomeReport.Outcome.COMPLETED,
                    Map.of("length", 10, "foodCollected", 5)
            ));
        }
        double writeMs = (System.nanoTime() - tWrite0) / 1_000_000.0;

        long tRead0 = System.nanoTime();
        for (int i = 0; i < 50; i++) {
            profileService.selectProfile((i % 2 == 0) ? p1.getId() : p2.getId());
            leaderboardService.getOverallTopScores();
            leaderboardService.getTopPlayers();
            achievementService.getPlayerAchievements(p1);
        }
        double readMs = (System.nanoTime() - tRead0) / 1_000_000.0;

        System.out.printf("[DB] 50 score inserts: %.2f ms (%.2f ms/insert)%n", writeMs, writeMs / 50.0);
        System.out.printf("[DB] 50x4 profile/leaderboard/achievement reads: %.2f ms (%.2f ms/batch)%n", readMs, readMs / 50.0);

        assertThat(writeMs).isLessThan(10_000.0);
        assertThat(readMs).isLessThan(5_000.0);
    }
}
