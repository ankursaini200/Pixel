package com.pixel.engine;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents an individual execution session for an ArcadeGame.
 */
public class GameSession {

    private final String sessionId;
    private final ArcadeGame game;
    private final GameMode mode;
    private final Instant createdAt;

    private GameState state = GameState.CREATED;
    private GameContext context;
    private Instant startedAt;
    private Instant endedAt;
    private volatile boolean exitRequested = false;

    public GameSession(ArcadeGame game, GameMode mode) {
        this.sessionId = UUID.randomUUID().toString().substring(0, 8);
        this.game = Objects.requireNonNull(game, "game must not be null");
        this.mode = Objects.requireNonNull(mode, "mode must not be null");
        if (!game.getSupportedModes().contains(mode)) {
            throw new GameEngineException(
                    "Game '" + game.getId() + "' does not support mode " + mode
            );
        }
        this.createdAt = Instant.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public ArcadeGame getGame() {
        return game;
    }

    public GameMode getMode() {
        return mode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized GameState getState() {
        return state;
    }

    public synchronized void transitionTo(GameState nextState) {
        state.validateTransition(nextState);
        this.state = nextState;
        if (nextState == GameState.RUNNING && startedAt == null) {
            startedAt = Instant.now();
        } else if (nextState == GameState.SHUTDOWN || nextState == GameState.FINISHED) {
            endedAt = Instant.now();
        }
    }

    public GameContext getContext() {
        return context;
    }

    public void setContext(GameContext context) {
        this.context = context;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void requestExit() {
        this.exitRequested = true;
    }
}
