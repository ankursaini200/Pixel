package com.pixel.engine;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lifecycle states for a game managed by the PIXEL engine.
 */
public enum GameState {
    CREATED,
    INITIALIZED,
    RUNNING,
    PAUSED,
    FINISHED,
    SHUTDOWN;

    private Set<GameState> allowedNextStates() {
        return switch (this) {
            case CREATED -> EnumSet.of(INITIALIZED, SHUTDOWN);
            case INITIALIZED -> EnumSet.of(RUNNING, SHUTDOWN);
            case RUNNING -> EnumSet.of(PAUSED, FINISHED, INITIALIZED, SHUTDOWN);
            case PAUSED -> EnumSet.of(RUNNING, FINISHED, INITIALIZED, SHUTDOWN);
            case FINISHED -> EnumSet.of(INITIALIZED, SHUTDOWN);
            case SHUTDOWN -> EnumSet.noneOf(GameState.class);
        };
    }

    public boolean canTransitionTo(GameState target) {
        return target != null && allowedNextStates().contains(target);
    }

    public void validateTransition(GameState target) {
        if (!canTransitionTo(target)) {
            throw new GameEngineException(
                    "Invalid game lifecycle transition: " + this + " -> " + target
            );
        }
    }
}
