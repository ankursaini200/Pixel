package com.pixel.engine;

import com.pixel.games.TestLifecycleGame;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameRegistryTest {

    @Test
    void shouldRegisterAndRetrieveGamesById() {
        TestLifecycleGame testGame = new TestLifecycleGame();
        GameRegistry registry = new GameRegistry(List.of(testGame));

        assertThat(registry.size()).isEqualTo(1);
        assertThat(registry.isAvailable("engine-test")).isTrue();
        assertThat(registry.isAvailable("ENGINE-TEST")).isTrue();
        assertThat(registry.findById("engine-test")).contains(testGame);
        assertThat(registry.getAllGames()).containsExactly(testGame);
    }

    @Test
    void shouldRejectDuplicateGameIds() {
        GameRegistry registry = new GameRegistry(List.of(new TestLifecycleGame()));

        assertThatThrownBy(() -> registry.register(new TestLifecycleGame()))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("Duplicate game ID");
    }

    @Test
    void shouldValidateGameMetadata() {
        GameRegistry registry = new GameRegistry(List.of());
        ArcadeGame invalidGame = new ArcadeGame() {
            @Override public String getId() { return " "; }
            @Override public String getName() { return "Invalid"; }
            @Override public String getCategory() { return "Test"; }
            @Override public String getDescription() { return "Desc"; }
            @Override public Set<GameMode> getSupportedModes() { return Set.of(GameMode.SINGLE_PLAYER); }
            @Override public void initialize(GameContext context) {}
            @Override public void update() {}
            @Override public void render(GameRenderer renderer) {}
            @Override public void handleInput(GameInput input) {}
            @Override public void pause() {}
            @Override public void resume() {}
            @Override public void shutdown() {}
        };

        assertThatThrownBy(() -> registry.register(invalidGame))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("Game ID");
    }
}
