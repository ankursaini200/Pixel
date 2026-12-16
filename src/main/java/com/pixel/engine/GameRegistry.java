package com.pixel.engine;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Internal Spring-managed registry for playable ArcadeGame implementations.
 */
@Service
public class GameRegistry {

    private final Map<String, ArcadeGame> gamesById = new LinkedHashMap<>();

    public GameRegistry(List<ArcadeGame> discoveredGames) {
        if (discoveredGames != null) {
            for (ArcadeGame game : discoveredGames) {
                register(game);
            }
        }
    }

    public synchronized void register(ArcadeGame game) {
        validateMetadata(game);
        String normalizedId = normalizeId(game.getId());
        if (gamesById.containsKey(normalizedId)) {
            throw new GameEngineException("Duplicate game ID registered: " + game.getId());
        }
        gamesById.put(normalizedId, game);
    }

    public synchronized Optional<ArcadeGame> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(gamesById.get(normalizeId(id)));
    }

    public synchronized List<ArcadeGame> getAllGames() {
        return Collections.unmodifiableList(new ArrayList<>(gamesById.values()));
    }

    public synchronized boolean isAvailable(String id) {
        return findById(id).isPresent();
    }

    public synchronized int size() {
        return gamesById.size();
    }

    private void validateMetadata(ArcadeGame game) {
        if (game == null) {
            throw new GameEngineException("Cannot register a null game");
        }
        if (game.getId() == null || game.getId().isBlank()) {
            throw new GameEngineException("Game ID must not be blank");
        }
        if (game.getName() == null || game.getName().isBlank()) {
            throw new GameEngineException("Game name must not be blank for ID: " + game.getId());
        }
        if (game.getCategory() == null || game.getCategory().isBlank()) {
            throw new GameEngineException("Game category must not be blank for ID: " + game.getId());
        }
        if (game.getDescription() == null || game.getDescription().isBlank()) {
            throw new GameEngineException("Game description must not be blank for ID: " + game.getId());
        }
        if (game.getSupportedModes() == null || game.getSupportedModes().isEmpty()) {
            throw new GameEngineException("Game must support at least one GameMode: " + game.getId());
        }
        if (game.getTickIntervalMs() <= 0) {
            throw new GameEngineException("Game tick interval must be positive: " + game.getId());
        }
    }

    private String normalizeId(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }
}
