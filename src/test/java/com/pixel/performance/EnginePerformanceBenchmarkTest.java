package com.pixel.performance;

import com.pixel.engine.GameInput;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.engine.GameRenderer;
import com.pixel.games.TestLifecycleGame;
import com.pixel.games.connectfour.ConnectFourBoard;
import com.pixel.games.connectfour.ConnectFourPlayer;
import com.pixel.games.pacman.PacManEngine;
import com.pixel.games.snake.SnakeEngine;
import com.pixel.games.spaceinvaders.SpaceInvadersEngine;
import com.pixel.games.tetris.TetrisEngine;
import com.pixel.games.tictactoe.Move;
import com.pixel.games.tictactoe.TicTacToeBoard;
import com.pixel.games.tictactoe.TicTacToePlayer;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;

class EnginePerformanceBenchmarkTest {

    @Test
    void shouldExecuteThousandEngineTicksWithinBudget() {
        long startNs = System.nanoTime();

        SnakeEngine snake = new SnakeEngine(20, 12, new Random(1));
        for (int i = 0; i < 1000; i++) {
            if (snake.isGameOver()) snake.reset();
            snake.step();
        }

        SpaceInvadersEngine si = new SpaceInvadersEngine(50, 22, 2, new Random(1));
        si.startPlaying();
        for (int i = 0; i < 500; i++) {
            if (si.getState().name().equals("GAME_OVER")) si.reset();
            si.update(0.05);
        }

        PacManEngine pm = new PacManEngine(new Random(1));
        pm.startPlaying();
        for (int i = 0; i < 500; i++) {
            if (pm.getState().name().equals("GAME_OVER")) pm.reset();
            pm.step();
        }

        TetrisEngine tetris = new TetrisEngine(new Random(1));
        for (int i = 0; i < 500; i++) {
            if (tetris.isGameOver()) tetris.reset();
            tetris.softDrop();
        }

        TicTacToeBoard ttt = new TicTacToeBoard();
        ttt.makeMove(new Move(0, 0), TicTacToePlayer.X);
        ConnectFourBoard c4 = new ConnectFourBoard();
        c4.dropToken(3, ConnectFourPlayer.ONE);

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        assertThat(elapsedMs).isLessThan(3000L);
    }

    @Test
    void shouldNotLeakThreadsAcrossTwentySequentialGameSessions() {
        TestLifecycleGame game = new TestLifecycleGame();
        GameManager manager = new GameManager(new GameRegistry(List.of(game)));
        GameRenderer renderer = Mockito.mock(GameRenderer.class);
        Mockito.when(renderer.getWidth()).thenReturn(80);
        Mockito.when(renderer.getHeight()).thenReturn(24);

        int baselineThreads = Thread.activeCount();
        for (int i = 0; i < 20; i++) {
            Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(GameInput.of(GameInput.Key.ESCAPE)));
            manager.runInteractiveSession(
                    TestLifecycleGame.GAME_ID,
                    GameMode.SINGLE_PLAYER,
                    renderer,
                    () -> Optional.ofNullable(inputs.poll()),
                    "Neon Arcade"
            );
            assertThat(game.isShutdownCalled()).isTrue();
        }
        assertThat(Thread.activeCount()).isLessThanOrEqualTo(baselineThreads + 2);
    }
}
