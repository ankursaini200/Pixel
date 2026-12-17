package com.pixel.launcher;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.engine.GameRegistry;
import com.pixel.games.GameCatalog;
import com.pixel.games.GameEntry;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerSettings;
import com.pixel.persistence.service.AchievementNotification;
import com.pixel.persistence.service.AchievementService;
import com.pixel.persistence.service.LeaderboardService;
import com.pixel.persistence.service.PlayerProfileService;
import com.pixel.persistence.service.ProfileException;
import com.pixel.persistence.service.ScorePersistenceService;
import com.pixel.persistence.service.SettingsPersistenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * State-transition controller for the PIXEL launcher, coordinating navigation
 * and optional persistence services.
 */
@Service
public class LauncherController {

    private static final int SETTINGS_ITEM_COUNT = 3;

    private final GameCatalog gameCatalog;
    private final GameRegistry gameRegistry;
    private final PlayerProfileService profileService;
    private final SettingsPersistenceService settingsService;
    private final ScorePersistenceService scoreService;
    private final AchievementService achievementService;
    private final LeaderboardService leaderboardService;

    public LauncherController(GameCatalog gameCatalog) {
        this(gameCatalog, new GameRegistry(List.of()));
    }

    public LauncherController(GameCatalog gameCatalog, GameRegistry gameRegistry) {
        this(gameCatalog, gameRegistry, null, null, null, null, null);
    }

    @Autowired
    public LauncherController(
            GameCatalog gameCatalog,
            GameRegistry gameRegistry,
            PlayerProfileService profileService,
            SettingsPersistenceService settingsService,
            ScorePersistenceService scoreService,
            AchievementService achievementService,
            LeaderboardService leaderboardService
    ) {
        this.gameCatalog = gameCatalog;
        this.gameRegistry = gameRegistry;
        this.profileService = profileService;
        this.settingsService = settingsService;
        this.scoreService = scoreService;
        this.achievementService = achievementService;
        this.leaderboardService = leaderboardService;
    }

    public LauncherState createInitialState() {
        LauncherState state = new LauncherState();
        refreshPersistenceState(state);
        return state;
    }

    public void refreshPersistenceState(LauncherState state) {
        if (profileService == null) {
            return;
        }
        Player active = profileService.getActivePlayer();
        state.setActivePlayer(active);
        state.setProfiles(profileService.getAllProfiles());

        if (settingsService != null) {
            PlayerSettings settings = settingsService.getOrCreateSettings(active.getId());
            int themeIdx = LauncherState.AVAILABLE_THEMES.indexOf(settings.getThemeName());
            if (themeIdx >= 0) {
                state.setThemeIndex(themeIdx);
            }
            state.setAnimationsEnabled(settings.isAnimationsEnabled());
            state.setSoundEnabled(settings.isSoundEnabled());
        }
        if (scoreService != null) {
            state.setActiveStatistics(scoreService.getStatistics(active.getId()));
            state.setRecentHistory(scoreService.getRecentHistory(active.getId()));
        }
        if (achievementService != null) {
            state.setAchievements(achievementService.getPlayerAchievements(active));
        }
        refreshLeaderboardData(state);
    }

    public void refreshLeaderboardData(LauncherState state) {
        if (leaderboardService == null) {
            return;
        }
        String filter = state.getLeaderboardFilterGameId();
        if ("overall".equals(filter)) {
            state.setLeaderboardScores(leaderboardService.getOverallTopScores());
        } else {
            state.setLeaderboardScores(leaderboardService.getGameLeaderboard(filter));
        }
        state.setTopPlayers(leaderboardService.getTopPlayers());
    }

    public void onGameCompleted(LauncherState state, GameOutcomeReport report) {
        if (scoreService == null || state.getActivePlayer() == null || report == null) {
            return;
        }
        List<AchievementNotification> unlocked = scoreService.recordGameOutcome(
                state.getActivePlayer().getId(), report);
        if (!unlocked.isEmpty()) {
            state.getNotifications().addAll(unlocked);
        }
        refreshPersistenceState(state);
    }

    public boolean handleCharacterInput(LauncherState state, char ch) {
        if (state == null || state.isExitRequested()) {
            return false;
        }

        if (state.getProfileModalMode() == LauncherState.ProfileModalMode.CREATE
                || state.getProfileModalMode() == LauncherState.ProfileModalMode.RENAME) {
            if (!Character.isISOControl(ch) && state.getProfileInputBuffer().length() < 20) {
                state.setProfileInputBuffer(state.getProfileInputBuffer() + ch);
                return true;
            }
            return false;
        }

        if (state.getProfileModalMode() == LauncherState.ProfileModalMode.CONFIRM_DELETE) {
            char lower = Character.toLowerCase(ch);
            if (lower == 'y') {
                confirmDeleteSelectedProfile(state);
                return true;
            }
            if (lower == 'n') {
                state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
                return true;
            }
            return false;
        }

        if (state.getActiveSection() == LauncherMenu.PROFILES
                && state.getFocusPane() == LauncherState.FocusPane.CONTENT
                && profileService != null) {
            char lower = Character.toLowerCase(ch);
            if (lower == 'n') {
                state.setProfileModalMode(LauncherState.ProfileModalMode.CREATE);
                state.setProfileInputBuffer("");
                state.setProfileStatusMessage("");
                return true;
            }
            if (lower == 'r' && !state.getProfiles().isEmpty()) {
                Player selected = state.getProfiles().get(state.getSelectedProfileIndex());
                state.setProfileModalMode(LauncherState.ProfileModalMode.RENAME);
                state.setProfileInputBuffer(selected.getName());
                state.setProfileStatusMessage("");
                return true;
            }
            if (lower == 'd' && !state.getProfiles().isEmpty()) {
                state.setProfileModalMode(LauncherState.ProfileModalMode.CONFIRM_DELETE);
                state.setProfileStatusMessage("");
                return true;
            }
        }

        return false;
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

        if (state.getProfileModalMode() != LauncherState.ProfileModalMode.NONE) {
            return handleProfileModalAction(state, action);
        }

        if (action == LauncherAction.QUIT) {
            state.setExitRequested(true);
            return true;
        }

        if (!state.getNotifications().isEmpty() && (action == LauncherAction.BACK || action == LauncherAction.SELECT)) {
            state.getNotifications().clear();
            return true;
        }

        if (state.hasUnavailableGameNotice()) {
            if (action == LauncherAction.BACK || action == LauncherAction.SELECT) {
                state.setUnavailableGameNotice(null);
                return true;
            }
            return false;
        }

        if (state.hasModeSelection()) {
            return handleModeSelectionAction(state, action);
        }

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

    private boolean handleProfileModalAction(LauncherState state, LauncherAction action) {
        LauncherState.ProfileModalMode mode = state.getProfileModalMode();
        if (action == LauncherAction.BACK) {
            state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
            state.setProfileInputBuffer("");
            return true;
        }
        if (mode == LauncherState.ProfileModalMode.CONFIRM_DELETE) {
            if (action == LauncherAction.SELECT) {
                confirmDeleteSelectedProfile(state);
                return true;
            }
            return false;
        }
        if (action == LauncherAction.BACKSPACE) {
            String buf = state.getProfileInputBuffer();
            if (!buf.isEmpty()) {
                state.setProfileInputBuffer(buf.substring(0, buf.length() - 1));
                return true;
            }
            return false;
        }
        if (action == LauncherAction.SELECT && profileService != null) {
            try {
                if (mode == LauncherState.ProfileModalMode.CREATE) {
                    Player created = profileService.createProfile(state.getProfileInputBuffer());
                    profileService.selectProfile(created.getId());
                    state.setProfileStatusMessage("Created and switched to " + created.getName());
                } else if (mode == LauncherState.ProfileModalMode.RENAME) {
                    Player target = state.getProfiles().get(state.getSelectedProfileIndex());
                    Player renamed = profileService.renameProfile(target.getId(), state.getProfileInputBuffer());
                    state.setProfileStatusMessage("Renamed profile to " + renamed.getName());
                }
                state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
                state.setProfileInputBuffer("");
                refreshPersistenceState(state);
            } catch (ProfileException e) {
                state.setProfileStatusMessage("Error: " + e.getMessage());
                state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
                state.setProfileInputBuffer("");
            }
            return true;
        }
        return false;
    }

    private void confirmDeleteSelectedProfile(LauncherState state) {
        if (profileService == null || state.getProfiles().isEmpty()) {
            state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
            return;
        }
        try {
            Player target = state.getProfiles().get(state.getSelectedProfileIndex());
            profileService.deleteProfile(target.getId());
            state.setSelectedProfileIndex(0);
            state.setProfileStatusMessage("Deleted profile " + target.getName());
            refreshPersistenceState(state);
        } catch (ProfileException e) {
            state.setProfileStatusMessage("Error: " + e.getMessage());
        } finally {
            state.setProfileModalMode(LauncherState.ProfileModalMode.NONE);
        }
    }

    private boolean isJumpAction(LauncherAction action) {
        return switch (action) {
            case JUMP_1, JUMP_2, JUMP_3, JUMP_4, JUMP_5, JUMP_6, JUMP_7, JUMP_8 -> true;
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
            case JUMP_7 -> 6;
            case JUMP_8 -> 7;
            default -> 0;
        };
        selectSectionByIndex(state, targetIndex);
        LauncherMenu section = state.getActiveSection();
        if (hasInteractiveContent(section)) {
            state.setFocusPane(LauncherState.FocusPane.CONTENT);
        } else {
            state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
        }
        return true;
    }

    private boolean hasInteractiveContent(LauncherMenu section) {
        return section == LauncherMenu.GAMES
                || section == LauncherMenu.PROFILES
                || section == LauncherMenu.ACHIEVEMENTS
                || section == LauncherMenu.LEADERBOARD
                || section == LauncherMenu.SETTINGS;
    }

    private boolean toggleFocus(LauncherState state) {
        if (!hasInteractiveContent(state.getActiveSection())) {
            return false;
        }
        state.setFocusPane(
                state.getFocusPane() == LauncherState.FocusPane.SIDEBAR
                        ? LauncherState.FocusPane.CONTENT
                        : LauncherState.FocusPane.SIDEBAR
        );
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
                if (hasInteractiveContent(current)) {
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
        return switch (state.getActiveSection()) {
            case GAMES -> handleGamesContentAction(state, action);
            case PROFILES -> handleProfilesContentAction(state, action);
            case ACHIEVEMENTS -> handleAchievementsContentAction(state, action);
            case LEADERBOARD -> handleLeaderboardContentAction(state, action);
            case SETTINGS -> handleSettingsContentAction(state, action);
            default -> {
                state.setFocusPane(LauncherState.FocusPane.SIDEBAR);
                yield true;
            }
        };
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
                state.setSelectedGameIndex((state.getSelectedGameIndex() - 1 + count) % count);
                yield true;
            }
            case MOVE_DOWN -> {
                state.setSelectedGameIndex((state.getSelectedGameIndex() + 1) % count);
                yield true;
            }
            case MOVE_LEFT -> {
                state.setSelectedGameIndex((state.getSelectedGameIndex() - 1 + count) % count);
                yield true;
            }
            case MOVE_RIGHT -> {
                state.setSelectedGameIndex((state.getSelectedGameIndex() + 1) % count);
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

    private boolean handleProfilesContentAction(LauncherState state, LauncherAction action) {
        List<Player> profiles = state.getProfiles();
        return switch (action) {
            case MOVE_UP -> {
                if (!profiles.isEmpty()) {
                    state.setSelectedProfileIndex((state.getSelectedProfileIndex() - 1 + profiles.size()) % profiles.size());
                }
                yield true;
            }
            case MOVE_DOWN -> {
                if (!profiles.isEmpty()) {
                    state.setSelectedProfileIndex((state.getSelectedProfileIndex() + 1) % profiles.size());
                }
                yield true;
            }
            case SELECT -> {
                if (profileService != null && !profiles.isEmpty()) {
                    Player chosen = profiles.get(state.getSelectedProfileIndex());
                    profileService.selectProfile(chosen.getId());
                    state.setProfileStatusMessage("Active profile: " + chosen.getName());
                    refreshPersistenceState(state);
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

    private boolean handleAchievementsContentAction(LauncherState state, LauncherAction action) {
        int total = state.getAchievements().size();
        return switch (action) {
            case MOVE_UP -> {
                state.setAchievementScrollOffset(Math.max(0, state.getAchievementScrollOffset() - 1));
                yield true;
            }
            case MOVE_DOWN -> {
                if (total > 0) {
                    state.setAchievementScrollOffset(Math.min(Math.max(0, total - 1), state.getAchievementScrollOffset() + 1));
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

    private boolean handleLeaderboardContentAction(LauncherState state, LauncherAction action) {
        int filters = LauncherState.LEADERBOARD_FILTERS.size();
        return switch (action) {
            case MOVE_LEFT -> {
                state.setLeaderboardFilterIndex((state.getLeaderboardFilterIndex() - 1 + filters) % filters);
                refreshLeaderboardData(state);
                yield true;
            }
            case MOVE_RIGHT -> {
                state.setLeaderboardFilterIndex((state.getLeaderboardFilterIndex() + 1) % filters);
                refreshLeaderboardData(state);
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
                state.setSelectedSettingIndex((state.getSelectedSettingIndex() - 1 + SETTINGS_ITEM_COUNT) % SETTINGS_ITEM_COUNT);
                yield true;
            }
            case MOVE_DOWN -> {
                state.setSelectedSettingIndex((state.getSelectedSettingIndex() + 1) % SETTINGS_ITEM_COUNT);
                yield true;
            }
            case SELECT, MOVE_LEFT, MOVE_RIGHT -> {
                if (state.getSelectedSettingIndex() == 0) {
                    int themeCount = LauncherState.AVAILABLE_THEMES.size();
                    int delta = (action == LauncherAction.MOVE_LEFT) ? -1 : 1;
                    state.setThemeIndex((state.getThemeIndex() + delta + themeCount) % themeCount);
                    if (settingsService != null && state.getActivePlayer() != null) {
                        settingsService.updateTheme(state.getActivePlayer().getId(), state.getCurrentThemeName());
                    }
                } else if (state.getSelectedSettingIndex() == 1) {
                    state.setAnimationsEnabled(!state.isAnimationsEnabled());
                    if (settingsService != null && state.getActivePlayer() != null) {
                        settingsService.updateAnimations(state.getActivePlayer().getId(), state.isAnimationsEnabled());
                    }
                } else {
                    state.setSoundEnabled(!state.isSoundEnabled());
                    if (settingsService != null && state.getActivePlayer() != null) {
                        settingsService.updateSound(state.getActivePlayer().getId(), state.isSoundEnabled());
                    }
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
