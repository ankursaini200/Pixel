package com.pixel.persistence.service;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Versioned JSON save-state envelope stored per player and game.
 */
public record GameSaveData(
        String gameId,
        int saveVersion,
        Integer playerId,
        String savedAt,
        JsonNode state
) {
}
