package com.pixel.launcher;

import com.pixel.engine.GameMode;
import com.pixel.games.GameEntry;

import java.util.List;

/**
 * Mutable view-model holding the current state of the PIXEL launcher.
 */
public class LauncherState {

    public enum FocusPane {
        SIDEBAR,
        CONTENT
    }

    public record LaunchRequest(String gameId, GameMode mode) {
    }

    public static final List<String> AVAILABLE_THEMES = List.of(
            "Neon Arcade",
            "Cyber Cyan",
            "Matrix Phosphor"
    );

    private LauncherMenu activeSection = LauncherMenu.HOME;
    private FocusPane focusPane = FocusPane.SIDEBAR;
    private int selectedMenuIndex = 0;
    private int selectedGameIndex = 0;
    private int selectedSettingIndex = 0;
    private int themeIndex = 0;
    private boolean animationsEnabled = true;
    private boolean exitRequested = false;
    private GameEntry unavailableGameNotice = null;
    private GameEntry modeSelectionGame = null;
    private List<GameMode> modeSelectionOptions = List.of();
    private int selectedModeIndex = 0;
    private LaunchRequest pendingLaunchRequest = null;
    private long animationFrame = 0;

    public LauncherMenu getActiveSection() {
        return activeSection;
    }

    public void setActiveSection(LauncherMenu activeSection) {
        this.activeSection = activeSection;
    }

    public FocusPane getFocusPane() {
        return focusPane;
    }

    public void setFocusPane(FocusPane focusPane) {
        this.focusPane = focusPane;
    }

    public int getSelectedMenuIndex() {
        return selectedMenuIndex;
    }

    public void setSelectedMenuIndex(int selectedMenuIndex) {
        this.selectedMenuIndex = selectedMenuIndex;
    }

    public int getSelectedGameIndex() {
        return selectedGameIndex;
    }

    public void setSelectedGameIndex(int selectedGameIndex) {
        this.selectedGameIndex = selectedGameIndex;
    }

    public int getSelectedSettingIndex() {
        return selectedSettingIndex;
    }

    public void setSelectedSettingIndex(int selectedSettingIndex) {
        this.selectedSettingIndex = selectedSettingIndex;
    }

    public int getThemeIndex() {
        return themeIndex;
    }

    public void setThemeIndex(int themeIndex) {
        this.themeIndex = themeIndex;
    }

    public String getCurrentThemeName() {
        return AVAILABLE_THEMES.get(themeIndex);
    }

    public boolean isAnimationsEnabled() {
        return animationsEnabled;
    }

    public void setAnimationsEnabled(boolean animationsEnabled) {
        this.animationsEnabled = animationsEnabled;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }

    public GameEntry getUnavailableGameNotice() {
        return unavailableGameNotice;
    }

    public void setUnavailableGameNotice(GameEntry unavailableGameNotice) {
        this.unavailableGameNotice = unavailableGameNotice;
    }

    public boolean hasUnavailableGameNotice() {
        return unavailableGameNotice != null;
    }

    public GameEntry getModeSelectionGame() {
        return modeSelectionGame;
    }

    public List<GameMode> getModeSelectionOptions() {
        return modeSelectionOptions;
    }

    public int getSelectedModeIndex() {
        return selectedModeIndex;
    }

    public void setSelectedModeIndex(int selectedModeIndex) {
        this.selectedModeIndex = selectedModeIndex;
    }

    public void openModeSelection(GameEntry game, List<GameMode> options) {
        this.modeSelectionGame = game;
        this.modeSelectionOptions = options;
        this.selectedModeIndex = 0;
    }

    public void clearModeSelection() {
        this.modeSelectionGame = null;
        this.modeSelectionOptions = List.of();
        this.selectedModeIndex = 0;
    }

    public boolean hasModeSelection() {
        return modeSelectionGame != null && !modeSelectionOptions.isEmpty();
    }

    public LaunchRequest getPendingLaunchRequest() {
        return pendingLaunchRequest;
    }

    public void setPendingLaunchRequest(LaunchRequest pendingLaunchRequest) {
        this.pendingLaunchRequest = pendingLaunchRequest;
    }

    public long getAnimationFrame() {
        return animationFrame;
    }

    public void incrementAnimationFrame() {
        this.animationFrame++;
    }
}
