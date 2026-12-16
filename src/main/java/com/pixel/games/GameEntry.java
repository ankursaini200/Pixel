package com.pixel.games;

import java.util.Objects;

/**
 * Immutable metadata record representing a game in the PIXEL catalog.
 */
public record GameEntry(
        String id,
        String name,
        String category,
        String description,
        GameStatus status
) {
    public GameEntry {
        Objects.requireNonNull(id, "Game id must not be null");
        Objects.requireNonNull(name, "Game name must not be null");
        Objects.requireNonNull(category, "Game category must not be null");
        Objects.requireNonNull(description, "Game description must not be null");
        Objects.requireNonNull(status, "Game status must not be null");
    }

    public boolean isAvailable() {
        return status.isPlayable();
    }
}
