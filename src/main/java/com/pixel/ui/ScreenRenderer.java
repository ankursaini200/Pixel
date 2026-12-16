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

        if (state.hasUnavailableGameNotice()) {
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
            case STATISTICS -> renderStatistics(tg, x + 2, y + 2, width - 4, height - 4, palette);
            case ACHIEVEMENTS -> renderAchievements(tg, x + 2, y + 2, width - 4, height - 4, palette);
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
            MenuComponent.drawBox(tg, rightX, row, rightW, boxHeight, " PLAYER ", palette.borderMuted(), palette);
            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 1, "Profile:");
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(rightX + 11, row + 1, MenuComponent.padRight("GUEST_01", rightValMax));

            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 2, "Rank:");
            tg.setForegroundColor(palette.secondaryAccent());
            tg.putString(rightX + 11, row + 2, MenuComponent.padRight("ROOKIE", rightValMax));

            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightX + 2, row + 3, "Status:");
            tg.setForegroundColor(palette.primaryAccent());
            tg.putString(rightX + 11, row + 3, MenuComponent.padRight("● ONLINE", rightValMax));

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
                tg.putString(x + 2, row + 2, "Tip: Open [2] GAMES to preview the 6 upcoming arcade titles.");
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
        int cardHeight = Math.max(4, Math.min(6, (height - (rows - 1)) / rows));

        for (int i = 0; i < games.size(); i++) {
            int col = i % cols;
            int rowIdx = i / cols;
            int cardX = x + col * (cardWidth + gapX);
            int cardY = y + rowIdx * (cardHeight + 1);
            if (cardY + cardHeight > y + height) {
                break;
            }
            boolean isSelected = (i == state.getSelectedGameIndex());
            gameCard.render(tg, cardX, cardY, cardWidth, cardHeight, games.get(i), isSelected, palette);
        }
    }

    private void renderStatistics(TextGraphics tg, int x, int y, int width, int height, ThemePalette palette) {
        int row = y;
        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(x, row, "PLAYER METRICS (PHASE 1 PLACEHOLDER)");
        tg.disableModifiers(SGR.BOLD);
        row += 2;

        int boxHeight = 8;
        if (row + boxHeight <= y + height) {
            MenuComponent.drawBox(tg, x, row, width, boxHeight, " OVERVIEW ", palette.borderMuted(), palette);
            renderKeyValue(tg, x + 2, row + 2, "Total Games Played :", "0", palette.primaryAccent(), palette);
            renderKeyValue(tg, x + 2, row + 3, "Highest Score      :", "0", palette.primaryAccent(), palette);
            renderKeyValue(tg, x + 2, row + 4, "Total Playtime     :", "00:00:00", palette.secondaryAccent(), palette);
            renderKeyValue(tg, x + 2, row + 5, "Favorite Game      :", "None yet", palette.textMuted(), palette);
            row += boxHeight + 1;
        }

        if (row < y + height) {
            tg.setForegroundColor(palette.textMuted());
            tg.putString(x, row, "Statistics will populate automatically once playable games are added.");
        }
    }

    private void renderAchievements(TextGraphics tg, int x, int y, int width, int height, ThemePalette palette) {
        int boxHeight = Math.min(9, height);
        if (boxHeight < 5) {
            return;
        }
        MenuComponent.drawBox(tg, x, y, width, boxHeight, " TROPHY CASE (0 UNLOCKED) ", palette.borderMuted(), palette);

        tg.setForegroundColor(palette.badgeWarning());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(x + 3, y + 2, "[ ★ ]  Empty Achievement Collection");
        tg.disableModifiers(SGR.BOLD);

        tg.setForegroundColor(palette.textMuted());
        tg.putString(x + 3, y + 4, "No achievements unlocked yet.");
        if (boxHeight >= 7) {
            tg.putString(x + 3, y + 5, "Complete challenges in Snake, Space Invaders, and more in future phases!");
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
        int settingsHeight = 7;
        if (row + settingsHeight <= y + height) {
            MenuComponent.drawBox(
                    tg, x, row, width, settingsHeight,
                    " PREFERENCES ",
                    contentFocused ? palette.primaryAccent() : palette.borderMuted(),
                    palette
            );

            // Row 0: Theme
            boolean themeSelected = contentFocused && state.getSelectedSettingIndex() == 0;
            renderSettingRow(
                    tg, x + 2, row + 2, width - 4,
                    "Theme Selection",
                    "< " + state.getCurrentThemeName() + " >",
                    themeSelected,
                    palette
            );

            // Row 1: Animations
            boolean animSelected = contentFocused && state.getSelectedSettingIndex() == 1;
            String animValue = state.isAnimationsEnabled() ? "[ ON  ]" : "[ OFF ]";
            renderSettingRow(
                    tg, x + 2, row + 4, width - 4,
                    "UI Animations",
                    animValue,
                    animSelected,
                    palette
            );

            row += settingsHeight + 1;
        }

        // Terminal Info Box
        int infoHeight = Math.min(9, y + height - row);
        if (infoHeight >= 6) {
            MenuComponent.drawBox(tg, x, row, width, infoHeight, " TERMINAL INFORMATION ", palette.borderMuted(), palette);
            String termEnv = System.getenv("TERM");
            if (termEnv == null || termEnv.isBlank()) {
                termEnv = "unknown";
            }
            renderKeyValue(tg, x + 2, row + 2, "Terminal Size :", terminalSize.getColumns() + " x " + terminalSize.getRows(), palette.secondaryAccent(), palette);
            renderKeyValue(tg, x + 2, row + 3, "TERM Variable :", termEnv, palette.textPrimary(), palette);
            renderKeyValue(tg, x + 2, row + 4, "OS / Arch     :", System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")", palette.textPrimary(), palette);
            if (infoHeight >= 7) {
                renderKeyValue(tg, x + 2, row + 5, "Java Runtime  :", System.getProperty("java.version"), palette.primaryAccent(), palette);
            }
            if (infoHeight >= 8) {
                renderKeyValue(tg, x + 2, row + 6, "Encoding      :", Charset.defaultCharset().displayName(), palette.textMuted(), palette);
            }
        }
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
