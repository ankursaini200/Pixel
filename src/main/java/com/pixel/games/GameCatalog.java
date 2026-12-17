package com.pixel.games;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Catalog service providing all games displayed in the PIXEL launcher.
 * Combines Phase 1 placeholder entries with playable games registered in GameRegistry.
 */
@Service
public class GameCatalog {

    private final List<GameEntry> placeholderDefinitions;
    private final GameRegistry gameRegistry;

    public GameCatalog() {
        this(new GameRegistry(List.of()));
    }

    @Autowired
    public GameCatalog(GameRegistry gameRegistry) {
        this.gameRegistry = gameRegistry;
        this.placeholderDefinitions = List.of(
                new GameEntry(
                        "snake",
                        "Snake",
                        "Arcade",
                        "Classic grid-based serpent survival with growing speed.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "tic-tac-toe",
                        "Tic-Tac-Toe",
                        "Strategy",
                        "Tactical 3x3 duel against an AI opponent or local player.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "space-invaders",
                        "Space Invaders",
                        "Shooter",
                        "Defend the terminal against descending alien waves.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "roguelike-arena",
                        "Roguelike Arena",
                        "Roguelike",
                        "Turn-based grid survival with loot, abilities & boss waves.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "connect-four",
                        "Connect Four",
                        "Strategy",
                        "Drop tokens into a 7x6 grid and connect four in a row.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "tetris",
                        "Tetris",
                        "Puzzle",
                        "Classic 10x20 falling-block puzzle with 7-bag, hold & ghost.",
                        GameStatus.COMING_SOON
                )
        );
    }

    public List<GameEntry> getAllGames() {
        List<GameEntry> result = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        for (GameEntry placeholder : placeholderDefinitions) {
            GameStatus status = gameRegistry.isAvailable(placeholder.id())
                    ? GameStatus.AVAILABLE
                    : GameStatus.COMING_SOON;
            result.add(new GameEntry(
                    placeholder.id(),
                    placeholder.name(),
                    placeholder.category(),
                    placeholder.description(),
                    status
            ));
            seenIds.add(placeholder.id().toLowerCase());
        }

        for (ArcadeGame registered : gameRegistry.getAllGames()) {
            if (!seenIds.contains(registered.getId().toLowerCase())) {
                result.add(new GameEntry(
                        registered.getId(),
                        registered.getName(),
                        registered.getCategory(),
                        registered.getDescription(),
                        GameStatus.AVAILABLE
                ));
            }
        }

        return Collections.unmodifiableList(result);
    }

    public int getTotalGamesCount() {
        return getAllGames().size();
    }

    public int getImplementedGamesCount() {
        return (int) getAllGames().stream().filter(GameEntry::isAvailable).count();
    }

    public Optional<GameEntry> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return getAllGames().stream()
                .filter(game -> game.id().equalsIgnoreCase(id))
                .findFirst();
    }
}
