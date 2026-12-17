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
 * Lanterna-backed implementation of GameRenderer, isolating games from Lanterna APIs.
 */
public class LanternaGameRenderer implements GameRenderer {

    private final Screen screen;
    private final ThemePalette palette;

    public LanternaGameRenderer(Screen screen, String themeName) {
        this.screen = Objects.requireNonNull(screen, "screen must not be null");
        this.palette = ThemePalette.forTheme(themeName);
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
        tg.setBackgroundColor(palette.background());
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
        tg.setBackgroundColor(palette.background());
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
        tg.setBackgroundColor(mapColor(background, palette.background()));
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
        return switch (color) {
            case BLACK -> TextColor.ANSI.BLACK;
            case WHITE -> TextColor.ANSI.WHITE_BRIGHT;
            case GRAY -> TextColor.ANSI.BLACK_BRIGHT;
            case GREEN -> TextColor.ANSI.GREEN;
            case BRIGHT_GREEN -> TextColor.ANSI.GREEN_BRIGHT;
            case CYAN -> TextColor.ANSI.CYAN;
            case BRIGHT_CYAN -> TextColor.ANSI.CYAN_BRIGHT;
            case YELLOW -> TextColor.ANSI.YELLOW_BRIGHT;
            case RED -> TextColor.ANSI.RED_BRIGHT;
            case BLUE -> TextColor.ANSI.BLUE_BRIGHT;
            case MAGENTA -> TextColor.ANSI.MAGENTA_BRIGHT;
            case DEFAULT -> fallback;
        };
    }
}
