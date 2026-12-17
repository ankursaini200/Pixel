package com.pixel.games;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.engine.GameRenderer;
import com.pixel.games.connectfour.ConnectFourGame;
import com.pixel.games.roguelikearena.RoguelikeArenaGame;
import com.pixel.games.snake.SnakeGame;
import com.pixel.games.spaceinvaders.SpaceInvadersGame;
import com.pixel.games.tetris.TetrisGame;
import com.pixel.games.tictactoe.TicTacToeGame;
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
class Phase5IntegrationTest {

    @Autowired
    private GameRegistry gameRegistry;

    @Autowired
    private GameCatalog gameCatalog;

    @Autowired
    private GameManager gameManager;

    @Autowired
    private LauncherController launcherController;

    @Test
    void shouldRegisterAllSixPlayableGamesInCatalog() {
        assertThat(gameRegistry.isAvailable(SnakeGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(TicTacToeGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(SpaceInvadersGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(RoguelikeArenaGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(ConnectFourGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(TetrisGame.GAME_ID)).isTrue();

        assertThat(gameCatalog.getImplementedGamesCount()).isEqualTo(6);
    }

    @Test
    void shouldLaunchNewGamesWithCorrectModeBehavior() {
        LauncherState state = launcherController.createInitialState();
        launcherController.handleAction(state, LauncherAction.JUMP_2);

        List<GameEntry> games = gameCatalog.getAllGames();
        int c4Index = -1;
        int tetrisIndex = -1;
        for (int i = 0; i < games.size(); i++) {
            if (games.get(i).id().equals(ConnectFourGame.GAME_ID)) c4Index = i;
            if (games.get(i).id().equals(TetrisGame.GAME_ID)) tetrisIndex = i;
        }
        assertThat(c4Index).isGreaterThanOrEqualTo(0);
        assertThat(tetrisIndex).isGreaterThanOrEqualTo(0);

        // Tetris launches directly (SINGLE_PLAYER)
        state.setSelectedGameIndex(tetrisIndex);
        launcherController.handleAction(state, LauncherAction.SELECT);
        assertThat(state.hasModeSelection()).isFalse();
        assertThat(state.getPendingLaunchRequest().gameId()).isEqualTo(TetrisGame.GAME_ID);
        state.setPendingLaunchRequest(null);

        // Connect Four opens mode selection
        state.setSelectedGameIndex(c4Index);
        launcherController.handleAction(state, LauncherAction.SELECT);
        assertThat(state.hasModeSelection()).isTrue();
        assertThat(state.getModeSelectionOptions()).containsExactlyInAnyOrder(
                GameMode.HUMAN_VS_HUMAN,
                GameMode.HUMAN_VS_COMPUTER
        );
    }

    @Test
    void shouldRunPauseResumeAndShutdownAllThreePhase5GamesViaGameManager() {
        GameRenderer mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(90);
        Mockito.when(mockRenderer.getHeight()).thenReturn(30);

        Queue<GameInput> rogueInputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.RIGHT),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.ESCAPE)
        ));
        gameManager.runInteractiveSession(
                RoguelikeArenaGame.GAME_ID, GameMode.SINGLE_PLAYER, mockRenderer,
                () -> Optional.ofNullable(rogueInputs.poll()), "Neon Arcade"
        );

        Queue<GameInput> c4Inputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.ENTER),
                GameInput.of(GameInput.Key.ENTER),
                GameInput.of(GameInput.Key.Q)
        ));
        gameManager.runInteractiveSession(
                ConnectFourGame.GAME_ID, GameMode.HUMAN_VS_COMPUTER, mockRenderer,
                () -> Optional.ofNullable(c4Inputs.poll()), "Neon Arcade"
        );

        Queue<GameInput> tetrisInputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.LEFT),
                GameInput.of(GameInput.Key.UP),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.ESCAPE)
        ));
        gameManager.runInteractiveSession(
                TetrisGame.GAME_ID, GameMode.SINGLE_PLAYER, mockRenderer,
                () -> Optional.ofNullable(tetrisInputs.poll()), "Neon Arcade"
        );
    }
}
