package com.pixel.ui;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.pixel.launcher.LauncherAction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TerminalManagerTest {

    private final TerminalManager terminalManager = new TerminalManager();

    @Test
    void shouldMapNavigationAndShortcutKeys() {
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.ArrowUp))).contains(LauncherAction.MOVE_UP);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.ArrowDown))).contains(LauncherAction.MOVE_DOWN);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.ArrowLeft))).contains(LauncherAction.MOVE_LEFT);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.ArrowRight))).contains(LauncherAction.MOVE_RIGHT);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.Enter))).contains(LauncherAction.SELECT);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.Escape))).contains(LauncherAction.BACK);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke(KeyType.Tab))).contains(LauncherAction.TOGGLE_FOCUS);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke('q', false, false))).contains(LauncherAction.QUIT);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke('c', true, false))).contains(LauncherAction.QUIT);
        assertThat(terminalManager.mapKeyStroke(new KeyStroke('2', false, false))).contains(LauncherAction.JUMP_2);
        assertThat(terminalManager.mapKeyStroke(null)).isEmpty();
    }
}
