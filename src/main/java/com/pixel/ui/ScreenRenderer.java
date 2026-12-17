package com.pixel.ui;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.pixel.common.AppConstants;
import com.pixel.engine.GameMode;
import com.pixel.games.GameCatalog;
import com.pixel.games.GameEntry;
import com.pixel.launcher.LauncherMenu;
import com.pixel.launcher.LauncherState;
import com.pixel.persistence.entity.GameHistory;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerAchievement;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.service.AchievementNotification;
import com.pixel.persistence.service.LeaderboardService;
import com.pixel.ui.components.Footer;
import com.pixel.ui.components.GameCard;
import com.pixel.ui.components.Header;
import com.pixel.ui.components.MenuComponent;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.List;

/**
 * Renders the full PIXEL terminal interface onto a Lanterna Screen.
 */
@Component
public class ScreenRenderer {

    private static final String[] PIXEL_LOGO = {
            "██████╗ ██╗██╗  ██╗███████╗██╗     ",
            "██╔══██╗██║╚██╗██╔╝██╔════╝██║     ",
            "██████╔╝██║ ╚███╔╝ █████╗  ██║     ",
            "██╔═══╝ ██║ ██╔██╗ ██╔══╝  ██║     ",
            "██║     ██║██╔╝ ██╗███████╗███████╗",
            "╚═╝     ╚═╝╚═╝  ╚═╝╚══════╝╚══════╝"
    };

    private static final String[] ANIMATED_BAR = {
            "▓▒░", "░▓▒", "▒░▓"
    };

    private final Header header;
    private final Footer footer;
    private final MenuComponent menuComponent;
    private final GameCard gameCard;
    private final GameCatalog gameCatalog;

    public ScreenRenderer(
            Header header,
            Footer footer,
            MenuComponent menuComponent,
            GameCard gameCard,
            GameCatalog gameCatalog
    ) {
        this.header = header;
        this.footer = footer;
        this.menuComponent = menuComponent;
        this.gameCard = gameCard;
        this.gameCatalog = gameCatalog;
    }

    public void render(Screen screen, LauncherState state) {
        TerminalSize size = screen.getTerminalSize();
        int width = size.getColumns();
        int height = size.getRows();

        ThemePalette palette = ThemePalette.forTheme(state.getCurrentThemeName());
        TextGraphics tg = screen.newTextGraphics();
        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(palette.textPrimary());
        tg.fill(' ');

        // Hide hardware cursor
        screen.setCursorPosition(null);

        if (width < AppConstants.MIN_TERMINAL_COLUMNS || height < AppConstants.MIN_TERMINAL_ROWS) {
            renderTooSmallWarning(tg, width, height, palette);
            return;
        }

        header.render(tg, width, state, palette);

        int bodyY = header.getHeight();
        int bodyHeight = height - header.getHeight() - footer.getHeight();
        int sidebarWidth = Math.min(28, Math.max(22, width / 4));
        int contentX = sidebarWidth + 1;
        int contentWidth = width - contentX;

        menuComponent.render(tg, 0, bodyY, sidebarWidth, bodyHeight, state, palette);
        renderContentPane(tg, contentX, bodyY, contentWidth, bodyHeight, size, state, palette);

        footer.render(tg, width, height, state, palette);

        if (!state.getNotifications().isEmpty()) {
            renderAchievementNotificationModal(tg, width, height, state.getNotifications(), palette);
        } else if (state.getProfileModalMode() != LauncherState.ProfileModalMode.NONE) {
            renderProfileModal(tg, width, height, state, palette);
        } else if (state.hasUnavailableGameNotice()) {
            renderUnavailableGameModal(tg, width, height, state.getUnavailableGameNotice(), palette);
        } else if (state.hasModeSelection()) {
            renderModeSelectionModal(tg, width, height, state, palette);
        }
    }

    private void renderTooSmallWarning(TextGraphics tg, int width, int height, ThemePalette palette) {
        tg.setForegroundColor(palette.badgeWarning());
        String msg1 = "Terminal too small (" + width + "x" + height + ")";
        String msg2 = "Minimum required: " + AppConstants.MIN_TERMINAL_COLUMNS + "x" + AppConstants.MIN_TERMINAL_ROWS;
        int row = Math.max(0, height / 2 - 1);
        tg.putString(Math.max(0, (width - msg1.length()) / 2), row, msg1);
        tg.setForegroundColor(palette.textMuted());
        if (row + 1 < height) {
            tg.putString(Math.max(0, (width - msg2.length()) / 2), row + 1, msg2);
        }
    }

    private void renderContentPane(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            TerminalSize terminalSize,
            LauncherState state,
            ThemePalette palette
    ) {
        LauncherMenu section = state.getActiveSection();
        boolean contentFocused = state.getFocusPane() == LauncherState.FocusPane.CONTENT;
        var borderColor = contentFocused ? palette.primaryAccent() : palette.secondaryAccent();
        String title = " " + section.getLabel() + " — " + section.getSubtitle() + " ";

        MenuComponent.drawBox(tg, x, y, width, height, title, borderColor, palette);

        switch (section) {
            case HOME -> renderHome(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case GAMES -> renderGames(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case PROFILES -> renderProfiles(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case STATISTICS -> renderStatistics(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case ACHIEVEMENTS -> renderAchievements(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case LEADERBOARD -> renderLeaderboard(tg, x + 2, y + 2, width - 4, height - 4, state, palette);
            case SETTINGS -> renderSettings(tg, x + 2, y + 2, width - 4, height - 4, terminalSize, state, palette);
            case EXIT -> renderExitPreview(tg, x + 2, y + 2, width - 4, height - 4, palette);
        }
    }

    private void renderHome(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            LauncherState state,
            ThemePalette palette
    ) {
        int row = y;

        // ASCII Logo
        tg.setForegroundColor(palette.primaryAccent());
        tg.enableModifiers(SGR.BOLD);
        for (String line : PIXEL_LOGO) {
            if (row >= y + height) break;
            if (line.length() <= width) {
                tg.putString(x + 1, row, line);
            }
            row++;
        }
        tg.disableModifiers(SGR.BOLD);

        // Tagline + subtle animation bar
        if (row < y + height) {
            String anim = state.isAnimationsEnabled()
                    ? ANIMATED_BAR[(int) (state.getAnimationFrame() % ANIMATED_BAR.length)] + " "
                    : "▸ ";
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(x + 1, row, anim + AppConstants.APP_TAGLINE);
            row += 2;
        }

        // Catalog & Platform summary boxes
        int boxHeight = 5;
        if (row + boxHeight <= y + height && width >= 44) {
            int half = (width - 2) / 2;
            int valOffset = Math.min(20, half - 10);
            MenuComponent.drawBox(tg, x, row, half, boxHeight, " PLATFORM ", palette.borderMuted(), palette);
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, row + 1, "Total Games:");
            tg.setForegroundColor(palette.primaryAccent());
            tg.enableModifiers(SGR.BOLD);
            tg.putString(x + valOffset, row + 1, String.valueOf(gameCatalog.getTotalGamesCount()));
            tg.disableModifiers(SGR.BOLD);

            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, row + 2, "Implemented:");
            tg.setForegroundColor(palette.badgeWarning());
            tg.putString(x + valOffset, row + 2, MenuComponent.padRight(gameCatalog.getImplementedGamesCount() + " (Ph.1)", half - valOffset - 1));

            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, row + 3, "Version:");
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(x + valOffset, row + 3, MenuComponent.padRight(AppConstants.APP_VERSION, half - valOffset - 1));

            int rightX = x + half + 2;
            int rightW = width - half - 2;
            int rightValMax = Math.max(1, rightW - 13);
            String activeName = state.getActivePlayer() != null ? state.getActivePlayer().getName() : "GUEST_01";
            int gamesPlayed = state.getActiveStatistics() != null ? state.getActiveStatistics().getTotalGamesPlayed() : 0;
            int bestScore = state.getActiveStatistics() != null ? state.getActiveStatistics().getHighestScore() : 0;

            MenuComponent.drawBox(tg, rightX, row, rightW, boxHeight, " PLAYER ", palette.borderMuted(), palette);
            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 1, "Profile:");
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(rightX + 11, row + 1, MenuComponent.padRight(activeName, rightValMax));

            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 2, "Played :");
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(rightX + 11, row + 2, MenuComponent.padRight(gamesPlayed + " (Best: " + bestScore + ")", rightValMax));

            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 3, "Status:");
            tg.setForegroundColor(palette.primaryAccent());
            tg.putString(rightX + 11, row + 3, MenuComponent.padRight("● LOCAL SQLITE", rightValMax));

            row += boxHeight + 1;
        }

        // Recently played placeholder
        int recentHeight = Math.min(5, y + height - row);
        if (recentHeight >= 4) {
            MenuComponent.drawBox(tg, x, row, width, recentHeight, " RECENTLY PLAYED ", palette.borderMuted(), palette);
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, row + 1, "No recent sessions recorded yet.");
            if (recentHeight >= 5) {
                tg.setForegroundColor(palette.secondaryAccent());
                tg.putString(x + 2, row + 2, MenuComponent.padRight(
                        "Tip: [2] GAMES to play • [3] PROFILES • [5] ACHIEVEMENTS • [6] LEADERBOARD", width - 4));
            }
        }
    }

    private void renderGames(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            LauncherState state,
            ThemePalette palette
    ) {
        List<GameEntry> games = gameCatalog.getAllGames();
        boolean twoColumns = width >= 66;
        int cols = twoColumns ? 2 : 1;
        int rows = (int) Math.ceil(games.size() / (double) cols);

        int gapX = 2;
        int cardWidth = twoColumns ? (width - gapX) / 2 : width;
        int cardHeight = Math.max(4, Math.min(6, (height - (rows - 1)) / Math.max(1, rows)));
        int visibleRows = Math.max(1, (height + 1) / (cardHeight + 1));
        int selectedRow = state.getSelectedGameIndex() / cols;
        int scrollRow = Math.max(0, selectedRow - visibleRows + 1);

        for (int i = 0; i < games.size(); i++) {
            int col = i % cols;
            int rowIdx = i / cols - scrollRow;
            if (rowIdx < 0) {
                continue;
            }
            int cardX = x + col * (cardWidth + gapX);
            int cardY = y + rowIdx * (cardHeight + 1);
            if (cardY + cardHeight > y + height) {
                break;
            }
            boolean isSelected = (i == state.getSelectedGameIndex());
            gameCard.render(tg, cardX, cardY, cardWidth, cardHeight, games.get(i), isSelected, palette);
        }
    }

    private void renderProfiles(TextGraphics tg, int x, int y, int width, int height, LauncherState state, ThemePalette palette) {
        String activeName = state.getActivePlayer() != null ? state.getActivePlayer().getName() : "N/A";
        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(x, y, "ACTIVE PROFILE: " + activeName);
        tg.disableModifiers(SGR.BOLD);

        List<Player> profiles = state.getProfiles();
        int boxH = Math.min(Math.max(6, profiles.size() + 4), height - 4);
        MenuComponent.drawBox(tg, x, y + 2, width, boxH, " LOCAL PROFILES ", palette.borderMuted(), palette);

        for (int i = 0; i < profiles.size() && i + 4 < boxH; i++) {
            Player p = profiles.get(i);
            boolean sel = (i == state.getSelectedProfileIndex());
            String prefix = sel ? "▸ " : "  ";
            String badge = p.isDefault() ? " [ACTIVE]" : "";
            String line = prefix + p.getName() + badge;
            tg.setForegroundColor(sel ? palette.primaryAccent() : (p.isDefault() ? palette.secondaryAccent() : palette.textPrimary()));
            tg.putString(x + 2, y + 4 + i, MenuComponent.padRight(line, width - 4));
        }

        int msgRow = y + 2 + boxH + 1;
        if (msgRow < y + height && !state.getProfileStatusMessage().isEmpty()) {
            tg.setForegroundColor(palette.badgeWarning());
            tg.putString(x, msgRow, MenuComponent.padRight(state.getProfileStatusMessage(), width));
        }
    }

    private void renderStatistics(TextGraphics tg, int x, int y, int width, int height, LauncherState state, ThemePalette palette) {
        PlayerStatistics s = state.getActiveStatistics();
        int row = y;
        String playerName = state.getActivePlayer() != null ? state.getActivePlayer().getName() : "GUEST";
        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(x, row, "STATISTICS — " + playerName);
        tg.disableModifiers(SGR.BOLD);
        row += 2;

        if (s == null) {
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x, row, "No statistics recorded yet.");
            return;
        }

        int genH = 7;
        if (row + genH <= y + height) {
            MenuComponent.drawBox(tg, x, row, width, genH, " GENERAL & COMPETITIVE ", palette.borderMuted(), palette);
            String playtime = formatDuration(s.getTotalPlaytimeSeconds());
            String avg = String.format("%.1f", s.getAverageScore());
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(x + 2, row + 2, MenuComponent.padRight(
                    "Played: " + s.getTotalGamesPlayed() + "   Best: " + s.getHighestScore()
                            + "   Avg: " + avg + "   Time: " + playtime, width - 4));
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(x + 2, row + 3, MenuComponent.padRight(
                    "W/L/D: " + s.getTotalWins() + "/" + s.getTotalLosses() + "/" + s.getTotalDraws()
                            + "   TTT(HvH " + s.getTttHvhWins() + "-" + s.getTttHvhLosses() + "-" + s.getTttHvhDraws()
                            + " | HvC " + s.getTttHvcWins() + "-" + s.getTttHvcLosses() + "-" + s.getTttHvcDraws() + ")", width - 4));
            tg.setForegroundColor(palette.primaryAccent());
            tg.putString(x + 2, row + 4, MenuComponent.padRight(
                    "C4(HvH " + s.getC4HvhWins() + "-" + s.getC4HvhLosses() + "-" + s.getC4HvhDraws()
                            + " | HvC " + s.getC4HvcWins() + "-" + s.getC4HvcLosses() + "-" + s.getC4HvcDraws() + ")", width - 4));
            row += genH + 1;
        }

        int gameH = 7;
        if (row + gameH <= y + height) {
            MenuComponent.drawBox(tg, x, row, width, gameH, " PER-GAME RECORDS ", palette.borderMuted(), palette);
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, row + 2, MenuComponent.padRight(
                    "Snake: Best " + s.getSnakeHighScore() + " | MaxLen " + s.getSnakeLongestLength() + " | Food " + s.getSnakeTotalFood(), width - 4));
            tg.putString(x + 2, row + 3, MenuComponent.padRight(
                    "Space Invaders: Best " + s.getSiHighScore() + " | Wave " + s.getSiHighestWave() + " | Kills " + s.getSiEnemiesDestroyed(), width - 4));
            tg.putString(x + 2, row + 4, MenuComponent.padRight(
                    "PAC-MAN: Best " + s.getPacmanHighScore() + " | Lvl " + s.getPacmanHighestLevel()
                            + " | Ghosts " + s.getPacmanGhostsEaten(), width - 4));
            tg.putString(x + 2, row + 5, MenuComponent.padRight(
                    "Tetris: Best " + s.getTetrisHighScore() + " | Lines " + s.getTetrisTotalLines() + " | Lvl " + s.getTetrisHighestLevel(), width - 4));
            row += gameH + 1;
        }

        List<GameHistory> history = state.getRecentHistory();
        int histH = y + height - row;
        if (histH >= 4) {
            MenuComponent.drawBox(tg, x, row, width, histH, " RECENT MATCHES ", palette.borderMuted(), palette);
            if (history.isEmpty()) {
                tg.setForegroundColor(palette.textMuted());
                tg.putString(x + 2, row + 2, "No matches played yet.");
            } else {
                for (int i = 0; i < history.size() && i + 3 < histH; i++) {
                    GameHistory h = history.get(i);
                    tg.setForegroundColor(palette.textPrimary());
                    tg.putString(x + 2, row + 2 + i, MenuComponent.padRight(
                            h.getGameId() + " [" + h.getOutcome() + "] Score: " + h.getScore() + " (" + h.getDurationSeconds() + "s)",
                            width - 4));
                }
            }
        }
    }

    private void renderAchievements(TextGraphics tg, int x, int y, int width, int height, LauncherState state, ThemePalette palette) {
        List<PlayerAchievement> list = state.getAchievements();
        long unlockedCount = list.stream().filter(PlayerAchievement::isUnlocked).count();
        String title = " TROPHY CASE (" + unlockedCount + "/" + list.size() + " UNLOCKED) ";
        int boxHeight = Math.max(5, height);
        MenuComponent.drawBox(tg, x, y, width, boxHeight, title, palette.borderMuted(), palette);

        if (list.isEmpty()) {
            tg.setForegroundColor(palette.badgeWarning());
            tg.putString(x + 3, y + 2, "[ ★ ]  No achievements loaded.");
            return;
        }

        int offset = state.getAchievementScrollOffset();
        int maxRows = boxHeight - 4;
        for (int i = 0; i < maxRows && (i + offset) < list.size(); i++) {
            PlayerAchievement pa = list.get(i + offset);
            String badge = pa.isUnlocked() ? "[★]" : "[ ]";
            String prog = pa.isUnlocked()
                    ? "UNLOCKED"
                    : pa.getProgressValue() + "/" + pa.getAchievement().getTargetValue();
            String line = badge + " " + pa.getAchievement().getTitle() + " (" + prog + ") — " + pa.getAchievement().getDescription();
            tg.setForegroundColor(pa.isUnlocked() ? palette.primaryAccent() : palette.textMuted());
            tg.putString(x + 2, y + 2 + i, MenuComponent.padRight(line, width - 4));
        }
    }

    private void renderLeaderboard(TextGraphics tg, int x, int y, int width, int height, LauncherState state, ThemePalette palette) {
        String filter = state.getLeaderboardFilterGameId().toUpperCase();
        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(x, y, "LEADERBOARD FILTER: < " + filter + " >");
        tg.disableModifiers(SGR.BOLD);

        int scoresH = Math.max(6, (height - 3) / 2);
        MenuComponent.drawBox(tg, x, y + 2, width, scoresH, " TOP SCORES (" + filter + ") ", palette.borderMuted(), palette);
        List<LeaderboardService.ScoreRankEntry> scores = state.getLeaderboardScores();
        if (scores.isEmpty()) {
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x + 2, y + 4, "No scores recorded for this filter yet.");
        } else {
            for (int i = 0; i < scores.size() && i + 4 < scoresH; i++) {
                LeaderboardService.ScoreRankEntry e = scores.get(i);
                String line = String.format("#%-2d %-14s %-15s %6d  [%s]",
                        e.rank(), e.playerName(), e.gameId(), e.score(), e.outcome());
                tg.setForegroundColor(i == 0 ? palette.primaryAccent() : palette.textPrimary());
                tg.putString(x + 2, y + 4 + i, MenuComponent.padRight(line, width - 4));
            }
        }

        int playersY = y + 2 + scoresH + 1;
        int playersH = y + height - playersY;
        if (playersH >= 5) {
            MenuComponent.drawBox(tg, x, playersY, width, playersH, " TOP LOCAL PLAYERS ", palette.borderMuted(), palette);
            List<LeaderboardService.PlayerRankEntry> top = state.getTopPlayers();
            for (int i = 0; i < top.size() && i + 3 < playersH; i++) {
                LeaderboardService.PlayerRankEntry p = top.get(i);
                String line = String.format("#%-2d %-16s Best: %-6d Wins: %-3d Played: %d",
                        p.rank(), p.playerName(), p.highestScore(), p.totalWins(), p.totalGamesPlayed());
                tg.setForegroundColor(i == 0 ? palette.secondaryAccent() : palette.textPrimary());
                tg.putString(x + 2, playersY + 2 + i, MenuComponent.padRight(line, width - 4));
            }
        }
    }

    private void renderSettings(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            TerminalSize terminalSize,
            LauncherState state,
            ThemePalette palette
    ) {
        int row = y;
        boolean contentFocused = state.getFocusPane() == LauncherState.FocusPane.CONTENT;

        // Interactive Settings Box
        int settingsHeight = 9;
        if (row + settingsHeight <= y + height) {
            MenuComponent.drawBox(
                    tg, x, row, width, settingsHeight,
                    " PREFERENCES (PERSISTED) ",
                    contentFocused ? palette.primaryAccent() : palette.borderMuted(),
                    palette
            );

            renderSettingRow(tg, x + 2, row + 2, width - 4,
                    "Theme Selection", "< " + state.getCurrentThemeName() + " >",
                    contentFocused && state.getSelectedSettingIndex() == 0, palette);

            renderSettingRow(tg, x + 2, row + 4, width - 4,
                    "UI Animations", state.isAnimationsEnabled() ? "[ ON  ]" : "[ OFF ]",
                    contentFocused && state.getSelectedSettingIndex() == 1, palette);

            renderSettingRow(tg, x + 2, row + 6, width - 4,
                    "Sound (Placeholder)", state.isSoundEnabled() ? "[ ON  ]" : "[ OFF ]",
                    contentFocused && state.getSelectedSettingIndex() == 2, palette);

            row += settingsHeight + 1;
        }

        // Terminal Info Box
        int infoHeight = Math.min(8, y + height - row);
        if (infoHeight >= 5) {
            MenuComponent.drawBox(tg, x, row, width, infoHeight, " TERMINAL INFORMATION ", palette.borderMuted(), palette);
            String termEnv = System.getenv("TERM");
            if (termEnv == null || termEnv.isBlank()) {
                termEnv = "unknown";
            }
            renderKeyValue(tg, x + 2, row + 2, "Terminal Size :", terminalSize.getColumns() + " x " + terminalSize.getRows(), palette.secondaryAccent(), palette);
            renderKeyValue(tg, x + 2, row + 3, "TERM Variable :", termEnv, palette.textPrimary(), palette);
            if (infoHeight >= 6) {
                renderKeyValue(tg, x + 2, row + 4, "Java Runtime  :", System.getProperty("java.version"), palette.primaryAccent(), palette);
            }
            if (infoHeight >= 7) {
                renderKeyValue(tg, x + 2, row + 5, "Encoding      :", Charset.defaultCharset().displayName(), palette.textMuted(), palette);
            }
        }
    }

    private String formatDuration(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private void renderExitPreview(TextGraphics tg, int x, int y, int width, int height, ThemePalette palette) {
        int boxHeight = Math.min(6, height);
        if (boxHeight < 4) return;
        MenuComponent.drawBox(tg, x, y, width, boxHeight, " EXIT PIXEL ", palette.badgeWarning(), palette);
        tg.setForegroundColor(palette.textPrimary());
        tg.putString(x + 2, y + 2, "Press [Enter] to restore the terminal and exit PIXEL.");
        tg.setForegroundColor(palette.textMuted());
        tg.putString(x + 2, y + 3, "Or press [↑/↓] or [Esc] to return to another section.");
    }

    private void renderUnavailableGameModal(
            TextGraphics tg,
            int screenWidth,
            int screenHeight,
            GameEntry game,
            ThemePalette palette
    ) {
        int modalW = Math.min(60, screenWidth - 6);
        int modalH = 10;
        int modalX = (screenWidth - modalW) / 2;
        int modalY = (screenHeight - modalH) / 2;

        MenuComponent.drawBox(tg, modalX, modalY, modalW, modalH, " COMING SOON ", palette.badgeWarning(), palette);

        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(palette.primaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(modalX + 3, modalY + 2, game.name() + " (" + game.category() + ")");
        tg.disableModifiers(SGR.BOLD);

        tg.setForegroundColor(palette.textMuted());
        tg.putString(modalX + 3, modalY + 3, "Game ID: " + game.id() + "  •  Status: " + game.status().getLabel());

        tg.setForegroundColor(palette.textPrimary());
        tg.putString(modalX + 3, modalY + 5, "This title is not yet implemented in Phase 1.");

        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(modalX + 3, modalY + 7, "Press [Enter] or [Esc] to return to the catalog.");
        tg.disableModifiers(SGR.BOLD);
    }

    private void renderModeSelectionModal(
            TextGraphics tg,
            int screenWidth,
            int screenHeight,
            LauncherState state,
            ThemePalette palette
    ) {
        GameEntry game = state.getModeSelectionGame();
        List<GameMode> options = state.getModeSelectionOptions();
        int modalW = Math.min(54, screenWidth - 6);
        int modalH = Math.min(12, 7 + options.size());
        int modalX = (screenWidth - modalW) / 2;
        int modalY = (screenHeight - modalH) / 2;

        MenuComponent.drawBox(tg, modalX, modalY, modalW, modalH, " SELECT GAME MODE ", palette.primaryAccent(), palette);

        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(modalX + 3, modalY + 2, game.name());
        tg.disableModifiers(SGR.BOLD);

        for (int i = 0; i < options.size(); i++) {
            int row = modalY + 4 + i;
            if (row >= modalY + modalH - 2) {
                break;
            }
            boolean selected = (i == state.getSelectedModeIndex());
            if (selected) {
                tg.setBackgroundColor(palette.selectionBackground());
                tg.setForegroundColor(palette.selectionForeground());
                tg.enableModifiers(SGR.BOLD);
                tg.putString(modalX + 3, row, MenuComponent.padRight(" ▸ " + options.get(i).getDisplayName(), modalW - 6));
                tg.disableModifiers(SGR.BOLD);
                tg.setBackgroundColor(palette.background());
            } else {
                tg.setBackgroundColor(palette.background());
                tg.setForegroundColor(palette.textPrimary());
                tg.putString(modalX + 4, row, options.get(i).getDisplayName());
            }
        }

        tg.setForegroundColor(palette.textMuted());
        tg.putString(modalX + 3, modalY + modalH - 2, "[↑↓] Choose  [Enter] Start  [Esc] Cancel");
    }

    private void renderProfileModal(
            TextGraphics tg,
            int screenWidth,
            int screenHeight,
            LauncherState state,
            ThemePalette palette
    ) {
        int modalW = Math.min(54, screenWidth - 6);
        int modalH = 8;
        int modalX = (screenWidth - modalW) / 2;
        int modalY = (screenHeight - modalH) / 2;

        LauncherState.ProfileModalMode mode = state.getProfileModalMode();
        String title = switch (mode) {
            case CREATE -> " CREATE PROFILE ";
            case RENAME -> " RENAME PROFILE ";
            case CONFIRM_DELETE -> " DELETE PROFILE? ";
            default -> " PROFILE ";
        };
        MenuComponent.drawBox(tg, modalX, modalY, modalW, modalH, title, palette.primaryAccent(), palette);
        tg.setBackgroundColor(palette.background());

        if (mode == LauncherState.ProfileModalMode.CONFIRM_DELETE) {
            String target = state.getProfiles().isEmpty()
                    ? ""
                    : state.getProfiles().get(state.getSelectedProfileIndex()).getName();
            tg.setForegroundColor(palette.badgeWarning());
            tg.putString(modalX + 3, modalY + 2, "Delete profile '" + target + "' and all its data?");
            tg.setForegroundColor(palette.textMuted());
            tg.putString(modalX + 3, modalY + 5, "[Y / Enter] Confirm   [N / Esc] Cancel");
        } else {
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(modalX + 3, modalY + 2, "Name: " + state.getProfileInputBuffer() + "_");
            tg.setForegroundColor(palette.textMuted());
            tg.putString(modalX + 3, modalY + 5, "[Enter] Save   [Esc] Cancel");
        }
    }

    private void renderAchievementNotificationModal(
            TextGraphics tg,
            int screenWidth,
            int screenHeight,
            List<AchievementNotification> notifications,
            ThemePalette palette
    ) {
        int modalW = Math.min(58, screenWidth - 6);
        int modalH = Math.min(12, 6 + notifications.size() * 2);
        int modalX = (screenWidth - modalW) / 2;
        int modalY = (screenHeight - modalH) / 2;

        MenuComponent.drawBox(tg, modalX, modalY, modalW, modalH, " ★ ACHIEVEMENT UNLOCKED! ", palette.primaryAccent(), palette);
        tg.setBackgroundColor(palette.background());

        for (int i = 0; i < notifications.size() && (modalY + 2 + i * 2) < modalY + modalH - 2; i++) {
            AchievementNotification n = notifications.get(i);
            tg.setForegroundColor(palette.badgeWarning());
            tg.putString(modalX + 3, modalY + 2 + i * 2, MenuComponent.padRight("★ " + n.title() + " — " + n.description(), modalW - 6));
        }
        tg.setForegroundColor(palette.secondaryAccent());
        tg.putString(modalX + 3, modalY + modalH - 2, "Press [Enter] or [Esc] to continue");
    }

    private void renderKeyValue(
            TextGraphics tg,
            int x,
            int y,
            String key,
            String value,
            com.googlecode.lanterna.TextColor valueColor,
            ThemePalette palette
    ) {
        tg.setForegroundColor(palette.textMuted());
        tg.putString(x, y, key + " ");
        tg.setForegroundColor(valueColor);
        tg.putString(x + key.length() + 1, y, value);
    }

    private void renderSettingRow(
            TextGraphics tg,
            int x,
            int y,
            int width,
            String label,
            String value,
            boolean selected,
            ThemePalette palette
    ) {
        if (selected) {
            tg.setBackgroundColor(palette.selectionBackground());
            tg.setForegroundColor(palette.selectionForeground());
            tg.enableModifiers(SGR.BOLD);
            String rowText = String.format(" ▸ %-24s %s", label, value);
            tg.putString(x, y, MenuComponent.padRight(rowText, width));
            tg.disableModifiers(SGR.BOLD);
            tg.setBackgroundColor(palette.background());
        } else {
            tg.setBackgroundColor(palette.background());
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(x + 2, y, label);
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(x + 28, y, value);
        }
    }
}
