package com.pixel.engine;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controlled single-threaded game loop supporting both real-time and turn-based games.
 */
public class GameLoop {

    private static final int INPUT_POLL_SLICE_MS = 25;

    private final GameSession session;
    private final GameRenderer renderer;
    private final GameInputSource inputSource;
    private final InputHandler inputHandler;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final CountDownLatch completionLatch = new CountDownLatch(1);
    private ScheduledExecutorService executor;
    private long lastUpdateAtMs = 0L;
    private boolean turnBasedNeedsRender = true;

    @FunctionalInterface
    public interface InputHandler {
        boolean onInput(GameSession session, GameInput input);
    }

    public GameLoop(
            GameSession session,
            GameRenderer renderer,
            GameInputSource inputSource,
            InputHandler inputHandler
    ) {
        this.session = session;
        this.renderer = renderer;
        this.inputSource = inputSource;
        this.inputHandler = inputHandler;
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        this.lastUpdateAtMs = System.currentTimeMillis();
        this.turnBasedNeedsRender = true;

        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "pixel-game-loop-" + session.getSessionId());
            thread.setDaemon(true);
            return thread;
        });

        int pollMs = Math.min(INPUT_POLL_SLICE_MS, session.getGame().getTickIntervalMs());
        executor.scheduleAtFixedRate(this::tick, 0, pollMs, TimeUnit.MILLISECONDS);
    }

    public void awaitCompletion() throws InterruptedException {
        completionLatch.await();
    }

    public void stop() {
        if (running.compareAndSet(true, false)) {
            if (executor != null) {
                executor.shutdownNow();
                try {
                    executor.awaitTermination(500, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            completionLatch.countDown();
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    void tick() {
        if (!running.get()) {
            return;
        }
        try {
            if (session.isExitRequested() || session.getState() == GameState.SHUTDOWN) {
                stop();
                return;
            }

            boolean inputTriggeredUpdate = drainInput();
            if (session.isExitRequested() || session.getState() == GameState.SHUTDOWN) {
                stop();
                return;
            }

            GameState currentState = session.getState();
            ArcadeGame game = session.getGame();

            if (currentState == GameState.RUNNING) {
                if (game.getLoopMode() == GameLoopMode.REAL_TIME) {
                    long now = System.currentTimeMillis();
                    if (now - lastUpdateAtMs >= game.getTickIntervalMs()) {
                        lastUpdateAtMs = now;
                        turnBasedNeedsRender = false;
                        game.update();
                        renderFrame(game);
                    } else if (inputTriggeredUpdate || turnBasedNeedsRender) {
                        turnBasedNeedsRender = false;
                        renderFrame(game);
                    }
                } else {
                    // TURN_BASED: update already ran on input; render when dirty or initial frame needed
                    if (inputTriggeredUpdate || turnBasedNeedsRender) {
                        turnBasedNeedsRender = false;
                        renderFrame(game);
                    }
                }
            } else if (currentState == GameState.PAUSED || currentState == GameState.FINISHED) {
                if (inputTriggeredUpdate || turnBasedNeedsRender) {
                    turnBasedNeedsRender = false;
                    renderFrame(game);
                }
            }
        } catch (Exception e) {
            session.requestExit();
            stop();
        }
    }

    private boolean drainInput() {
        boolean anyProcessed = false;
        ArcadeGame game = session.getGame();
        boolean turnBased = game.getLoopMode() == GameLoopMode.TURN_BASED;

        Optional<GameInput> next = inputSource.pollInput();
        while (next.isPresent()) {
            boolean wasRunning = session.getState() == GameState.RUNNING;
            if (inputHandler.onInput(session, next.get())) {
                anyProcessed = true;
                if (turnBased && wasRunning && !session.isExitRequested() && session.getState() == GameState.RUNNING) {
                    game.update();
                    turnBasedNeedsRender = true;
                }
            }
            if (session.isExitRequested() || session.getState() == GameState.SHUTDOWN || turnBased) {
                break;
            }
            next = inputSource.pollInput();
        }
        return anyProcessed;
    }

    private void renderFrame(ArcadeGame game) {
        renderer.clear();
        game.render(renderer);
        renderer.flush();
    }
}
