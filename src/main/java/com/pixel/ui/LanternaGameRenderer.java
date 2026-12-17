package com.pixel.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.ui.components.MenuComponent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Lanterna-backed GameRenderer with automatic 24-bit RGB / ANSI terminal capability detection.
 */
public class LanternaGameRenderer implements GameRenderer {

    private final Screen screen;
    private final ThemePalette palette;
    private final boolean trueColorSupported;

    public LanternaGameRenderer(Screen screen, String themeName) {
        this.screen = Objects.requireNonNull(screen, "screen must not be null");
        this.palette = ThemePalette.forTheme(themeName);
        this.trueColorSupported = detectTrueColorSupport();
    }

    public boolean isTrueColorSupported() {
        return trueColorSupported;
    }

    private static boolean detectTrueColorSupport() {
        String colorTerm = System.getenv("COLORTERM");
        if (colorTerm != null && (colorTerm.contains("truecolor") || colorTerm.contains("24bit"))) {
            return true;
        }
        String term = System.getenv("TERM");
        return term != null && (term.contains("256color") || term.contains("kitty") || term.contains("alacritty"));
    }

    @Override
    public int getWidth() {
        return screen.getTerminalSize().getColumns();
    }

    @Override
    public int getHeight() {
        return screen.getTerminalSize().getRows();
    }

    @Override
    public void clear() {
        screen.doResizeIfNecessary();
        TextGraphics tg = screen.newTextGraphics();
        tg.setBackgroundColor(trueColorSupported ? new TextColor.RGB(4, 6, 12) : TextColor.ANSI.BLACK);
        tg.setForegroundColor(palette.textPrimary());
        tg.fill(' ');
        screen.setCursorPosition(null);
    }

    @Override
    public void clearRegion(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        TerminalSize size = screen.getTerminalSize();
        int maxCols = size.getColumns();
        int maxRows = size.getRows();
        int startX = Math.max(0, x);
        int endX = Math.min(maxCols, x + width);
        if (startX >= endX) {
            return;
        }
        String blank = " ".repeat(endX - startX);
        TextGraphics tg = screen.newTextGraphics();
        tg.setBackgroundColor(trueColorSupported ? new TextColor.RGB(4, 6, 12) : TextColor.ANSI.BLACK);
        for (int row = Math.max(0, y); row < Math.min(maxRows, y + height); row++) {
            tg.putString(startX, row, blank);
        }
    }

    @Override
    public void drawText(int x, int y, String text) {
        drawText(x, y, text, GameColor.WHITE, GameColor.DEFAULT);
    }

    @Override
    public void drawText(int x, int y, String text, GameColor foreground) {
        drawText(x, y, text, foreground, GameColor.DEFAULT);
    }

    @Override
    public void drawText(int x, int y, String text, GameColor foreground, GameColor background) {
        if (text == null || text.isEmpty() || y < 0 || y >= getHeight() || x >= getWidth()) {
            return;
        }
        int drawX = x;
        String clipped = text;
        if (drawX < 0) {
            int skip = -drawX;
            if (skip >= clipped.length()) {
                return;
            }
            clipped = clipped.substring(skip);
            drawX = 0;
        }
        int available = getWidth() - drawX;
        if (available <= 0) {
            return;
        }
        if (clipped.length() > available) {
            clipped = clipped.substring(0, available);
        }

        TextGraphics tg = screen.newTextGraphics();
        tg.setForegroundColor(mapColor(foreground, palette.textPrimary()));
        TextColor bgFallback = trueColorSupported ? new TextColor.RGB(4, 6, 12) : TextColor.ANSI.BLACK;
        tg.setBackgroundColor(mapColor(background, bgFallback));
        tg.putString(drawX, y, clipped);
    }

    @Override
    public void drawBox(int x, int y, int width, int height, String title, GameColor borderColor) {
        MenuComponent.drawBox(
                screen.newTextGraphics(),
                x,
                y,
                width,
                height,
                title,
                mapColor(borderColor, palette.secondaryAccent()),
                palette
        );
    }

    @Override
    public void flush() {
        try {
            screen.refresh();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to refresh terminal screen", e);
        }
    }

    private TextColor mapColor(GameColor color, TextColor fallback) {
        if (color == null || color == GameColor.DEFAULT) {
            return fallback;
        }
        if (trueColorSupported) {
            return switch (color) {
                case BLACK -> new TextColor.RGB(4, 6, 12);
                case WHITE -> new TextColor.RGB(240, 248, 255);
                case GRAY -> new TextColor.RGB(120, 130, 155);
                case GREEN -> new TextColor.RGB(40, 200, 110);
                case BRIGHT_GREEN -> new TextColor.RGB(60, 255, 140);
                case CYAN -> new TextColor.RGB(0, 195, 220);
                case BRIGHT_CYAN -> new TextColor.RGB(0, 255, 255);
                case YELLOW -> new TextColor.RGB(255, 230, 70);
                case ORANGE -> new TextColor.RGB(255, 155, 40);
                case RED -> new TextColor.RGB(255, 70, 95);
                case BLUE -> new TextColor.RGB(65, 130, 255);
                case BRIGHT_BLUE -> new TextColor.RGB(95, 175, 255);
                case PURPLE -> new TextColor.RGB(185, 85, 255);
                case MAGENTA -> new TextColor.RGB(255, 65, 215);
                case DIM_BLUE -> new TextColor.RGB(24, 48, 92);
                case DIM_CYAN -> new TextColor.RGB(18, 68, 82);
                case DIM_PURPLE -> new TextColor.RGB(58, 28, 88);
                case DIM_GRAY -> new TextColor.RGB(40, 46, 62);
                case DEFAULT -> fallback;
            };
        }
        return switch (color) {
            case BLACK -> TextColor.ANSI.BLACK;
            case WHITE -> TextColor.ANSI.WHITE_BRIGHT;
            case GRAY, DIM_GRAY -> TextColor.ANSI.BLACK_BRIGHT;
            case GREEN -> TextColor.ANSI.GREEN;
            case BRIGHT_GREEN -> TextColor.ANSI.GREEN_BRIGHT;
            case CYAN, DIM_CYAN -> TextColor.ANSI.CYAN;
            case BRIGHT_CYAN -> TextColor.ANSI.CYAN_BRIGHT;
            case YELLOW, ORANGE -> TextColor.ANSI.YELLOW_BRIGHT;
            case RED -> TextColor.ANSI.RED_BRIGHT;
            case BLUE, DIM_BLUE -> TextColor.ANSI.BLUE;
            case BRIGHT_BLUE -> TextColor.ANSI.BLUE_BRIGHT;
            case PURPLE, DIM_PURPLE -> TextColor.ANSI.MAGENTA;
            case MAGENTA -> TextColor.ANSI.MAGENTA_BRIGHT;
            case DEFAULT -> fallback;
        };
    }
}
