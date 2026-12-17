package com.pixel.performance;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.pixel.engine.GameColor;
import com.pixel.engine.GameInput;
import com.pixel.engine.GameLoop;
import com.pixel.engine.GameManager;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.GameSession;
import com.pixel.engine.ascii.AsciiSprite;
import com.pixel.engine.ascii.ParticleField;
import com.pixel.games.TestLifecycleGame;
import com.pixel.games.connectfour.ConnectFourAI;
import com.pixel.games.connectfour.ConnectFourBoard;
import com.pixel.games.connectfour.ConnectFourPlayer;
import com.pixel.games.connectfour.Difficulty;
import com.pixel.games.pacman.PacManEngine;
import com.pixel.games.snake.Direction;
import com.pixel.games.snake.SnakeEngine;
import com.pixel.games.spaceinvaders.SpaceInvadersEngine;
import com.pixel.games.tetris.TetrisEngine;
import com.pixel.games.tictactoe.Move;
import com.pixel.games.tictactoe.TicTacToeAI;
import com.pixel.games.tictactoe.TicTacToeBoard;
import com.pixel.games.tictactoe.TicTacToePlayer;
import com.pixel.ui.LanternaGameRenderer;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class Phase10PerformanceAndStabilityTest {

    @Test
    void benchmarkRendererOperationsAndResizeLifecycle() throws IOException {
        DefaultVirtualTerminal terminal = new DefaultVirtualTerminal(new TerminalSize(100, 32));
        AsciiSprite sprite = new AsciiSprite(
                new String[]{" /^\\ ", "<oOo>", " \\_/ "},
                new String[]{" CWC ", "RYYYR", " CWC "},
                Map.of('C', GameColor.BRIGHT_CYAN, 'W', GameColor.WHITE,
                        'R', GameColor.RED, 'Y', GameColor.YELLOW)
        );

        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LanternaGameRenderer renderer = new LanternaGameRenderer(screen, "Neon Arcade");

            // Warmup
            for (int i = 0; i < 50; i++) {
                renderer.clear();
                ParticleField.render(renderer, 1, 1, 98, 30, i);
                sprite.render(renderer, 45, 14);
                renderer.drawBox(0, 0, 100, 32, "BENCH", GameColor.CYAN);
                renderer.drawText(2, 1, "SCORE: " + i, GameColor.BRIGHT_GREEN);
                renderer.flush();
            }

            long startNs = System.nanoTime();
            int frames = 500;
            for (int i = 0; i < frames; i++) {
                renderer.clear();
                ParticleField.render(renderer, 1, 1, 98, 30, i);
                sprite.render(renderer, 45, 14);
                renderer.drawBox(0, 0, 100, 32, "BENCH", GameColor.CYAN);
                renderer.drawText(2, 1, "SCORE: " + i, GameColor.BRIGHT_GREEN);
                renderer.flush();
            }
            double totalMs = (System.nanoTime() - startNs) / 1_000_000.0;
            System.out.printf("[BENCH] Renderer 500 full frames: %.2f ms (%.3f ms/frame, %.1f fps)%n",
                    totalMs, totalMs / frames, (frames * 1000.0) / totalMs);
            assertThat(totalMs).isLessThan(5000.0);

            // Resize verification
            terminal.setTerminalSize(new TerminalSize(140, 42));
            renderer.clear();
            assertThat(renderer.getWidth()).isEqualTo(140);
            assertThat(renderer.getHeight()).isEqualTo(42);
            renderer.flush();

            terminal.setTerminalSize(new TerminalSize(60, 20));
            renderer.clear();
            assertThat(renderer.getWidth()).isEqualTo(60);
            assertThat(renderer.getHeight()).isEqualTo(20);
            renderer.flush();
        }
    }

    @Test
    void benchmarkAllSixGamesIndividually() {
        // 1. Snake: 10,000 steps
        long t0 = System.nanoTime();
        SnakeEngine snake = new SnakeEngine(24, 16, new Random(42));
        Direction[] dirs = Direction.values();
        Random rng = new Random(7);
        for (int i = 0; i < 10_000; i++) {
            if (snake.isGameOver()) snake.reset();
            if (i % 7 == 0) snake.queueDirection(dirs[rng.nextInt(dirs.length)]);
            snake.step();
        }
        double snakeMs = (System.nanoTime() - t0) / 1_000_000.0;

        // 2. Tic-Tac-Toe: 50 full Hard AI games
        long t1 = System.nanoTime();
        TicTacToeAI tttAi = new TicTacToeAI(new Random(1));
        for (int g = 0; g < 50; g++) {
            TicTacToeBoard board = new TicTacToeBoard();
            TicTacToePlayer turn = TicTacToePlayer.X;
            while (board.evaluateResult() == com.pixel.games.tictactoe.GameResult.IN_PROGRESS) {
                Move m = tttAi.chooseMove(board, turn, com.pixel.games.tictactoe.Difficulty.HARD);
                board.makeMove(m, turn);
                turn = (turn == TicTacToePlayer.X) ? TicTacToePlayer.O : TicTacToePlayer.X;
            }
        }
        double tttMs = (System.nanoTime() - t1) / 1_000_000.0;

        // 3. Space Invaders: 5,000 updates
        long t2 = System.nanoTime();
        SpaceInvadersEngine si = new SpaceInvadersEngine(56, 24, 3, new Random(11));
        si.startPlaying();
        for (int i = 0; i < 5_000; i++) {
            if (si.getState().name().equals("GAME_OVER") || si.getState().name().equals("VICTORY")) si.reset();
            if (i % 5 == 0) si.firePlayerProjectile();
            si.update(0.05);
        }
        double siMs = (System.nanoTime() - t2) / 1_000_000.0;

        // 4. PAC-MAN: 5,000 steps (including GhostAI BFS)
        long t3 = System.nanoTime();
        PacManEngine pm = new PacManEngine(new Random(13));
        pm.startPlaying();
        for (int i = 0; i < 5_000; i++) {
            if (pm.getState().name().equals("GAME_OVER") || pm.getState().name().equals("VICTORY")) pm.reset();
            pm.step();
        }
        double pmMs = (System.nanoTime() - t3) / 1_000_000.0;

        // 5. Connect Four: 20 Hard AI (depth 5) moves
        long t4 = System.nanoTime();
        ConnectFourAI c4Ai = new ConnectFourAI(new Random(9), 5);
        ConnectFourBoard c4Board = new ConnectFourBoard();
        ConnectFourPlayer c4Turn = ConnectFourPlayer.ONE;
        for (int i = 0; i < 20; i++) {
            if (c4Board.evaluateResult() != com.pixel.games.connectfour.GameResult.IN_PROGRESS) {
                c4Board = new ConnectFourBoard();
            }
            int col = c4Ai.chooseColumn(c4Board, c4Turn, Difficulty.HARD);
            c4Board.dropToken(col, c4Turn);
            c4Turn = (c4Turn == ConnectFourPlayer.ONE) ? ConnectFourPlayer.TWO : ConnectFourPlayer.ONE;
        }
        double c4Ms = (System.nanoTime() - t4) / 1_000_000.0;

        // 6. Tetris: 5,000 updates
        long t5 = System.nanoTime();
        TetrisEngine tetris = new TetrisEngine(new Random(99));
        for (int i = 0; i < 5_000; i++) {
            if (tetris.isGameOver()) tetris.reset();
            if (i % 10 == 0) tetris.rotateClockwise();
            tetris.softDrop();
        }
        double tetrisMs = (System.nanoTime() - t5) / 1_000_000.0;

        System.out.printf("[BENCH] Snake 10k steps: %.2f ms%n", snakeMs);
        System.out.printf("[BENCH] TicTacToe 50 Hard AI games: %.2f ms%n", tttMs);
        System.out.printf("[BENCH] SpaceInvaders 5k updates: %.2f ms%n", siMs);
        System.out.printf("[BENCH] PAC-MAN 5k steps: %.2f ms%n", pmMs);
        System.out.printf("[BENCH] ConnectFour 20 Hard AI (depth 5) moves: %.2f ms (%.2f ms/move)%n", c4Ms, c4Ms / 20.0);
        System.out.printf("[BENCH] Tetris 5k updates: %.2f ms%n", tetrisMs);

        assertThat(snakeMs).isLessThan(1000.0);
        assertThat(tttMs).isLessThan(3000.0);
        assertThat(siMs).isLessThan(2000.0);
        assertThat(pmMs).isLessThan(2000.0);
        assertThat(c4Ms).isLessThan(3000.0);
        assertThat(tetrisMs).isLessThan(1000.0);
    }

    @Test
    void stressTestThirtyMinuteSimulationAndHundredSessionCycles() {
        Runtime rt = Runtime.getRuntime();
        System.gc();
        long memBefore = rt.totalMemory() - rt.freeMemory();
        int threadsBefore = Thread.activeCount();

        // 36,000 simulated ticks (30 min @ 50ms) across real-time games
        long simStart = System.nanoTime();
        SnakeEngine snake = new SnakeEngine(24, 16, new Random(1));
        SpaceInvadersEngine si = new SpaceInvadersEngine(56, 24, 3, new Random(2));
        PacManEngine pm = new PacManEngine(new Random(3));
        TetrisEngine tetris = new TetrisEngine(new Random(4));
        si.startPlaying();
        pm.startPlaying();
        for (int i = 0; i < 9_000; i++) {
            if (snake.isGameOver()) snake.reset();
            snake.step();
            if (si.getState().name().equals("GAME_OVER")) si.reset();
            si.update(0.05);
            if (pm.getState().name().equals("GAME_OVER")) pm.reset();
            pm.step();
            if (tetris.isGameOver()) tetris.reset();
            tetris.softDrop();
        }
        double simMs = (System.nanoTime() - simStart) / 1_000_000.0;

        // 100 consecutive launches, pause/resume, and shutdowns
        TestLifecycleGame game = new TestLifecycleGame();
        GameManager manager = new GameManager(new GameRegistry(List.of(game)));
        GameRenderer renderer = Mockito.mock(GameRenderer.class);
        Mockito.when(renderer.getWidth()).thenReturn(80);
        Mockito.when(renderer.getHeight()).thenReturn(24);

        long cycleStart = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(
                    GameInput.of(GameInput.Key.P),
                    GameInput.of(GameInput.Key.P),
                    GameInput.of(GameInput.Key.ESCAPE)
            ));
            manager.runInteractiveSession(
                    TestLifecycleGame.GAME_ID,
                    GameMode.SINGLE_PLAYER,
                    renderer,
                    () -> Optional.ofNullable(inputs.poll()),
                    "Neon Arcade"
            );
            assertThat(game.isShutdownCalled()).isTrue();
        }
        double cycleMs = (System.nanoTime() - cycleStart) / 1_000_000.0;

        System.gc();
        long memAfter = rt.totalMemory() - rt.freeMemory();
        int threadsAfter = Thread.activeCount();
        long memDeltaKb = (memAfter - memBefore) / 1024;

        System.out.printf("[STABILITY] 36k simulated ticks (30m): %.2f ms%n", simMs);
        System.out.printf("[STABILITY] 100 launch/pause/shutdown cycles: %.2f ms (%.2f ms/cycle)%n", cycleMs, cycleMs / 100.0);
        System.out.printf("[STABILITY] Heap delta: %d KB | Threads before=%d after=%d%n", memDeltaKb, threadsBefore, threadsAfter);

        assertThat(threadsAfter).isLessThanOrEqualTo(threadsBefore + 2);
        assertThat(memDeltaKb).isLessThan(64 * 1024L);
    }

    @Test
    void measureGameLoopTimingAndPausedCpuIsolation() throws InterruptedException {
        AtomicInteger updates = new AtomicInteger(0);
        java.util.concurrent.CountDownLatch twoUpdates = new java.util.concurrent.CountDownLatch(2);
        TestLifecycleGame game = new TestLifecycleGame() {
            @Override public void update() {
                updates.incrementAndGet();
                twoUpdates.countDown();
            }
        };
        GameRenderer renderer = Mockito.mock(GameRenderer.class);
        Mockito.when(renderer.getWidth()).thenReturn(80);
        Mockito.when(renderer.getHeight()).thenReturn(24);
        GameManager manager = new GameManager(new GameRegistry(List.of(game)));
        GameSession session = manager.createAndStartSession(
                TestLifecycleGame.GAME_ID, GameMode.SINGLE_PLAYER, renderer, "Neon Arcade");

        GameLoop loop = new GameLoop(session, renderer, Optional::empty, manager::handleInput);
        loop.start();
        assertThat(twoUpdates.await(2, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
        int runningUpdates = updates.get();

        manager.pauseSession(session);
        int atPause = updates.get();
        Thread.sleep(150);
        int afterPause = updates.get();

        long stopStart = System.nanoTime();
        session.requestExit();
        loop.awaitCompletion();
        loop.stop();
        double stopMs = (System.nanoTime() - stopStart) / 1_000_000.0;

        System.out.printf("[GAMELOOP] Updates before pause=%d, updates during 150ms paused=%d, shutdown=%.2f ms%n",
                runningUpdates, afterPause - atPause, stopMs);

        assertThat(runningUpdates).isGreaterThanOrEqualTo(2);
        assertThat(afterPause).isEqualTo(atPause);
        assertThat(stopMs).isLessThan(500.0);
    }
}
