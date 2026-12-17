package com.pixel.games;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;
import com.pixel.games.connectfour.ConnectFourGame;
import com.pixel.games.roguelikearena.RoguelikeArenaGame;
import com.pixel.games.snake.SnakeGame;
import com.pixel.games.spaceinvaders.SpaceInvadersGame;
import com.pixel.games.tetris.TetrisGame;
import com.pixel.games.tictactoe.TicTacToeGame;
import com.pixel.launcher.LauncherController;
import com.pixel.launcher.LauncherState;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerAchievement;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.service.AchievementService;
import com.pixel.persistence.service.LeaderboardService;
import com.pixel.persistence.service.PlayerProfileService;
import com.pixel.persistence.service.ScorePersistenceService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class Phase8ComprehensiveTest {

    @Autowired private PlayerProfileService profileService;
    @Autowired private ScorePersistenceService scoreService;
    @Autowired private AchievementService achievementService;
    @Autowired private LeaderboardService leaderboardService;
    @Autowired private GameManager gameManager;
    @Autowired private LauncherController launcherController;

    @Test
    void shouldCompleteFullUserJourneyAcrossAllSixGamesAndPersistState() {
        String name = "ReleasePlayer_" + UUID.randomUUID().toString().substring(0, 4);
        Player player = profileService.createProfile(name);
        profileService.selectProfile(player.getId());

        LauncherState state = launcherController.createInitialState();
        assertThat(state.getActivePlayer().getId()).isEqualTo(player.getId());

        GameRenderer mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(100);
        Mockito.when(mockRenderer.getHeight()).thenReturn(32);

        // Run all 6 games through GameManager and report outcomes via LauncherController
        runQuickSession(state, mockRenderer, SnakeGame.GAME_ID, GameMode.SINGLE_PLAYER,
                List.of(GameInput.of(GameInput.Key.DOWN), GameInput.of(GameInput.Key.ESCAPE)));
        runQuickSession(state, mockRenderer, TicTacToeGame.GAME_ID, GameMode.HUMAN_VS_HUMAN,
                List.of(GameInput.of(GameInput.Key.ENTER), GameInput.of(GameInput.Key.Q)));
        runQuickSession(state, mockRenderer, SpaceInvadersGame.GAME_ID, GameMode.SINGLE_PLAYER,
                List.of(GameInput.of(GameInput.Key.ENTER), GameInput.of(GameInput.Key.SPACE), GameInput.of(GameInput.Key.ESCAPE)));
        runQuickSession(state, mockRenderer, RoguelikeArenaGame.GAME_ID, GameMode.SINGLE_PLAYER,
                List.of(GameInput.of(GameInput.Key.RIGHT), GameInput.of(GameInput.Key.ESCAPE)));
        runQuickSession(state, mockRenderer, ConnectFourGame.GAME_ID, GameMode.HUMAN_VS_HUMAN,
                List.of(GameInput.of(GameInput.Key.ENTER), GameInput.of(GameInput.Key.Q)));
        runQuickSession(state, mockRenderer, TetrisGame.GAME_ID, GameMode.SINGLE_PLAYER,
                List.of(GameInput.of(GameInput.Key.SPACE), GameInput.of(GameInput.Key.ESCAPE)));

        // Verify persistence across fresh service queries (simulating app restart)
        Player reloaded = profileService.getActivePlayer();
        assertThat(reloaded.getName()).isEqualTo(name);

        PlayerStatistics stats = scoreService.getStatistics(reloaded.getId());
        assertThat(stats.getTotalGamesPlayed()).isEqualTo(6);
        assertThat(stats.getTetrisHighScore()).isGreaterThan(0);
        assertThat(scoreService.getRecentHistory(reloaded.getId())).hasSize(6);
        assertThat(leaderboardService.getOverallTopScores()).isNotEmpty();

        List<PlayerAchievement> achievements = achievementService.getPlayerAchievements(reloaded);
        assertThat(achievements)
                .filteredOn(PlayerAchievement::isUnlocked)
                .extracting(pa -> pa.getAchievement().getCode())
                .contains("GEN_FIRST_GAME");
    }

    private void runQuickSession(
            LauncherState state,
            GameRenderer renderer,
            String gameId,
            GameMode mode,
            List<GameInput> inputList
    ) {
        Queue<GameInput> queue = new ConcurrentLinkedQueue<>(inputList);
        gameManager.runInteractiveSession(
                gameId,
                mode,
                renderer,
                () -> Optional.ofNullable(queue.poll()),
                state.getCurrentThemeName(),
                report -> launcherController.onGameCompleted(state, report)
        );
    }
}
