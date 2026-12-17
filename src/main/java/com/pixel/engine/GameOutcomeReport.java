package com.pixel.engine;

import java.util.Map;
import java.util.Objects;

/**
 * Terminal- and database-agnostic result report emitted by a game when a session ends.
 */
public record GameOutcomeReport(
        String sessionId,
        String gameId,
        GameMode mode,
        int score,
        long durationSeconds,
        Outcome outcome,
        Map<String, Integer> metrics
) {
    public enum Outcome {
        WIN,
        LOSS,
        DRAW,
        COMPLETED,
        INTERRUPTED
    }

    public GameOutcomeReport {
        Objects.requireNonNull(sessionId, "sessionId must not be null");
        Objects.requireNonNull(gameId, "gameId must not be null");
        Objects.requireNonNull(mode, "mode must not be null");
        Objects.requireNonNull(outcome, "outcome must not be null");
        metrics = metrics == null ? Map.of() : Map.copyOf(metrics);
    }

    public int metric(String key) {
        return metrics.getOrDefault(key, 0);
    }
}
