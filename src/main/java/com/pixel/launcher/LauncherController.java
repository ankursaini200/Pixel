package com.pixel.launcher;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRegistry;
import com.pixel.games.GameCatalog;
import com.pixel.games.GameEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure state-transition controller for the PIXEL launcher.
 * Decoupled from Lanterna so navigation and selection logic can be tested
 * without a terminal.
 */
@Service
public class LauncherController {

    private static final int SETTINGS_ITEM_COUNT = 2;

    private final GameCatalog gameCatalog;
    private final GameRegistry gameRegistry;

    public LauncherController(GameCatalog gameCatalog) {
        this(gameCatalog, new GameRegistry(List.of()));
    }

    @Autowired
    public LauncherController(GameCatalog gameCatalog, GameRegistry gameRegistry) {
        this.gameCatalog = gameCatalog;
        this.gameRegistry = gameRegistry;
    }

    public LauncherState createInitialState() {
        return new LauncherState();
    }

    /**
     * Applies an input action to the given state.
     *
     * @return true if the UI state changed and requires a redraw
     */
    public boolean handleAction(LauncherState state, LauncherAction action) {
        if (state == null || action == null || state.isExitRequested()) {
            return false;
        }

        if (action == LauncherAction.QUIT) {
            state.setExitRequested(true);
            return true;
        }

        // If the Coming Soon notice is open, Enter/Back/Select dismisses it
        if (state.hasUnavailableGameNotice()) {
            if (action == LauncherAction.BACK || action == LauncherAction.SELECT) {
                state.setUnavailableGameNotice(null);
                return true;
            }
            return false;
        }

        // If the Mode Selection modal is open, navigate or confirm mode
        if (state.hasModeSelection()) {
            return handleModeSelectionAction(state, action);
        }

        // Direct section jumps (1-6)
        if (isJumpAction(action)) {
            return handleJump(state, action);
        }

        if (action == LauncherAction.TOGGLE_FOCUS) {
            return toggleFocus(state);
        }

        if (state.getFocusPane() == LauncherState.FocusPane.CONTENT) {
            return handleContentAction(state, action);
        }

        return handleSidebarAction(state, action);
    }

    private boolean isJumpAction(LauncherAction action) {
        return switch (action) {
            case JUMP_1, JUMP_2, JUMP_3, JUMP_4, JUMP_5, JUMP_6 -> true;
            default -> false;
        };
    }

    private boolean handleJump(LauncherState state, LauncherAction action) {
        int targetIndex = switch (action) {
            case JUMP_1 -> 0;
            case JUMP_2 -> 1;
            case JUMP_3 -> 2;
            case JUMP_4 -> 3;
            case JUMP_5 -> 4;
            case JUMP_6 -> 5;
            default -> 0;
        };
        selectSectionByIndex(state, targetIndex);
        if (state.getActiveSection() == LauncherMenu.GAMES || state.getActiveSection() == LauncherMenu.SETTINGS) {
            state.setFocusPane(LauncherState.FocusPane.CONTENT);
        } else {
            state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
        }
        return true;
    }

    private boolean toggleFocus(LauncherState state) {
        LauncherMenu section = state.getActiveSection();
        if (section != LauncherMenu.GAMES && section != LauncherMenu.SETTINGS) {
            return false;
        }
        state.setFocusPane(
                state.getFocusPane() == LauncherState.FocusPane.SIDEBAR
                        ? LauncherState.FocusPane.CONTENT
                        : LauncherState.FocusPane.SIDEBAR);
        return true;
    }

    private boolean handleSidebarAction(LauncherState state, LauncherAction action) {
        int menuCount = LauncherMenu.values().length;
        return switch (action) {
            case MOVE_UP -> {
                int next = (state.getSelectedMenuIndex() - 1 + menuCount) % menuCount;
                selectSectionByIndex(state, next);
                yield true;
            }
            case MOVE_DOWN -> {
                int next = (state.getSelectedMenuIndex() + 1) % menuCount;
                selectSectionByIndex(state, next);
                yield true;
            }
            case SELECT, MOVE_RIGHT -> {
                LauncherMenu current = state.getActiveSection();
                if (current == LauncherMenu.EXIT) {
                    state.setExitRequested(true);
                    yield true;
                }
                if (current == LauncherMenu.GAMES || current == LauncherMenu.SETTINGS) {
                    state.setFocusPane(LauncherState.FocusPane.CONTENT);
                    yield true;
                }
                yield false;
            }
            case BACK -> {
                if (state.getActiveSection() != LauncherMenu.HOME) {
                    selectSectionByIndex(state, 0);
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    private boolean handleContentAction(LauncherState state, LauncherAction action) {
        if (state.getActiveSection() == LauncherMenu.GAMES) {
            return handleGamesContentAction(state, action);
        }
        if (state.getActiveSection() == LauncherMenu.SETTINGS) {
            return handleSettingsContentAction(state, action);
        }
        state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
        return true;
    }

    private boolean handleGamesContentAction(LauncherState state, LauncherAction action) {
        List<GameEntry> games = gameCatalog.getAllGames();
        int count = games.size();
        if (count == 0) {
            state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
            return true;
        }

        return switch (action) {
            case MOVE_UP -> {
                int current = state.getSelectedGameIndex();
                int next = (current - 2 + count) % count;
                state.setSelectedGameIndex(next);
                yield true;
            }
            case MOVE_DOWN -> {
                int current = state.getSelectedGameIndex();
                int next = (current + 2) % count;
                state.setSelectedGameIndex(next);
                yield true;
            }
            case MOVE_LEFT -> {
                int current = state.getSelectedGameIndex();
                int next = (current - 1 + count) % count;
                state.setSelectedGameIndex(next);
                yield true;
            }
            case MOVE_RIGHT -> {
                int current = state.getSelectedGameIndex();
                int next = (current + 1) % count;
                state.setSelectedGameIndex(next);
                yield true;
            }
            case SELECT -> {
                GameEntry selected = games.get(state.getSelectedGameIndex());
                if (!selected.isAvailable()) {
                    state.setUnavailableGameNotice(selected);
                } else {
                    initiateGameLaunch(state, selected);
                }
                yield true;
            }
            case BACK -> {
                state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
                yield true;
            }
            default -> false;
        };
    }

    private boolean handleSettingsContentAction(LauncherState state, LauncherAction action) {
        return switch (action) {
            case MOVE_UP -> {
                int next = (state.getSelectedSettingIndex() - 1 + SETTINGS_ITEM_COUNT) % SETTINGS_ITEM_COUNT;
                state.setSelectedSettingIndex(next);
                yield true;
            }
            case MOVE_DOWN -> {
                int next = (state.getSelectedSettingIndex() + 1) % SETTINGS_ITEM_COUNT;
                state.setSelectedSettingIndex(next);
                yield true;
            }
            case SELECT, MOVE_LEFT, MOVE_RIGHT -> {
                if (state.getSelectedSettingIndex() == 0) {
                    int themeCount = LauncherState.AVAILABLE_THEMES.size();
                    int delta = (action == LauncherAction.MOVE_LEFT) ? -1 : 1;
                    state.setThemeIndex((state.getThemeIndex() + delta + themeCount) % themeCount);
                } else {
                    state.setAnimationsEnabled(!state.isAnimationsEnabled());
                }
                yield true;
            }
            case BACK -> {
                state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
                yield true;
            }
            default -> false;
        };
    }

    private void initiateGameLaunch(LauncherState state, GameEntry selected) {
        ArcadeGame arcadeGame = gameRegistry.findById(selected.id()).orElse(null);
        if (arcadeGame == null) {
            state.setUnavailableGameNotice(selected);
            return;
        }
        List<GameMode> modes = new ArrayList<>(arcadeGame.getSupportedModes());
        if (modes.size() == 1) {
            state.setPendingLaunchRequest(new LauncherState.LaunchRequest(selected.id(), modes.getFirst()));
        } else {
            state.openModeSelection(selected, List.copyOf(modes));
        }
    }

    private boolean handleModeSelectionAction(LauncherState state, LauncherAction action) {
        List<GameMode> options = state.getModeSelectionOptions();
        int count = options.size();
        return switch (action) {
            case MOVE_UP -> {
                state.setSelectedModeIndex((state.getSelectedModeIndex() - 1 + count) % count);
                yield true;
            }
            case MOVE_DOWN -> {
                state.setSelectedModeIndex((state.getSelectedModeIndex() + 1) % count);
                yield true;
            }
            case SELECT -> {
                GameMode chosen = options.get(state.getSelectedModeIndex());
                String gameId = state.getModeSelectionGame().id();
                state.clearModeSelection();
                state.setPendingLaunchRequest(new LauncherState.LaunchRequest(gameId, chosen));
                yield true;
            }
            case BACK -> {
                state.clearModeSelection();
                yield true;
            }
            default -> false;
        };
    }

    private void selectSectionByIndex(LauncherState state, int index) {
        state.setSelectedMenuIndex(index);
        state.setActiveSection(LauncherMenu.fromIndex(index));
    }

}