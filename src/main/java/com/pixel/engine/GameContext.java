package com.pixel.engine;

import java.util.Objects;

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

    public GameContext(
            String sessionId,
            GameMode mode,
            GameRenderer renderer,
            String themeName,
            Runnable finishCallback,
            Runnable exitCallback
    ) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
        this.mode = Objects.requireNonNull(mode, "mode must not be null");
        this.renderer = Objects.requireNonNull(renderer, "renderer must not be null");
        this.themeName = themeName != null ? themeName : "Neon Arcade";
        this.finishCallback = finishCallback != null ? finishCallback : () -> {};
        this.exitCallback = exitCallback != null ? exitCallback : () -> {};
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
}
