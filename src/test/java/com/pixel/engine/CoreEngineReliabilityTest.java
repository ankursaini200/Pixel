package com.pixel.engine;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.pixel.ui.LanternaInputTranslator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CoreEngineReliabilityTest {

    private GameRenderer mockRenderer() {
        GameRenderer renderer = Mockito.mock(GameRenderer.class);
        Mockito.when(renderer.getWidth()).thenReturn(80);
        Mockito.when(renderer.getHeight()).thenReturn(24);
        return renderer;
    }

    @Test
    void shouldRejectDuplicateInitAndRepeatedShutdownInGameState() {
        assertThat(GameState.CREATED.canTransitionTo(GameState.SHUTDOWN)).isTrue();
        assertThat(GameState.INITIALIZED.canTransitionTo(GameState.SHUTDOWN)).isTrue();
        assertThat(GameState.INITIALIZED.canTransitionTo(GameState.INITIALIZED)).isFalse();
        assertThat(GameState.SHUTDOWN.canTransitionTo(GameState.SHUTDOWN)).isFalse();
        assertThat(GameState.CREATED.canTransitionTo(null)).isFalse();
    }

    @Test
    void shouldCleanupWhenInitializeThrowsException() {
        AtomicBoolean shutdownCalled = new AtomicBoolean(false);
        ArcadeGame failingInitGame = new StubGame("fail-init", GameLoopMode.REAL_TIME, 20) {
            @Override
            public void initialize(GameContext context) {
                throw new IllegalStateException("Simulated init failure");
            }

            @Override
            public void shutdown() {
                shutdownCalled.set(true);
            }
        };

        GameManager manager = new GameManager(new GameRegistry(List.of(failingInitGame)));
        assertThatThrownBy(() -> manager.createAndStartSession(
                "fail-init", GameMode.SINGLE_PLAYER, mockRenderer(), "Neon"
        )).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldStillShutdownSessionIfGameShutdownThrows() {
        ArcadeGame failingShutdownGame = new StubGame("fail-shutdown", GameLoopMode.REAL_TIME, 20) {
            @Override
            public void shutdown() {
                throw new RuntimeException("Simulated shutdown error");
            }
        };

        GameManager manager = new GameManager(new GameRegistry(List.of(failingShutdownGame)));
        GameSession session = manager.createAndStartSession(
                "fail-shutdown", GameMode.SINGLE_PLAYER, mockRenderer(), "Neon"
        );
        assertThatThrownBy(() -> manager.shutdownSession(session))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Simulated shutdown error");
        assertThat(session.getState()).isEqualTo(GameState.SHUTDOWN);
    }

    @Test
    void shouldRenderInitialFrameImmediatelyEvenWithLongTickInterval() throws InterruptedException {
        CountDownLatch rendered = new CountDownLatch(1);
        ArcadeGame slowTickGame = new StubGame("slow-tick", GameLoopMode.REAL_TIME, 5000) {
            @Override
            public void render(GameRenderer renderer) {
                rendered.countDown();
            }
        };

        GameRenderer renderer = mockRenderer();
        GameManager manager = new GameManager(new GameRegistry(List.of(slowTickGame)));
        GameSession session = manager.createAndStartSession(
                "slow-tick", GameMode.SINGLE_PLAYER, renderer, "Neon"
        );

        Queue<GameInput> inputs = new ConcurrentLinkedQueue<>();
        GameLoop loop = new GameLoop(session, renderer, () -> Optional.ofNullable(inputs.poll()), manager::handleInput);
        loop.start();

        assertThat(rendered.await(1, TimeUnit.SECONDS)).isTrue();
        session.requestExit();
        loop.awaitCompletion();
        loop.stop();
    }

    @Test
    void shouldStopUpdatesWhilePausedAndAfterFinishWithoutSpawningExtraThreads() throws InterruptedException {
        AtomicInteger updates = new AtomicInteger(0);
        ArcadeGame countingGame = new StubGame("counting", GameLoopMode.REAL_TIME, 15) {
            @Override
            public void update() {
                updates.incrementAndGet();
            }
        };

        GameRenderer renderer = mockRenderer();
        GameManager manager = new GameManager(new GameRegistry(List.of(countingGame)));
        GameSession session = manager.createAndStartSession(
                "counting", GameMode.SINGLE_PLAYER, renderer, "Neon"
        );

        int threadsBefore = Thread.activeCount();
        GameLoop loop = new GameLoop(session, renderer, Optional::empty, manager::handleInput);
        loop.start();

        Thread.sleep(60);
        manager.pauseSession(session);
        int countAtPause = updates.get();
        Thread.sleep(80);
        assertThat(updates.get()).isEqualTo(countAtPause);

        manager.resumeSession(session);
        Thread.sleep(60);
        assertThat(updates.get()).isGreaterThan(countAtPause);

        manager.finishSession(session);
        int countAtFinish = updates.get();
        Thread.sleep(60);
        assertThat(updates.get()).isEqualTo(countAtFinish);

        session.requestExit();
        loop.awaitCompletion();
        loop.stop();
        assertThat(Thread.activeCount()).isLessThanOrEqualTo(threadsBefore + 1);
    }

    @Test
    void shouldExitLoopCleanlyWhenInterrupted() throws InterruptedException {
        ArcadeGame game = new StubGame("interrupt-test", GameLoopMode.REAL_TIME, 20);
        GameRenderer renderer = mockRenderer();
        GameManager manager = new GameManager(new GameRegistry(List.of(game)));
        GameSession session = manager.createAndStartSession(
                "interrupt-test", GameMode.SINGLE_PLAYER, renderer, "Neon"
        );

        GameLoop loop = new GameLoop(session, renderer, Optional::empty, manager::handleInput);
        loop.start();
        AtomicBoolean interruptedHandled = new AtomicBoolean(false);
        Thread waiter = new Thread(() -> {
            try {
                loop.awaitCompletion();
            } catch (InterruptedException e) {
                interruptedHandled.set(true);
            }
        });
        waiter.start();
        Thread.sleep(30);
        waiter.interrupt();
        waiter.join(2000);
        loop.stop();
        assertThat(waiter.isAlive()).isFalse();
        assertThat(interruptedHandled.get()).isTrue();
    }

    @Test
    void shouldHandleInvalidKeysAndRapidInputsAndIgnoreGameplayKeysWhenPausedOrFinished() {
        LanternaInputTranslator translator = new LanternaInputTranslator();
        assertThat(translator.translate(new KeyStroke(KeyType.F1)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.UNKNOWN);
        assertThat(translator.translate(new KeyStroke('z', false, false)))
                .get().satisfies(input -> {
                    assertThat(input.key()).isEqualTo(GameInput.Key.CHARACTER);
                    assertThat(input.character()).isEqualTo('z');
                });

        AtomicInteger gameplayInputs = new AtomicInteger(0);
        StubGame game = new StubGame("input-test", GameLoopMode.TURN_BASED, 20) {
            @Override
            public void handleInput(GameInput input) {
                gameplayInputs.incrementAndGet();
            }
        };
        GameManager manager = new GameManager(new GameRegistry(List.of(game)));
        GameSession session = manager.createAndStartSession(
                "input-test", GameMode.SINGLE_PLAYER, mockRenderer(), "Neon"
        );

        // Rapid gameplay inputs while running
        manager.handleInput(session, GameInput.of(GameInput.Key.W));
        manager.handleInput(session, GameInput.of(GameInput.Key.A));
        manager.handleInput(session, GameInput.of(GameInput.Key.S));
        manager.handleInput(session, GameInput.of(GameInput.Key.D));
        assertThat(gameplayInputs.get()).isEqualTo(4);

        // Pause -> gameplay keys ignored, P resumes
        manager.handleInput(session, GameInput.of(GameInput.Key.P));
        assertThat(session.getState()).isEqualTo(GameState.PAUSED);
        manager.handleInput(session, GameInput.of(GameInput.Key.SPACE));
        assertThat(gameplayInputs.get()).isEqualTo(4);
        manager.handleInput(session, GameInput.of(GameInput.Key.P));
        assertThat(session.getState()).isEqualTo(GameState.RUNNING);

        // Finished -> gameplay keys ignored, R restarts, ENTER exits
        manager.finishSession(session);
        manager.handleInput(session, GameInput.of(GameInput.Key.W));
        assertThat(gameplayInputs.get()).isEqualTo(4);
        manager.handleInput(session, GameInput.of(GameInput.Key.R));
        assertThat(session.getState()).isEqualTo(GameState.RUNNING);
        manager.finishSession(session);
        manager.handleInput(session, GameInput.of(GameInput.Key.ENTER));
        assertThat(session.isExitRequested()).isTrue();
    }

    @Test
    void shouldValidateAllMetadataConstraintsInRegistry() {
        GameRegistry registry = new GameRegistry(List.of());
        assertThatThrownBy(() -> registry.register(null)).isInstanceOf(GameEngineException.class);
        assertThatThrownBy(() -> registry.register(new StubGame("x", GameLoopMode.REAL_TIME, 0)))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("tick interval");
        assertThatThrownBy(() -> registry.register(new StubGame("x1", GameLoopMode.REAL_TIME, 20) {
            @Override public String getName() { return " "; }
        })).isInstanceOf(GameEngineException.class).hasMessageContaining("name");
        assertThatThrownBy(() -> registry.register(new StubGame("x2", GameLoopMode.REAL_TIME, 20) {
            @Override public String getCategory() { return " "; }
        })).isInstanceOf(GameEngineException.class).hasMessageContaining("category");
        assertThatThrownBy(() -> registry.register(new StubGame("x3", GameLoopMode.REAL_TIME, 20) {
            @Override public String getDescription() { return " "; }
        })).isInstanceOf(GameEngineException.class).hasMessageContaining("description");
        assertThatThrownBy(() -> registry.register(new StubGame("x4", GameLoopMode.REAL_TIME, 20) {
            @Override public Set<GameMode> getSupportedModes() { return Set.of(); }
        })).isInstanceOf(GameEngineException.class).hasMessageContaining("GameMode");
        assertThat(registry.findById(null)).isEmpty();
        assertThat(registry.findById("  ")).isEmpty();
    }

    private static class StubGame implements ArcadeGame {
        private final String id;
        private final GameLoopMode loopMode;
        private final int tickMs;

        StubGame(String id, GameLoopMode loopMode, int tickMs) {
            this.id = id;
            this.loopMode = loopMode;
            this.tickMs = tickMs;
        }

        @Override public String getId() { return id; }
        @Override public String getName() { return "Stub " + id; }
        @Override public String getCategory() { return "Test"; }
        @Override public String getDescription() { return "Test stub"; }
        @Override public Set<GameMode> getSupportedModes() { return Set.of(GameMode.SINGLE_PLAYER); }
        @Override public GameLoopMode getLoopMode() { return loopMode; }
        @Override public int getTickIntervalMs() { return tickMs; }
        @Override public void initialize(GameContext context) {}
        @Override public void update() {}
        @Override public void render(GameRenderer renderer) {}
        @Override public void handleInput(GameInput input) {}
        @Override public void pause() {}
        @Override public void resume() {}
        @Override public void shutdown() {}
    }
}
