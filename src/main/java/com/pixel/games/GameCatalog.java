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
                        "dungeon-crawler",
                        "Dungeon Crawler",
                        "Roguelike",
                        "Explore procedural ASCII depths, loot gear, and survive.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "minesweeper",
                        "Minesweeper",
                        "Puzzle",
                        "Clear the hidden minefield using logic and deduction.",
                        GameStatus.COMING_SOON
                ),
                new GameEntry(
                        "blackjack",
                        "Blackjack",
                        "Card Game",
                        "Beat the dealer to 21 without busting your hand.",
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
