package com.pixel.ui.components;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.pixel.launcher.LauncherMenu;
import com.pixel.launcher.LauncherState;
import com.pixel.ui.ThemePalette;
import org.springframework.stereotype.Component;

/**
 * Renders the bottom navigation footer with contextual keyboard shortcuts.
 */
@Component
public class Footer {

    public int getHeight() {
        return 2;
    }

    public void render(TextGraphics tg, int width, int height, LauncherState state, ThemePalette palette) {
        int topRow = height - 2;
        int textRow = height - 1;

        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(palette.borderMuted());
        tg.putString(0, topRow, "─".repeat(width));

        tg.putString(0, textRow, " ".repeat(width));

        String shortcuts = resolveShortcuts(state);
        if (shortcuts.length() > width - 2) {
            shortcuts = shortcuts.substring(0, Math.max(0, width - 5)) + "...";
        }

        tg.setForegroundColor(palette.secondaryAccent());
        tg.enableModifiers(SGR.BOLD);
        tg.putString(2, textRow, "KEYS:");
        tg.disableModifiers(SGR.BOLD);

        tg.setForegroundColor(palette.textMuted());
        tg.putString(8, textRow, shortcuts);
    }

    private String resolveShortcuts(LauncherState state) {
        if (state.hasUnavailableGameNotice()) {
            return "[Enter/Esc] Close Notice";
        }
        if (state.getFocusPane() == LauncherState.FocusPane.CONTENT) {
            if (state.getActiveSection() == LauncherMenu.GAMES) {
                return "[↑↓←→] Select Game  [Enter] Launch  [Tab/Esc] Back to Menu  [q] Quit";
            }
            if (state.getActiveSection() == LauncherMenu.SETTINGS) {
                return "[↑↓] Select Option  [Enter/←→] Change  [Tab/Esc] Back to Menu  [q] Quit";
            }
        }
        return "[↑↓] Navigate  [Enter] Select  [1-6] Jump  [Esc] Home  [q] Quit";
    }
}
