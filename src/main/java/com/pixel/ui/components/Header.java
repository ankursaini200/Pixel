package com.pixel.ui.components;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.pixel.common.AppConstants;
import com.pixel.launcher.LauncherState;
import com.pixel.ui.ThemePalette;
import org.springframework.stereotype.Component;

/**
 * Renders the top application header bar with branding, version, animation indicator, and welcome text.
 */
@Component
public class Header {

    private static final String[] PULSE_FRAMES = {"◆", "◇", "◈", "◇"};

    public int getHeight() {
        return 3;
    }

    public void render(TextGraphics tg, int width, LauncherState state, ThemePalette palette) {
        String pulse = state.isAnimationsEnabled()
                ? PULSE_FRAMES[(int) (state.getAnimationFrame() % PULSE_FRAMES.length)]
                : "◆";

        // Top border
        tg.setBackgroundColor(palette.background());
        tg.setForegroundColor(palette.secondaryAccent());
        tg.putString(0, 0, "╭" + "─".repeat(Math.max(0, width - 2)) + "╮");

        // Middle bar
        tg.putString(0, 1, "│");
        tg.putString(width - 1, 1, "│");
        tg.setForegroundColor(palette.background());
        tg.putString(1, 1, " ".repeat(Math.max(0, width - 2)));

        tg.setForegroundColor(palette.primaryAccent());
        tg.enableModifiers(SGR.BOLD);
        String title = " " + pulse + " " + AppConstants.APP_NAME + " ";
        tg.putString(2, 1, title);
        tg.disableModifiers(SGR.BOLD);

        tg.setForegroundColor(palette.secondaryAccent());
        String versionTag = "[" + AppConstants.APP_VERSION + " • " + AppConstants.APP_PHASE + "]";
        tg.putString(2 + title.length(), 1, versionTag);

        // Right-aligned welcome message if space permits
        String welcome = AppConstants.WELCOME_MESSAGE;
        int rightStart = width - welcome.length() - 3;
        int minLeftEnd = 2 + title.length() + versionTag.length() + 2;
        if (rightStart > minLeftEnd) {
            tg.setForegroundColor(palette.textMuted());
            tg.putString(rightStart, 1, welcome);
        }

        // Bottom border of header
        tg.setForegroundColor(palette.secondaryAccent());
        tg.putString(0, 2, "╰" + "─".repeat(Math.max(0, width - 2)) + "╯");
    }
}
