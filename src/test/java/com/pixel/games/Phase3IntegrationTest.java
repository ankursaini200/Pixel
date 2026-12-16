package com.pixel.games;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.engine.GameRenderer;
import com.pixel.games.snake.SnakeGame;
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
class Phase3IntegrationTest {

    @Autowired
    private GameRegistry gameRegistry;

    @Autowired
    private GameCatalog gameCatalog;

    @Autowired
    private GameManager gameManager;

    @Autowired
    private LauncherController launcherController;

    @Test
    void shouldRegisterSnakeAndTicTacToeAndKeepOthersComingSoon() {
        assertThat(gameRegistry.isAvailable(SnakeGame.GAME_ID)).isTrue();
        assertThat(gameRegistry.isAvailable(TicTacToeGame.GAME_ID)).isTrue();

        List<GameEntry> allGames = gameCatalog.getAllGames();
        assertThat(allGames).hasSize(6);
        assertThat(gameCatalog.getImplementedGamesCount()).isEqualTo(3);

        assertThat(gameCatalog.findById("snake")).get().extracting(GameEntry::isAvailable).isEqualTo(true);
        assertThat(gameCatalog.findById("tic-tac-toe")).get().extracting(GameEntry::isAvailable).isEqualTo(true);
        assertThat(gameCatalog.findById("space-invaders")).get().extracting(GameEntry::isAvailable).isEqualTo(true);
        assertThat(gameCatalog.findById("dungeon-crawler")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
        assertThat(gameCatalog.findById("minesweeper")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
        assertThat(gameCatalog.findById("blackjack")).get().extracting(GameEntry::isAvailable).isEqualTo(false);
    }

    @Test
    void shouldLaunchSnakeDirectlyAndShowModeSelectionForTicTacToe() {
        LauncherState state = launcherController.createInitialState();
        launcherController.handleAction(state, LauncherAction.JUMP_2);

        // Index 0 = Snake (single-player only -> launches directly)
        state.setSelectedGameIndex(0);
        launcherController.handleAction(state, LauncherAction.SELECT);
        assertThat(state.hasModeSelection()).isFalse();
        assertThat(state.getPendingLaunchRequest()).isNotNull();
        assertThat(state.getPendingLaunchRequest().gameId()).isEqualTo(SnakeGame.GAME_ID);
        assertThat(state.getPendingLaunchRequest().mode()).isEqualTo(GameMode.SINGLE_PLAYER);

        state.setPendingLaunchRequest(null);

        // Index 1 = Tic-Tac-Toe (2 modes -> opens mode selection)
        state.setSelectedGameIndex(1);
        launcherController.handleAction(state, LauncherAction.SELECT);
        assertThat(state.hasModeSelection()).isTrue();
        assertThat(state.getModeSelectionOptions()).containsExactlyInAnyOrder(
                GameMode.HUMAN_VS_HUMAN,
                GameMode.HUMAN_VS_COMPUTER
        );
    }

    @Test
    void shouldRunAndShutdownSnakeAndTicTacToeThroughGameManager() {
        GameRenderer mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(90);
        Mockito.when(mockRenderer.getHeight()).thenReturn(30);

        Queue<GameInput> snakeInputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.DOWN),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.ESCAPE)
        ));
        gameManager.runInteractiveSession(
                SnakeGame.GAME_ID,
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                () -> Optional.ofNullable(snakeInputs.poll()),
                "Neon Arcade"
        );

        Queue<GameInput> tttInputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.ENTER), // Confirm default MEDIUM difficulty
                GameInput.of(GameInput.Key.ENTER), // Play center cell
                GameInput.of(GameInput.Key.Q)      // Return to launcher
        ));
        gameManager.runInteractiveSession(
                TicTacToeGame.GAME_ID,
                GameMode.HUMAN_VS_COMPUTER,
                mockRenderer,
                () -> Optional.ofNullable(tttInputs.poll()),
                "Neon Arcade"
        );
    }
}
