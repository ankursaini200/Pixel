package com.pixel.ui.components;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.pixel.launcher.LauncherMenu;
import com.pixel.launcher.LauncherState;
import com.pixel.ui.ThemePalette;
import org.springframework.stereotype.Component;

/**
 * Renders the left-hand navigation sidebar menu.
 */
@Component
public class MenuComponent {

    public void render(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            LauncherState state,
            ThemePalette palette
    ) {
        boolean sidebarFocused = state.getFocusPane() == LauncherState.FocusPane.SIDEBAR;
        var borderColor = sidebarFocused ? palette.primaryAccent() : palette.borderMuted();

        drawBox(tg, x, y, width, height, " MENU ", borderColor, palette);

        LauncherMenu[] items = LauncherMenu.values();
        int startRow = y + 2;
        int step = (height - 6 >= items.length * 2) ? 2 : 1;

        for (int i = 0; i < items.length; i++) {
            int row = startRow + (i * step);
            if (row >= y + height - 2) {
                break;
            }
            LauncherMenu item = items[i];
            boolean isSelected = (i == state.getSelectedMenuIndex());

            if (isSelected) {
                tg.setBackgroundColor(palette.selectionBackground());
                tg.setForegroundColor(palette.selectionForeground());
                tg.enableModifiers(SGR.BOLD);
                String line = String.format(" ▸ [%s] %-14s", item.getShortcut(), item.getLabel());
                tg.putString(x + 2, row, padRight(line, width - 4));
                tg.disableModifiers(SGR.BOLD);
                tg.setBackgroundColor(palette.background());
            } else {
                tg.setBackgroundColor(palette.background());
                tg.setForegroundColor(palette.secondaryAccent());
                tg.putString(x + 3, row, "[" + item.getShortcut() + "]");
                tg.setForegroundColor(item == LauncherMenu.EXIT ? palette.badgeWarning() : palette.textPrimary());
                tg.putString(x + 7, row, item.getLabel());
            }
        }

        // Subtle status footer inside sidebar
        int infoRow = y + height - 3;
        if (infoRow > startRow + items.length * step) {
            tg.setBackgroundColor(palette.background());
            tg.setForegroundColor(palette.borderMuted());
            tg.putString(x + 2, infoRow - 1, "─".repeat(Math.max(0, width - 4)));
            tg.setForegroundColor(palette.textMuted());
            String focusText = sidebarFocused ? "Focus: Sidebar" : "Focus: Content";
            tg.putString(x + 3, infoRow, padRight(focusText, width - 5));
        }
    }

    public static void drawBox(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            String title,
            com.googlecode.lanterna.TextColor borderColor,
            ThemePalette palette
    ) {
        if (width < 4 || height < 3) {
            return;
        }
        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(borderColor);

        String topBorder = "╭" + "─".repeat(width - 2) + "╮";
        tg.putString(x, y, topBorder);
        if (title != null && !title.isEmpty() && title.length() < width - 4) {
            tg.enableModifiers(SGR.BOLD);
            tg.putString(x + 2, y, title);
            tg.disableModifiers(SGR.BOLD);
        }

        String blank = " ".repeat(width - 2);
        for (int row = y + 1; row < y + height - 1; row++) {
            tg.setForegroundColor(borderColor);
            tg.putString(x, row, "│");
            tg.putString(x + width - 1, row, "│");
            tg.setForegroundColor(palette.textPrimary());
            tg.putString(x + 1, row, blank);
        }

        tg.setForegroundColor(borderColor);
        tg.putString(x, y + height - 1, "╰" + "─".repeat(width - 2) + "╯");
    }

    public static String padRight(String text, int length) {
        if (length <= 0) {
            return "";
        }
        if (text.length() >= length) {
            return text.substring(0, length);
        }
        return text + " ".repeat(length - text.length());
    }
}
