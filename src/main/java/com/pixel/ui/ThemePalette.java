package com.pixel.ui;

import com.googlecode.lanterna.TextColor;

/**
 * Color palette definitions for PIXEL's terminal UI themes.
 */
public record ThemePalette(
        TextColor background,
        TextColor primaryAccent,
        TextColor secondaryAccent,
        TextColor textPrimary,
        TextColor textMuted,
        TextColor borderMuted,
        TextColor badgeWarning,
        TextColor selectionBackground,
        TextColor selectionForeground
) {

    public static ThemePalette forTheme(String themeName) {
        if ("Cyber Cyan".equals(themeName)) {
            return new ThemePalette(
                    TextColor.ANSI.BLACK,
                    TextColor.ANSI.CYAN_BRIGHT,
                    TextColor.ANSI.GREEN_BRIGHT,
                    TextColor.ANSI.WHITE_BRIGHT,
                    TextColor.ANSI.WHITE,
                    TextColor.ANSI.BLACK_BRIGHT,
                    TextColor.ANSI.YELLOW_BRIGHT,
                    TextColor.ANSI.CYAN,
                    TextColor.ANSI.BLACK
            );
        }
        if ("Matrix Phosphor".equals(themeName)) {
            return new ThemePalette(
                    TextColor.ANSI.BLACK,
                    TextColor.ANSI.GREEN_BRIGHT,
                    TextColor.ANSI.GREEN,
                    TextColor.ANSI.GREEN_BRIGHT,
                    TextColor.ANSI.GREEN,
                    TextColor.ANSI.BLACK_BRIGHT,
                    TextColor.ANSI.YELLOW_BRIGHT,
                    TextColor.ANSI.GREEN,
                    TextColor.ANSI.BLACK
            );
        }
        // Default: Neon Arcade (dark background, neon green + cyan accents)
        return new ThemePalette(
                TextColor.ANSI.BLACK,
                TextColor.ANSI.GREEN_BRIGHT,
                TextColor.ANSI.CYAN_BRIGHT,
                TextColor.ANSI.WHITE_BRIGHT,
                TextColor.ANSI.WHITE,
                TextColor.ANSI.BLACK_BRIGHT,
                TextColor.ANSI.YELLOW_BRIGHT,
                TextColor.ANSI.GREEN_BRIGHT,
                TextColor.ANSI.BLACK
        );
    }
}
