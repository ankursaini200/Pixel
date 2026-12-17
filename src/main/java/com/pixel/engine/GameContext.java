package com.pixel.engine;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Shared runtime context provided to an ArcadeGame during initialization.
 */
public final class GameContext {

    private final String sessionId;
    private final GameMode mode;
    private final GameRenderer renderer;
    private final String themeName;
    private final Runnable finishCallback;
    private final Runnable exitCallback;
    private final Consumer<GameOutcomeReport> resultConsumer;

    public GameContext(
            String sessionId,
            GameMode mode,
            GameRenderer renderer,
            String themeName,
            Runnable finishCallback,
            Runnable exitCallback
    ) {
        this(sessionId, mode, renderer, themeName, finishCallback, exitCallback, report -> {});
    }

    public GameContext(
            String sessionId,
            GameMode mode,
            GameRenderer renderer,
            String themeName,
            Runnable finishCallback,
            Runnable exitCallback,
            Consumer<GameOutcomeReport> resultConsumer
    ) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
        this.mode = Objects.requireNonNull(mode, "mode must not be null");
        this.renderer = Objects.requireNonNull(renderer, "renderer must not be null");
        this.themeName = themeName != null ? themeName : "Neon Arcade";
        this.finishCallback = finishCallback != null ? finishCallback : () -> {};
        this.exitCallback = exitCallback != null ? exitCallback : () -> {};
        this.resultConsumer = resultConsumer != null ? resultConsumer : report -> {};
    }

    public String getSessionId() {
        return sessionId;
    }

    public GameMode getMode() {
        return mode;
    }

    public GameRenderer getRenderer() {
        return renderer;
    }

    public String getThemeName() {
        return themeName;
    }

    /**
     * Signals to the engine that the game has reached a natural completion state (FINISHED).
     */
    public void requestFinish() {
        finishCallback.run();
    }

    /**
     * Signals to the engine that the game session should exit back to the launcher.
     */
    public void requestExit() {
        exitCallback.run();
    }

    public void reportResult(GameOutcomeReport report) {
        if (report != null) {
            resultConsumer.accept(report);
        }
    }
}
