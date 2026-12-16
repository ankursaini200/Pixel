package com.pixel.games;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.engine.GameRenderer;
import com.pixel.games.spaceinvaders.SpaceInvadersGame;
import com.pixel.launcher.LauncherAction;
import com.pixel.launcher.LauncherController;
import com.pixel.launcher.LauncherState;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class Phase4IntegrationTest {

    @Autowired
    private GameRegistry gameRegistry;

    @Autowired
    private GameCatalog gameCatalog;

    @Autowired
    private GameManager gameManager;

    @Autowired
    private LauncherController launcherController;

    @Test
    void shouldRegisterSpaceInvadersAndKeepRemainingThreeGamesComingSoon() {
        assertThat(gameRegistry.isAvailable(SpaceInvadersGame.GAME_ID)).isTrue();
        assertThat(gameCatalog.getImplementedGamesCount()).isEqualTo(3);

        assertThat(gameCatalog.findById("space-invaders")).get().extracting(GameEntry::isAvailable).isEqualTo(true);
        assertThat(gameCatalog.findById("dungeon-crawler")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
        assertThat(gameCatalog.findById("minesweeper")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
        assertThat(gameCatalog.findById("blackjack")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
    }

    @Test
    void shouldLaunchSpaceInvadersDirectlyFromLauncher() {
        LauncherState state = launcherController.createInitialState();
        launcherController.handleAction(state, LauncherAction.JUMP_2);

        // Index 2 = Space Invaders
        state.setSelectedGameIndex(2);
        launcherController.handleAction(state, LauncherAction.SELECT);

        assertThat(state.hasModeSelection()).isFalse();
        assertThat(state.getPendingLaunchRequest()).isNotNull();
        assertThat(state.getPendingLaunchRequest().gameId()).isEqualTo(SpaceInvadersGame.GAME_ID);
        assertThat(state.getPendingLaunchRequest().mode()).isEqualTo(GameMode.SINGLE_PLAYER);
    }

    @Test
    void shouldRunPauseResumeAndShutdownSpaceInvadersViaGameManager() {
        GameRenderer mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(80);
        Mockito.when(mockRenderer.getHeight()).thenReturn(28);

        Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.ENTER),
                GameInput.of(GameInput.Key.RIGHT),
                GameInput.of(GameInput.Key.SPACE),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.ESCAPE)
        ));

        gameManager.runInteractiveSession(
                SpaceInvadersGame.GAME_ID,
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                () -> Optional.ofNullable(inputs.poll()),
                "Neon Arcade"
        );
    }
}
