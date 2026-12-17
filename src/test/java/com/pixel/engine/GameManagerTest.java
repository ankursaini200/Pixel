package com.pixel.engine;

import com.pixel.games.TestLifecycleGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameManagerTest {

    private TestLifecycleGame testGame;
    private GameRegistry registry;
    private GameManager gameManager;
    private GameRenderer mockRenderer;

    @BeforeEach
    void setUp() {
        testGame = new TestLifecycleGame();
        registry = new GameRegistry(List.of(testGame));
        gameManager = new GameManager(registry);
        mockRenderer = Mockito.mock(GameRenderer.class);
        Mockito.when(mockRenderer.getWidth()).thenReturn(80);
        Mockito.when(mockRenderer.getHeight()).thenReturn(24);
    }

    @Test
    void shouldCreateAndManageFullSessionLifecycle() {
        GameSession session = gameManager.createAndStartSession(
                TestLifecycleGame.GAME_ID,
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                "Neon Arcade"
        );

        assertThat(session.getState()).isEqualTo(GameState.RUNNING);
        assertThat(session.getMode()).isEqualTo(GameMode.SINGLE_PLAYER);

        gameManager.pauseSession(session);
        assertThat(session.getState()).isEqualTo(GameState.PAUSED);
        assertThat(testGame.isPaused()).isTrue();

        gameManager.resumeSession(session);
        assertThat(session.getState()).isEqualTo(GameState.RUNNING);
        assertThat(testGame.isPaused()).isFalse();

        gameManager.finishSession(session);
        assertThat(session.getState()).isEqualTo(GameState.FINISHED);

        gameManager.restartSession(session);
        assertThat(session.getState()).isEqualTo(GameState.RUNNING);
        assertThat(testGame.isFinished()).isFalse();

        gameManager.shutdownSession(session);
        assertThat(session.getState()).isEqualTo(GameState.SHUTDOWN);
        assertThat(testGame.isShutdownCalled()).isTrue();
    }

    @Test
    void shouldRejectUnsupportedModeAndUnknownGame() {
        assertThatThrownBy(() -> gameManager.createAndStartSession(
                TestLifecycleGame.GAME_ID,
                GameMode.HUMAN_VS_COMPUTER,
                mockRenderer,
                "Neon Arcade"
        ))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("does not support mode");

        assertThatThrownBy(() -> gameManager.createAndStartSession(
                "missing-game",
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                "Neon Arcade"
        ))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void shouldRunAndTerminateRealTimeGameLoopCleanly() {
        Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.W),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.P),
                GameInput.of(GameInput.Key.ESCAPE)
        ));

        gameManager.runInteractiveSession(
                TestLifecycleGame.GAME_ID,
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                () -> Optional.ofNullable(inputs.poll()),
                "Neon Arcade"
        );

        assertThat(testGame.isShutdownCalled()).isTrue();
    }

    @Test
    void shouldSupportTurnBasedGameLoopWithoutBusyUpdates() {
        AtomicInteger updateCount = new AtomicInteger(0);
        ArcadeGame turnBasedGame = new ArcadeGame() {
            @Override public String getId() { return "turn-test"; }
            @Override public String getName() { return "Turn Test"; }
            @Override public String getCategory() { return "Strategy"; }
            @Override public String getDescription() { return "Turn-based test"; }
            @Override public Set<GameMode> getSupportedModes() { return Set.of(GameMode.HUMAN_VS_HUMAN); }
            @Override public GameLoopMode getLoopMode() { return GameLoopMode.TURN_BASED; }
            @Override public int getTickIntervalMs() { return 20; }
            @Override public void initialize(GameContext context) {}
            @Override public void update() { updateCount.incrementAndGet(); }
            @Override public void render(GameRenderer renderer) {}
            @Override public void handleInput(GameInput input) {}
            @Override public void pause() {}
            @Override public void resume() {}
            @Override public void shutdown() {}
        };
        registry.register(turnBasedGame);

        Queue<GameInput> inputs = new ConcurrentLinkedQueue<>(List.of(
                GameInput.of(GameInput.Key.ENTER),
                GameInput.of(GameInput.Key.Q)
        ));

        gameManager.runInteractiveSession(
                "turn-test",
                GameMode.HUMAN_VS_HUMAN,
                mockRenderer,
                () -> Optional.ofNullable(inputs.poll()),
                "Neon Arcade"
        );

        assertThat(updateCount.get()).isEqualTo(1);
    }

    @Test
    void shouldRenderInitialFrameImmediatelyForRealTimeGameWithLongTickInterval() {
        AtomicInteger renderCount = new AtomicInteger(0);
        java.util.concurrent.atomic.AtomicBoolean rendered = new java.util.concurrent.atomic.AtomicBoolean(false);
        ArcadeGame slowRealTimeGame = new ArcadeGame() {
            @Override public String getId() { return "slow-rt"; }
            @Override public String getName() { return "Slow RT"; }
            @Override public String getCategory() { return "Test"; }
            @Override public String getDescription() { return "Tests initial frame"; }
            @Override public Set<GameMode> getSupportedModes() { return Set.of(GameMode.SINGLE_PLAYER); }
            @Override public GameLoopMode getLoopMode() { return GameLoopMode.REAL_TIME; }
            @Override public int getTickIntervalMs() { return 5000; }
            @Override public void initialize(GameContext context) {}
            @Override public void update() {}
            @Override public void render(GameRenderer renderer) {
                renderCount.incrementAndGet();
                rendered.set(true);
            }
            @Override public void handleInput(GameInput input) {}
            @Override public void pause() {}
            @Override public void resume() {}
            @Override public void shutdown() {}
        };
        registry.register(slowRealTimeGame);

        gameManager.runInteractiveSession(
                "slow-rt",
                GameMode.SINGLE_PLAYER,
                mockRenderer,
                () -> rendered.get() ? Optional.of(GameInput.of(GameInput.Key.ESCAPE)) : Optional.empty(),
                "Neon Arcade"
        );

        assertThat(renderCount.get()).isGreaterThanOrEqualTo(1);
    }
}
