package com.pixel.engine;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameStateTest {

    @Test
    void shouldAllowStandardLifecycleTransitions() {
        assertThat(GameState.CREATED.canTransitionTo(GameState.INITIALIZED)).isTrue();
        assertThat(GameState.INITIALIZED.canTransitionTo(GameState.RUNNING)).isTrue();
        assertThat(GameState.RUNNING.canTransitionTo(GameState.PAUSED)).isTrue();
        assertThat(GameState.PAUSED.canTransitionTo(GameState.RUNNING)).isTrue();
        assertThat(GameState.RUNNING.canTransitionTo(GameState.FINISHED)).isTrue();
        assertThat(GameState.FINISHED.canTransitionTo(GameState.INITIALIZED)).isTrue();
        assertThat(GameState.FINISHED.canTransitionTo(GameState.SHUTDOWN)).isTrue();
    }

    @Test
    void shouldRejectInvalidLifecycleTransitions() {
        assertThatThrownBy(() -> GameState.CREATED.validateTransition(GameState.RUNNING))
                .isInstanceOf(GameEngineException.class)
                .hasMessageContaining("CREATED -> RUNNING");

        assertThatThrownBy(() -> GameState.INITIALIZED.validateTransition(GameState.PAUSED))
                .isInstanceOf(GameEngineException.class);

        assertThatThrownBy(() -> GameState.SHUTDOWN.validateTransition(GameState.INITIALIZED))
                .isInstanceOf(GameEngineException.class);
    }
}
