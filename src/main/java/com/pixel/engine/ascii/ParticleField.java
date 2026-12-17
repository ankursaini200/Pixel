package com.pixel.engine.ascii;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

/**
 * Renders subtle, deterministic atmospheric ASCII background particles without blocking gameplay.
 */
public final class ParticleField {

    private static final char[] GLYPHS = {'.', ':', '*', '+', '-', ':'};
    private static final GameColor[] COLORS = {
            GameColor.DIM_BLUE,
            GameColor.DIM_CYAN,
            GameColor.DIM_PURPLE,
            GameColor.DIM_GRAY
    };

    private ParticleField() {
    }

    public static void render(GameRenderer renderer, int originX, int originY, int width, int height, long frame) {
        if (width <= 2 || height <= 2) {
            return;
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int hash = ((x * 73856093) ^ (y * 19349663) ^ (int) (frame * 83492791)) & 0x7fffffff;
                if (hash % 19 == 0) {
                    char glyph = GLYPHS[hash % GLYPHS.length];
                    GameColor color = COLORS[(hash / 7) % COLORS.length];
                    renderer.drawChar(originX + x, originY + y, glyph, color);
                }
            }
        }
    }
}
