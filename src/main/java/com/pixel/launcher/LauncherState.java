package com.pixel.launcher;

import com.pixel.engine.GameMode;
import com.pixel.games.GameEntry;
import com.pixel.persistence.entity.GameHistory;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerAchievement;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.service.AchievementNotification;
import com.pixel.persistence.service.LeaderboardService;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutable view-model holding the current state of the PIXEL launcher.
 */
public class LauncherState {

    public enum FocusPane {
        SIDEBAR,
        CONTENT
    }

    public enum ProfileModalMode {
        NONE,
        CREATE,
        RENAME,
        CONFIRM_DELETE
    }

    public record LaunchRequest(String gameId, GameMode mode) {
    }

    public static final List<String> AVAILABLE_THEMES = List.of(
            "Neon Arcade",
            "Cyber Cyan",
            "Matrix Phosphor"
    );

    public static final List<String> LEADERBOARD_FILTERS = List.of(
            "overall",
            "snake",
            "tic-tac-toe",
            "space-invaders",
            "roguelike-arena",
            "connect-four",
            "tetris"
    );

    private LauncherMenu activeSection = LauncherMenu.HOME;
    private FocusPane focusPane = FocusPane.SIDEBAR;
    private int selectedMenuIndex = 0;
    private int selectedGameIndex = 0;
    private int selectedSettingIndex = 0;
    private int themeIndex = 0;
    private boolean animationsEnabled = true;
    private boolean soundEnabled = true;
    private boolean exitRequested = false;
    private GameEntry unavailableGameNotice = null;
    private GameEntry modeSelectionGame = null;
    private List<GameMode> modeSelectionOptions = List.of();
    private int selectedModeIndex = 0;
    private LaunchRequest pendingLaunchRequest = null;
    private long animationFrame = 0;

    // Phase 6 Persistence View State
    private Player activePlayer;
    private List<Player> profiles = List.of();
    private int selectedProfileIndex = 0;
    private ProfileModalMode profileModalMode = ProfileModalMode.NONE;
    private String profileInputBuffer = "";
    private String profileStatusMessage = "";
    private PlayerStatistics activeStatistics;
    private List<GameHistory> recentHistory = List.of();
    private List<PlayerAchievement> achievements = List.of();
    private int achievementScrollOffset = 0;
    private int leaderboardFilterIndex = 0;
    private List<LeaderboardService.ScoreRankEntry> leaderboardScores = List.of();
    private List<LeaderboardService.PlayerRankEntry> topPlayers = List.of();
    private final List<AchievementNotification> notifications = new ArrayList<>();

    public LauncherMenu getActiveSection() { return activeSection; }
    public void setActiveSection(LauncherMenu activeSection) { this.activeSection = activeSection; }
    public FocusPane getFocusPane() { return focusPane; }
    public void setFocusPane(FocusPane focusPane) { this.focusPane = focusPane; }
    public int getSelectedMenuIndex() { return selectedMenuIndex; }
    public void setSelectedMenuIndex(int selectedMenuIndex) { this.selectedMenuIndex = selectedMenuIndex; }
    public int getSelectedGameIndex() { return selectedGameIndex; }
    public void setSelectedGameIndex(int selectedGameIndex) { this.selectedGameIndex = selectedGameIndex; }
    public int getSelectedSettingIndex() { return selectedSettingIndex; }
    public void setSelectedSettingIndex(int selectedSettingIndex) { this.selectedSettingIndex = selectedSettingIndex; }
    public int getThemeIndex() { return themeIndex; }
    public void setThemeIndex(int themeIndex) { this.themeIndex = themeIndex; }
    public String getCurrentThemeName() { return AVAILABLE_THEMES.get(themeIndex); }
    public boolean isAnimationsEnabled() { return animationsEnabled; }
    public void setAnimationsEnabled(boolean animationsEnabled) { this.animationsEnabled = animationsEnabled; }
    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; }
    public boolean isExitRequested() { return exitRequested; }
    public void setExitRequested(boolean exitRequested) { this.exitRequested = exitRequested; }
    public GameEntry getUnavailableGameNotice() { return unavailableGameNotice; }
    public void setUnavailableGameNotice(GameEntry unavailableGameNotice) { this.unavailableGameNotice = unavailableGameNotice; }
    public boolean hasUnavailableGameNotice() { return unavailableGameNotice != null; }
    public GameEntry getModeSelectionGame() { return modeSelectionGame; }
    public List<GameMode> getModeSelectionOptions() { return modeSelectionOptions; }
    public int getSelectedModeIndex() { return selectedModeIndex; }
    public void setSelectedModeIndex(int selectedModeIndex) { this.selectedModeIndex = selectedModeIndex; }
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
    public boolean hasModeSelection() { return modeSelectionGame != null && !modeSelectionOptions.isEmpty(); }
    public LaunchRequest getPendingLaunchRequest() { return pendingLaunchRequest; }
    public void setPendingLaunchRequest(LaunchRequest pendingLaunchRequest) { this.pendingLaunchRequest = pendingLaunchRequest; }
    public long getAnimationFrame() { return animationFrame; }
    public void incrementAnimationFrame() { this.animationFrame++; }

    public Player getActivePlayer() { return activePlayer; }
    public void setActivePlayer(Player activePlayer) { this.activePlayer = activePlayer; }
    public List<Player> getProfiles() { return profiles; }
    public void setProfiles(List<Player> profiles) { this.profiles = profiles; }
    public int getSelectedProfileIndex() { return selectedProfileIndex; }
    public void setSelectedProfileIndex(int selectedProfileIndex) { this.selectedProfileIndex = selectedProfileIndex; }
    public ProfileModalMode getProfileModalMode() { return profileModalMode; }
    public void setProfileModalMode(ProfileModalMode profileModalMode) { this.profileModalMode = profileModalMode; }
    public String getProfileInputBuffer() { return profileInputBuffer; }
    public void setProfileInputBuffer(String profileInputBuffer) { this.profileInputBuffer = profileInputBuffer; }
    public String getProfileStatusMessage() { return profileStatusMessage; }
    public void setProfileStatusMessage(String profileStatusMessage) { this.profileStatusMessage = profileStatusMessage; }
    public PlayerStatistics getActiveStatistics() { return activeStatistics; }
    public void setActiveStatistics(PlayerStatistics activeStatistics) { this.activeStatistics = activeStatistics; }
    public List<GameHistory> getRecentHistory() { return recentHistory; }
    public void setRecentHistory(List<GameHistory> recentHistory) { this.recentHistory = recentHistory; }
    public List<PlayerAchievement> getAchievements() { return achievements; }
    public void setAchievements(List<PlayerAchievement> achievements) { this.achievements = achievements; }
    public int getAchievementScrollOffset() { return achievementScrollOffset; }
    public void setAchievementScrollOffset(int achievementScrollOffset) { this.achievementScrollOffset = achievementScrollOffset; }
    public int getLeaderboardFilterIndex() { return leaderboardFilterIndex; }
    public void setLeaderboardFilterIndex(int leaderboardFilterIndex) { this.leaderboardFilterIndex = leaderboardFilterIndex; }
    public String getLeaderboardFilterGameId() { return LEADERBOARD_FILTERS.get(leaderboardFilterIndex); }
    public List<LeaderboardService.ScoreRankEntry> getLeaderboardScores() { return leaderboardScores; }
    public void setLeaderboardScores(List<LeaderboardService.ScoreRankEntry> leaderboardScores) { this.leaderboardScores = leaderboardScores; }
    public List<LeaderboardService.PlayerRankEntry> getTopPlayers() { return topPlayers; }
    public void setTopPlayers(List<LeaderboardService.PlayerRankEntry> topPlayers) { this.topPlayers = topPlayers; }
    public List<AchievementNotification> getNotifications() { return notifications; }
}
