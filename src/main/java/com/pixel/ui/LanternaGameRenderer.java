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
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Lanterna-backed GameRenderer with automatic 24-bit RGB / ANSI terminal capability detection
 * and per-frame caching of TextGraphics, terminal dimensions, and TextColor instances.
 */
public class LanternaGameRenderer implements GameRenderer {

    private static final String[] ASCII_CHAR_STRINGS = new String[128];

    static {
        for (int i = 0; i < ASCII_CHAR_STRINGS.length; i++) {
            ASCII_CHAR_STRINGS[i] = String.valueOf((char) i);
        }
    }

    private final Screen screen;
    private final ThemePalette palette;
    private final boolean trueColorSupported;
    private final TextColor defaultBackground;
    private final Map<GameColor, TextColor> colorCache;

    private TextGraphics frameGraphics;
    private int cachedWidth = -1;
    private int cachedHeight = -1;

    public LanternaGameRenderer(Screen screen, String themeName) {
        this.screen = Objects.requireNonNull(screen, "screen must not be null");
        this.palette = ThemePalette.forTheme(themeName);
        this.trueColorSupported = detectTrueColorSupport();
        this.defaultBackground = trueColorSupported ? new TextColor.RGB(4, 6, 12) : TextColor.ANSI.BLACK;
        this.colorCache = buildColorCache(trueColorSupported, palette);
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

    private TextGraphics ensureFrameGraphics() {
        if (frameGraphics == null) {
            TerminalSize size = screen.getTerminalSize();
            cachedWidth = size.getColumns();
            cachedHeight = size.getRows();
            frameGraphics = screen.newTextGraphics();
        }
        return frameGraphics;
    }

    @Override
    public int getWidth() {
        if (cachedWidth >= 0) {
            return cachedWidth;
        }
        return screen.getTerminalSize().getColumns();
    }

    @Override
    public int getHeight() {
        if (cachedHeight >= 0) {
            return cachedHeight;
        }
        return screen.getTerminalSize().getRows();
    }

    @Override
    public void clear() {
        screen.doResizeIfNecessary();
        TerminalSize size = screen.getTerminalSize();
        cachedWidth = size.getColumns();
        cachedHeight = size.getRows();
        frameGraphics = screen.newTextGraphics();
        frameGraphics.setBackgroundColor(defaultBackground);
        frameGraphics.setForegroundColor(palette.textPrimary());
        frameGraphics.fill(' ');
        screen.setCursorPosition(null);
    }

    @Override
    public void clearRegion(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        TextGraphics tg = ensureFrameGraphics();
        int startX = Math.max(0, x);
        int endX = Math.min(cachedWidth, x + width);
        if (startX >= endX) {
            return;
        }
        String blank = " ".repeat(endX - startX);
        tg.setBackgroundColor(defaultBackground);
        for (int row = Math.max(0, y); row < Math.min(cachedHeight, y + height); row++) {
            tg.putString(startX, row, blank);
        }
    }

    @Override
    public void drawChar(int x, int y, char ch, GameColor foreground) {
        String text = (ch < ASCII_CHAR_STRINGS.length) ? ASCII_CHAR_STRINGS[ch] : String.valueOf(ch);
        drawText(x, y, text, foreground, GameColor.DEFAULT);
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
        if (text == null || text.isEmpty()) {
            return;
        }
        TextGraphics tg = ensureFrameGraphics();
        if (y < 0 || y >= cachedHeight || x >= cachedWidth) {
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
        int available = cachedWidth - drawX;
        if (available <= 0) {
            return;
        }
        if (clipped.length() > available) {
            clipped = clipped.substring(0, available);
        }

        tg.setForegroundColor(mapColor(foreground, palette.textPrimary()));
        tg.setBackgroundColor(mapColor(background, defaultBackground));
        tg.putString(drawX, y, clipped);
    }

    @Override
    public void drawBox(int x, int y, int width, int height, String title, GameColor borderColor) {
        TextGraphics tg = ensureFrameGraphics();
        MenuComponent.drawBox(
                tg,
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
        frameGraphics = null;
        cachedWidth = -1;
        cachedHeight = -1;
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
        return colorCache.getOrDefault(color, fallback);
    }

    private static Map<GameColor, TextColor> buildColorCache(boolean trueColor, ThemePalette palette) {
        EnumMap<GameColor, TextColor> map = new EnumMap<>(GameColor.class);
        if (trueColor) {
            map.put(GameColor.BLACK, new TextColor.RGB(4, 6, 12));
            map.put(GameColor.WHITE, new TextColor.RGB(240, 248, 255));
            map.put(GameColor.GRAY, new TextColor.RGB(120, 130, 155));
            map.put(GameColor.GREEN, new TextColor.RGB(40, 200, 110));
            map.put(GameColor.BRIGHT_GREEN, new TextColor.RGB(60, 255, 140));
            map.put(GameColor.CYAN, new TextColor.RGB(0, 195, 220));
            map.put(GameColor.BRIGHT_CYAN, new TextColor.RGB(0, 255, 255));
            map.put(GameColor.YELLOW, new TextColor.RGB(255, 230, 70));
            map.put(GameColor.ORANGE, new TextColor.RGB(255, 155, 40));
            map.put(GameColor.RED, new TextColor.RGB(255, 70, 95));
            map.put(GameColor.BLUE, new TextColor.RGB(65, 130, 255));
            map.put(GameColor.BRIGHT_BLUE, new TextColor.RGB(95, 175, 255));
            map.put(GameColor.PURPLE, new TextColor.RGB(185, 85, 255));
            map.put(GameColor.MAGENTA, new TextColor.RGB(255, 65, 215));
            map.put(GameColor.DIM_BLUE, new TextColor.RGB(24, 48, 92));
            map.put(GameColor.DIM_CYAN, new TextColor.RGB(18, 68, 82));
            map.put(GameColor.DIM_PURPLE, new TextColor.RGB(58, 28, 88));
            map.put(GameColor.DIM_GRAY, new TextColor.RGB(40, 46, 62));
        } else {
            map.put(GameColor.BLACK, TextColor.ANSI.BLACK);
            map.put(GameColor.WHITE, TextColor.ANSI.WHITE_BRIGHT);
            map.put(GameColor.GRAY, TextColor.ANSI.BLACK_BRIGHT);
            map.put(GameColor.DIM_GRAY, TextColor.ANSI.BLACK_BRIGHT);
            map.put(GameColor.GREEN, TextColor.ANSI.GREEN);
            map.put(GameColor.BRIGHT_GREEN, TextColor.ANSI.GREEN_BRIGHT);
            map.put(GameColor.CYAN, TextColor.ANSI.CYAN);
            map.put(GameColor.DIM_CYAN, TextColor.ANSI.CYAN);
            map.put(GameColor.BRIGHT_CYAN, TextColor.ANSI.CYAN_BRIGHT);
            map.put(GameColor.YELLOW, TextColor.ANSI.YELLOW_BRIGHT);
            map.put(GameColor.ORANGE, TextColor.ANSI.YELLOW_BRIGHT);
            map.put(GameColor.RED, TextColor.ANSI.RED_BRIGHT);
            map.put(GameColor.BLUE, TextColor.ANSI.BLUE);
            map.put(GameColor.DIM_BLUE, TextColor.ANSI.BLUE);
            map.put(GameColor.BRIGHT_BLUE, TextColor.ANSI.BLUE_BRIGHT);
            map.put(GameColor.PURPLE, TextColor.ANSI.MAGENTA);
            map.put(GameColor.DIM_PURPLE, TextColor.ANSI.MAGENTA);
            map.put(GameColor.MAGENTA, TextColor.ANSI.MAGENTA_BRIGHT);
        }
        return map;
    }
}
