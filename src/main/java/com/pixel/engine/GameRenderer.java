package com.pixel.engine;

/**
 * Terminal-agnostic rendering abstraction for PIXEL games.
 * Games use this interface instead of interacting with Lanterna directly.
 */
public interface GameRenderer {

    int getWidth();

    int getHeight();

    void clear();

    void clearRegion(int x, int y, int width, int height);

    void drawText(int x, int y, String text);

    void drawText(int x, int y, String text, GameColor foreground);

    void drawText(int x, int y, String text, GameColor foreground, GameColor background);

    void drawBox(int x, int y, int width, int height, String title, GameColor borderColor);

    void flush();

    default void drawChar(int x, int y, char ch, GameColor foreground) {
        drawText(x, y, String.valueOf(ch), foreground);
    }

    default void drawAsciiBox(int x, int y, int width, int height, String title, GameColor borderColor) {
        if (width < 4 || height < 3) {
            return;
        }
        String top = "+" + "-".repeat(width - 2) + "+";
        drawText(x, y, top, borderColor);
        if (title != null && !title.isEmpty() && title.length() < width - 4) {
            drawText(x + 2, y, title, GameColor.WHITE);
        }
        for (int row = y + 1; row < y + height - 1; row++) {
            drawChar(x, row, '|', borderColor);
            drawChar(x + width - 1, row, '|', borderColor);
        }
        drawText(x, y + height - 1, top, borderColor);
    }

    default void drawProgressBar(
            int x,
            int y,
            int width,
            int current,
            int max,
            GameColor fillColor,
            GameColor emptyColor
    ) {
        int inner = Math.max(2, width - 2);
        double ratio = max <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, (double) current / max));
        int filled = (int) Math.round(ratio * inner);
        drawChar(x, y, '[', GameColor.WHITE);
        if (filled > 0) {
            drawText(x + 1, y, "=".repeat(filled), fillColor);
        }
        if (inner - filled > 0) {
            drawText(x + 1 + filled, y, "-".repeat(inner - filled), emptyColor);
        }
        drawChar(x + 1 + inner, y, ']', GameColor.WHITE);
    }
}
