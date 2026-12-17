package com.pixel.engine.ascii;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

import java.util.Map;
import java.util.Objects;

/**
 * Multi-color printable ASCII sprite supporting per-character foreground coloring.
 */
public final class AsciiSprite {

    private final String[] rows;
    private final String[] colorMasks;
    private final Map<Character, GameColor> colorLegend;

    public AsciiSprite(String[] rows, String[] colorMasks, Map<Character, GameColor> colorLegend) {
        this.rows = Objects.requireNonNull(rows, "rows must not be null");
        this.colorMasks = Objects.requireNonNull(colorMasks, "colorMasks must not be null");
        this.colorLegend = Objects.requireNonNull(colorLegend, "colorLegend must not be null");
    }

    public int getHeight() {
        return rows.length;
    }

    public int getWidth() {
        int max = 0;
        for (String row : rows) {
            if (row != null && row.length() > max) {
                max = row.length();
            }
        }
        return max;
    }

    public void render(GameRenderer renderer, int x, int y) {
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            String mask = r < colorMasks.length ? colorMasks[r] : "";
            if (row == null) {
                continue;
            }
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if (ch == ' ') {
                    continue;
                }
                char key = c < mask.length() ? mask.charAt(c) : ' ';
                GameColor color = colorLegend.getOrDefault(key, GameColor.WHITE);
                renderer.drawChar(x + c, y + r, ch, color);
            }
        }
    }
}
