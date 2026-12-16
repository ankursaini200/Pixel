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
}
