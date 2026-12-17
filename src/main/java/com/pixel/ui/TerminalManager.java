package com.pixel.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.ansi.UnixLikeTerminal;
import com.pixel.launcher.LauncherAction;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * Manages the Lanterna Screen lifecycle, resize detection, keyboard input mapping,
 * and safe terminal restoration on exit or interruption.
 */
@Component
public class TerminalManager {

    private Screen screen;
    private volatile boolean started = false;
    private Thread shutdownHook;

    public synchronized void start() throws IOException {
        if (started) {
            return;
        }
        DefaultTerminalFactory factory = new DefaultTerminalFactory()
                .setForceTextTerminal(true)
                .setUnixTerminalCtrlCBehaviour(UnixLikeTerminal.CtrlCBehaviour.TRAP);

        this.screen = factory.createScreen();
        this.screen.startScreen();
        this.screen.setCursorPosition(null);
        this.started = true;

        registerShutdownHook();
    }

    public synchronized void stop() {
        if (!started || screen == null) {
            return;
        }
        try {
            screen.stopScreen();
        } catch (IOException ignored) {
            // Best-effort cleanup during shutdown
        } finally {
            started = false;
            screen = null;
        }
    }

    public boolean isStarted() {
        return started;
    }

    public Screen getScreen() {
        return screen;
    }

    public boolean handleResizeIfNeeded() {
        if (!started || screen == null) {
            return false;
        }
        TerminalSize newSize = screen.doResizeIfNecessary();
        return newSize != null;
    }

    public Optional<KeyStroke> pollInput() throws IOException {
        if (!started || screen == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(screen.pollInput());
    }

    public void refresh() throws IOException {
        if (started && screen != null) {
            screen.refresh();
        }
    }

    /**
     * Maps a Lanterna KeyStroke into a terminal-agnostic LauncherAction.
     */
    public Optional<LauncherAction> mapKeyStroke(KeyStroke key) {
        if (key == null) {
            return Optional.empty();
        }

        // Ctrl+C -> graceful quit
        if (key.isCtrlDown() && key.getKeyType() == KeyType.Character
                && Character.toLowerCase(key.getCharacter()) == 'c') {
            return Optional.of(LauncherAction.QUIT);
        }

        return switch (key.getKeyType()) {
            case ArrowUp -> Optional.of(LauncherAction.MOVE_UP);
            case ArrowDown -> Optional.of(LauncherAction.MOVE_DOWN);
            case ArrowLeft -> Optional.of(LauncherAction.MOVE_LEFT);
            case ArrowRight -> Optional.of(LauncherAction.MOVE_RIGHT);
            case Enter -> Optional.of(LauncherAction.SELECT);
            case Escape -> Optional.of(LauncherAction.BACK);
            case Backspace -> Optional.of(LauncherAction.BACKSPACE);
            case Tab -> Optional.of(LauncherAction.TOGGLE_FOCUS);
            case EOF -> Optional.of(LauncherAction.QUIT);
            case Character -> mapCharacterKey(key.getCharacter());
            default -> Optional.empty();
        };
    }

    private Optional<LauncherAction> mapCharacterKey(Character ch) {
        if (ch == null) {
            return Optional.empty();
        }
        return switch (Character.toLowerCase(ch)) {
            case 'q' -> Optional.of(LauncherAction.QUIT);
            case ' ' -> Optional.of(LauncherAction.SELECT);
            case '1' -> Optional.of(LauncherAction.JUMP_1);
            case '2' -> Optional.of(LauncherAction.JUMP_2);
            case '3' -> Optional.of(LauncherAction.JUMP_3);
            case '4' -> Optional.of(LauncherAction.JUMP_4);
            case '5' -> Optional.of(LauncherAction.JUMP_5);
            case '6' -> Optional.of(LauncherAction.JUMP_6);
            case '7' -> Optional.of(LauncherAction.JUMP_7);
            case '8' -> Optional.of(LauncherAction.JUMP_8);
            default -> Optional.empty();
        };
    }

    private void registerShutdownHook() {
        if (shutdownHook != null) {
            return;
        }
        shutdownHook = new Thread(this::stop, "pixel-terminal-cleanup");
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }
}
