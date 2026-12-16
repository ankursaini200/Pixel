package com.pixel.games;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GameCatalogTest {

    private final GameCatalog catalog = new GameCatalog();

    @Test
    void shouldContainExactlySixGamesInPhase1() {
        List<GameEntry> games = catalog.getAllGames();

        assertThat(games).hasSize(6);
        assertThat(catalog.getTotalGamesCount()).isEqualTo(6);
        assertThat(games)
                .extracting(GameEntry::name)
                .containsExactly(
                        "Snake",
                        "Tic-Tac-Toe",
                        "Space Invaders",
                        "Dungeon Crawler",
                        "Minesweeper",
                        "Blackjack"
                );
    }

    @Test
    void shouldMarkAllGamesAsComingSoon() {
        assertThat(catalog.getImplementedGamesCount()).isZero();
        assertThat(catalog.getAllGames())
                .allSatisfy(game -> {
                    assertThat(game.status()).isEqualTo(GameStatus.COMING_SOON);
                    assertThat(game.isAvailable()).isFalse();
                    assertThat(game.id()).isNotBlank();
                    assertThat(game.category()).isNotBlank();
                    assertThat(game.description()).isNotBlank();
                });
    }

    @Test
    void shouldFindGameByIdCaseInsensitively() {
        assertThat(catalog.findById("snake")).isPresent()
                .get()
                .extracting(GameEntry::name)
                .isEqualTo("Snake");

        assertThat(catalog.findById("SPACE-INVADERS")).isPresent();
        assertThat(catalog.findById("non-existent")).isEmpty();
        assertThat(catalog.findById(" ")).isEmpty();
        assertThat(catalog.findById(null)).isEmpty();
    }
}
