package com.pixel.launcher;

import com.googlecode.lanterna.input.KeyStroke;
import com.pixel.common.AppConstants;
import com.pixel.config.TerminalConfig;
import com.pixel.engine.GameInput;
import com.pixel.engine.GameInputSource;
import com.pixel.engine.GameManager;
import com.pixel.ui.LanternaGameRenderer;
import com.pixel.ui.LanternaInputTranslator;
import com.pixel.ui.ScreenRenderer;
import com.pixel.ui.TerminalManager;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * Coordinates the interactive terminal event loop for the PIXEL launcher
 * and delegates game sessions to GameManager.
 */
@Component
public class Launcher {

    private final TerminalManager terminalManager;
    private final ScreenRenderer screenRenderer;
    private final LauncherController controller;
    private final TerminalConfig terminalConfig;
    private final GameManager gameManager;
    private final LanternaInputTranslator inputTranslator;

    public Launcher(
            TerminalManager terminalManager,
            ScreenRenderer screenRenderer,
            LauncherController controller,
            TerminalConfig terminalConfig,
            GameManager gameManager,
            LanternaInputTranslator inputTranslator
    ) {
        this.terminalManager = terminalManager;
        this.screenRenderer = screenRenderer;
        this.controller = controller;
        this.terminalConfig = terminalConfig;
        this.gameManager = gameManager;
        this.inputTranslator = inputTranslator;
    }

    public void start() {
        LauncherState state = controller.createInitialState();
        state.setAnimationsEnabled(terminalConfig.isAnimationsEnabled());
        int themeIdx = LauncherState.AVAILABLE_THEMES.indexOf(terminalConfig.getDefaultTheme());
        if (themeIdx >= 0) {
            state.setThemeIndex(themeIdx);
        }

        try {
            terminalManager.start();
        } catch (IOException e) {
            System.err.println("PIXEL Error: Unable to initialize terminal UI (" + e.getMessage() + ").");
            System.err.println("Please run PIXEL from an interactive Linux terminal (TTY).");
            return;
        }

        try {
            runEventLoop(state);
        } catch (IOException e) {
            System.err.println("PIXEL Terminal I/O error: " + e.getMessage());
        } finally {
            terminalManager.stop();
        }
    }

    private void runEventLoop(LauncherState state) throws IOException {
        boolean dirty = true;
        int tickCounter = 0;

        while (!state.isExitRequested()) {
            if (terminalManager.handleResizeIfNeeded()) {
                dirty = true;
            }

            Optional<KeyStroke> keyOpt = terminalManager.pollInput();
            while (keyOpt.isPresent()) {
                KeyStroke keyStroke = keyOpt.get();
                if (keyStroke.getKeyType() == com.googlecode.lanterna.input.KeyType.Character
                        && !keyStroke.isCtrlDown()
                        && controller.handleCharacterInput(state, keyStroke.getCharacter())) {
                    dirty = true;
                } else {
                    Optional<LauncherAction> actionOpt = terminalManager.mapKeyStroke(keyStroke);
                    if (actionOpt.isPresent() && controller.handleAction(state, actionOpt.get())) {
                        dirty = true;
                    }
                }
                if (state.isExitRequested()) {
                    break;
                }
                keyOpt = terminalManager.pollInput();
            }

            if (state.isExitRequested()) {
                break;
            }

            if (state.getPendingLaunchRequest() != null) {
                LauncherState.LaunchRequest request = state.getPendingLaunchRequest();
                state.setPendingLaunchRequest(null);
                launchGameSession(state, request);
                dirty = true;
                continue;
            }

            if (state.isAnimationsEnabled()) {
                tickCounter++;
                if (tickCounter >= AppConstants.ANIMATION_TICK_INTERVAL) {
                    tickCounter = 0;
                    state.incrementAnimationFrame();
                    dirty = true;
                }
            }

            if (dirty) {
                screenRenderer.render(terminalManager.getScreen(), state);
                terminalManager.refresh();
                dirty = false;
            }

            try {
                Thread.sleep(AppConstants.FRAME_POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                state.setExitRequested(true);
            }
        }
    }

    private void launchGameSession(LauncherState state, LauncherState.LaunchRequest request) {
        String themeName = state.getCurrentThemeName();
        LanternaGameRenderer gameRenderer = new LanternaGameRenderer(terminalManager.getScreen(), themeName);
        GameInputSource inputSource = () -> {
            try {
                Optional<KeyStroke> key = terminalManager.pollInput();
                return key.flatMap(inputTranslator::translate);
            } catch (IOException e) {
                return Optional.of(GameInput.of(GameInput.Key.ESCAPE));
            }
        };

        gameManager.runInteractiveSession(
                request.gameId(),
                request.mode(),
                gameRenderer,
                inputSource,
                themeName,
                report -> controller.onGameCompleted(state, report)
        );
    }
}
