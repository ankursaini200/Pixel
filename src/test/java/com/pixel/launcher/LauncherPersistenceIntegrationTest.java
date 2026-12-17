package com.pixel.launcher;

import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class LauncherPersistenceIntegrationTest {

    @Autowired
    private LauncherController controller;

    @Test
    void shouldLoadPersistenceStateNavigateSectionsAndToggleSettings() {
        LauncherState state = controller.createInitialState();
        assertThat(state.getActivePlayer()).isNotNull();
        assertThat(state.getProfiles()).isNotEmpty();
        assertThat(state.getActiveStatistics()).isNotNull();

        // Navigate to PROFILES, STATISTICS, ACHIEVEMENTS, LEADERBOARDS
        controller.handleAction(state, LauncherAction.JUMP_3);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.PROFILES);

        controller.handleAction(state, LauncherAction.JUMP_4);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.STATISTICS);

        controller.handleAction(state, LauncherAction.JUMP_5);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.ACHIEVEMENTS);

        controller.handleAction(state, LauncherAction.JUMP_6);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.LEADERBOARD);
        controller.handleAction(state, LauncherAction.MOVE_RIGHT);

        // SETTINGS: toggle theme, animations, sound
        controller.handleAction(state, LauncherAction.JUMP_7);
        assertThat(state.getActiveSection()).isEqualTo(LauncherMenu.SETTINGS);
        int initialTheme = state.getThemeIndex();
        boolean initialAnim = state.isAnimationsEnabled();

        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.getThemeIndex()).isNotEqualTo(initialTheme);

        controller.handleAction(state, LauncherAction.MOVE_DOWN);
        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.isAnimationsEnabled()).isEqualTo(!initialAnim);

        controller.handleAction(state, LauncherAction.MOVE_DOWN);
        boolean initialSound = state.isSoundEnabled();
        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.isSoundEnabled()).isEqualTo(!initialSound);

        // Record an outcome through controller
        GameOutcomeReport report = new GameOutcomeReport(
                "lpit-" + UUID.randomUUID(),
                "tetris",
                GameMode.SINGLE_PLAYER,
                800,
                25,
                GameOutcomeReport.Outcome.COMPLETED,
                Map.of("linesCleared", 4, "level", 2)
        );
        controller.onGameCompleted(state, report);
        assertThat(state.getRecentHistory()).isNotEmpty();
        state.getNotifications().clear();

        // EXIT
        controller.handleAction(state, LauncherAction.JUMP_8);
        controller.handleAction(state, LauncherAction.SELECT);
        assertThat(state.isExitRequested()).isTrue();
    }
}
