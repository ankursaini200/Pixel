package com.pixel.launcher;

import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.games.GameCatalog;
import com.pixel.games.TestLifecycleGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LauncherControllerTest {

    private LauncherController controller;
    private LauncherState state;

    @BeforeEach
    void setUp() {
        controller = new LauncherController(new GameCatalog());
        state = controller.createInitialState();
    }

    @Test
    void shouldStartAtHomeWithSidebarFocused() {
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.HOME);
        assertThat(state.getSelectedMenuIndex()).isZero();
        assertThat(state.getFocusPane()).isEqualTo(LauncherState.FocusPane.SIDEBAR);
        assertThat(state.isExitRequested()).isFalse();
    }

    @Test
    void shouldNavigateMenuWithWrapAround() {
        controller.handleAction(state, LauncherAction.MOVE_UP);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.EXIT);
        assertThat(state.getSelectedMenuIndex()).isEqualTo(LauncherMenu.values().length - 1);

        controller.handleAction(state, LauncherAction.MOVE_DOWN);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.HOME);
        assertThat(state.getSelectedMenuIndex()).isZero();
    }

    @Test
    void shouldJumpDirectlyToSections() {
        controller.handleAction(state, LauncherAction.JUMP_4);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.STATISTICS);
        assertThat(state.getFocusPane()).isEqualTo(LauncherState.FocusPane.SIDEBAR);

        controller.handleAction(state, LauncherAction.JUMP_2);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.GAMES);
        assertThat(state.getFocusPane()).isEqualTo(LauncherState.FocusPane.CONTENT);

        controller.handleAction(state, LauncherAction.BACK);
        assertThat(state.getFocusPane()).isEqualTo(LauncherState.FocusPane.SIDEBAR);

        controller.handleAction(state, LauncherAction.BACK);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.HOME);
    }

    @Test
    void shouldSelectUnavailableGameAndDismissNotice() {
        controller.handleAction(state, LauncherAction.JUMP_2);
        assertThat(state.getSelectedGameIndex()).isZero();

        controller.handleAction(state, LauncherAction.MOVE_RIGHT);
        assertThat(state.getSelectedGameIndex()).isEqualTo(1);

        controller.handleAction(state, LauncherAction.MOVE_DOWN);
        assertThat(state.getSelectedGameIndex()).isEqualTo(3);

        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.hasUnavailableGameNotice()).isTrue();
        assertThat(state.getUnavailableGameNotice().name()).isEqualTo("Roguelike Arena");

        // Navigation should be blocked while modal is open
        boolean changed = controller.handleAction(state, LauncherAction.MOVE_DOWN);
        assertThat(changed).isFalse();
        assertThat(state.getSelectedGameIndex()).isEqualTo(3);

        // Escape or Enter dismisses modal
        controller.handleAction(state, LauncherAction.BACK);
        assertThat(state.hasUnavailableGameNotice()).isFalse();
    }

    @Test
    void shouldToggleSettingsThemeAndAnimations() {
        controller.handleAction(state, LauncherAction.JUMP_7);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.SETTINGS);
        assertThat(state.getFocusPane()).isEqualTo(LauncherState.FocusPane.CONTENT);
        assertThat(state.getCurrentThemeName()).isEqualTo("Neon Arcade");

        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.getCurrentThemeName()).isEqualTo("Cyber Cyan");

        controller.handleAction(state, LauncherAction.MOVE_DOWN);
        assertThat(state.isAnimationsEnabled()).isTrue();
        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.isAnimationsEnabled()).isFalse();
    }

    @Test
    void shouldRequestExitWhenSelectingExitOrPressingQuit() {
        controller.handleAction(state, LauncherAction.JUMP_8);
        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.isExitRequested()).isTrue();

        LauncherState fresh = controller.createInitialState();
        controller.handleAction(fresh, LauncherAction.QUIT);
        assertThat(fresh.isExitRequested()).isTrue();
    }

    @Test
    void shouldOpenModeSelectionAndCreateLaunchRequestForAvailableGame() {
        GameRegistry registry = new GameRegistry(List.of(new TestLifecycleGame()));
        GameCatalog catalog = new GameCatalog(registry);
        LauncherController engineController = new LauncherController(catalog, registry);
        LauncherState engineState = engineController.createInitialState();

        engineController.handleAction(engineState, LauncherAction.JUMP_2);
        // Select 7th entry (Engine Testbed)
        engineState.setSelectedGameIndex(6);
        engineController.handleAction(engineState, LauncherAction.SELECT);

        assertThat(engineState.hasModeSelection()).isTrue();
        assertThat(engineState.getModeSelectionOptions()).contains(GameMode.SINGLE_PLAYER, GameMode.HUMAN_VS_HUMAN);

        engineController.handleAction(engineState, LauncherAction.SELECT);
        assertThat(engineState.hasModeSelection()).isFalse();
        assertThat(engineState.getPendingLaunchRequest()).isNotNull();
        assertThat(engineState.getPendingLaunchRequest().gameId()).isEqualTo(TestLifecycleGame.GAME_ID);
    }
}
