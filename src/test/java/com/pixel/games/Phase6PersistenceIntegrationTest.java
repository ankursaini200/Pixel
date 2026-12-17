package com.pixel.games;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.engine.GameRenderer;
import com.pixel.games.snake.SnakeGame;
import com.pixel.persistence.entity.GameSave;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerAchievement;
import com.pixel.persistence.entity.PlayerSettings;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.repository.GameSaveRepository;
import com.pixel.persistence.service.AchievementNotification;
import com.pixel.persistence.service.AchievementService;
import com.pixel.persistence.service.GameSaveException;
import com.pixel.persistence.service.GameSaveService;
import com.pixel.persistence.service.LeaderboardService;
import com.pixel.persistence.service.PlayerProfileService;
import com.pixel.persistence.service.ProfileException;
import com.pixel.persistence.service.ScorePersistenceService;
import com.pixel.persistence.service.SettingsPersistenceService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class Phase6PersistenceIntegrationTest {

    public record SampleSaveState(int level, int score) {
    }

    @Autowired private PlayerProfileService profileService;
    @Autowired private SettingsPersistenceService settingsService;
    @Autowired private ScorePersistenceService scoreService;
    @Autowired private AchievementService achievementService;
    @Autowired private LeaderboardService leaderboardService;
    @Autowired private GameSaveService saveService;
    @Autowired private GameSaveRepository saveRepository;
    @Autowired private GameManager gameManager;

    @Test
    void shouldManageProfilesWithDuplicateAndLastProfileGuards() {
        Player active = profileService.getActivePlayer();
        assertThat(active).isNotNull();

        String nameA = "Alice_" + UUID.randomUUID().toString().substring(0, 5);
        Player alice = profileService.createProfile(nameA);
        assertThat(alice.getName()).isEqualTo(nameA);

        assertThatThrownBy(() -> profileService.createProfile(nameA.toLowerCase()))
                .isInstanceOf(ProfileException.class);

        profileService.selectProfile(alice.getId());
        assertThat(profileService.getActivePlayer().getId()).isEqualTo(alice.getId());

        String renamedName = "Alice2_" + UUID.randomUUID().toString().substring(0, 4);
        Player renamed = profileService.renameProfile(alice.getId(), renamedName);
        assertThat(renamed.getName()).isEqualTo(renamedName);

        profileService.deleteProfile(alice.getId());
        assertThat(profileService.getAllProfiles())
                .noneMatch(p -> p.getId().equals(alice.getId()));
    }

    @Test
    void shouldPersistScoresStatsAchievementsAndIsolatePlayers() {
        Player p1 = profileService.createProfile("StatP1_" + UUID.randomUUID().toString().substring(0, 4));
        Player p2 = profileService.createProfile("StatP2_" + UUID.randomUUID().toString().substring(0, 4));

        String sessionId = "sess-" + UUID.randomUUID();
        GameOutcomeReport snakeReport = new GameOutcomeReport(
                sessionId,
                "snake",
                GameMode.SINGLE_PLAYER,
                160,
                45L,
                GameOutcomeReport.Outcome.COMPLETED,
                Map.of("snakeLength", 21, "foodEaten", 16)
        );

        List<AchievementNotification> unlocked = scoreService.recordGameOutcome(p1.getId(), snakeReport);
        assertThat(unlocked)
                .extracting(AchievementNotification::code)
                .contains("GEN_FIRST_GAME", "SNAKE_FIRST_BITE", "SNAKE_LENGTH_20", "SNAKE_SCORE_150");

        // Duplicate session submission must be ignored
        List<AchievementNotification> duplicate = scoreService.recordGameOutcome(p1.getId(), snakeReport);
        assertThat(duplicate).isEmpty();

        PlayerStatistics p1Stats = scoreService.getStatistics(p1.getId());
        assertThat(p1Stats.getTotalGamesPlayed()).isEqualTo(1);
        assertThat(p1Stats.getSnakeHighScore()).isEqualTo(160);
        assertThat(p1Stats.getSnakeLongestLength()).isEqualTo(21);

        // Player 2 remains isolated
        PlayerStatistics p2Stats = scoreService.getStatistics(p2.getId());
        assertThat(p2Stats.getTotalGamesPlayed()).isZero();
        List<PlayerAchievement> p2Ach = achievementService.getPlayerAchievements(p2);
        assertThat(p2Ach).noneMatch(PlayerAchievement::isUnlocked);
        assertThat(p2Ach).anyMatch(pa -> "pac-man".equals(pa.getAchievement().getGameId()));
        assertThat(p2Ach).noneMatch(pa -> "roguelike-arena".equals(pa.getAchievement().getGameId()));
    }

    @Test
    void shouldRankLeaderboardsWithTiesAndPersistSettings() {
        Player p1 = profileService.createProfile("Lb1_" + UUID.randomUUID().toString().substring(0, 4));
        Player p2 = profileService.createProfile("Lb2_" + UUID.randomUUID().toString().substring(0, 4));

        scoreService.recordGameOutcome(p1.getId(), new GameOutcomeReport(
                "lb-" + UUID.randomUUID(), "tetris", GameMode.SINGLE_PLAYER,
                900, 120L, GameOutcomeReport.Outcome.COMPLETED,
                Map.of("linesCleared", 12, "level", 2)
        ));
        scoreService.recordGameOutcome(p2.getId(), new GameOutcomeReport(
                "lb-" + UUID.randomUUID(), "tetris", GameMode.SINGLE_PLAYER,
                900, 110L, GameOutcomeReport.Outcome.COMPLETED,
                Map.of("linesCleared", 10, "level", 2)
        ));

        var tetrisBoard = leaderboardService.getGameLeaderboard("tetris");
        assertThat(tetrisBoard).hasSizeGreaterThanOrEqualTo(2);
        assertThat(tetrisBoard.get(0).score()).isGreaterThanOrEqualTo(tetrisBoard.get(1).score());

        settingsService.updateTheme(p1.getId(), "Cyber Cyan");
        settingsService.updateAnimations(p1.getId(), false);
        settingsService.updateSound(p1.getId(), false);

        PlayerSettings loaded = settingsService.getOrCreateSettings(p1.getId());
        assertThat(loaded.getThemeName()).isEqualTo("Cyber Cyan");
        assertThat(loaded.isAnimationsEnabled()).isFalse();
        assertThat(loaded.isSoundEnabled()).isFalse();
    }

    @Test
    void shouldSaveLoadValidateVersionAndHandleCorruptedSaveData() {
        Player p = profileService.createProfile("SaveP_" + UUID.randomUUID().toString().substring(0, 4));
        saveService.saveGame(p.getId(), "tetris", 1, new SampleSaveState(4, 1200));

        Optional<SampleSaveState> loaded = saveService.loadGame(p.getId(), "tetris", 1, SampleSaveState.class);
        assertThat(loaded).isPresent().contains(new SampleSaveState(4, 1200));

        // Incompatible version rejected
        assertThatThrownBy(() -> saveService.loadGame(p.getId(), "tetris", 2, SampleSaveState.class))
                .isInstanceOf(GameSaveException.class)
                .hasMessageContaining("Incompatible save version");

        // Corrupted JSON rejected
        GameSave raw = saveRepository.findByPlayerIdAndGameId(p.getId(), "tetris").orElseThrow();
        raw.updateState(1, "{not-valid-json");
        saveRepository.save(raw);

        assertThatThrownBy(() -> saveService.loadGame(p.getId(), "tetris", 1, SampleSaveState.class))
                .isInstanceOf(GameSaveException.class)
                .hasMessageContaining("Corrupted save data");
    }

    @Test
    void shouldReportAndPersistGameResultThroughGameManager() {
        Player p = profileService.createProfile("GmP_" + UUID.randomUUID().toString().substring(0, 4));
        GameRenderer mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(90);
        Mockito.when(mockRenderer.getHeight()).thenReturn(30);

        Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.DOWN),
                GameInput.of(GameInput.Key.ESCAPE)
        ));

        gameManager.runInteractiveSession(
                SnakeGame.GAME_ID,
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                () -> Optional.ofNullable(inputs.poll()),
                "Neon Arcade",
                report -> scoreService.recordGameOutcome(p.getId(), report)
        );

        PlayerStatistics stats = scoreService.getStatistics(p.getId());
        assertThat(stats.getTotalGamesPlayed()).isEqualTo(1);
        assertThat(scoreService.getRecentHistory(p.getId())).hasSize(1);
    }
}
