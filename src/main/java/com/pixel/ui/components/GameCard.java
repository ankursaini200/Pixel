package com.pixel.ui.components;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.pixel.games.GameEntry;
import com.pixel.ui.ThemePalette;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders a single game catalog card inside the GAMES section.
 */
@Component
public class GameCard {

    public void render(
            TextGraphics tg,
            int x,
            int y,
            int width,
            int height,
            GameEntry game,
            boolean selected,
            ThemePalette palette
    ) {
        var borderColor = selected ? palette.primaryAccent() : palette.borderMuted();
        String title = selected ? " ▸ " + game.name() + " " : " " + game.name() + " ";
        MenuComponent.drawBox(tg, x, y, width, height, title, borderColor, palette);

        int innerWidth = Math.max(1, width - 4);
        int row = y + 1;

        // Category + Status badge
        if (row < y + height - 1) {
            tg.setBackgroundColor(palette.background());
            tg.setForegroundColor(palette.secondaryAccent());
            String meta = game.category().toUpperCase() + " • #" + game.id();
            String badge = "[" + game.status().getLabel() + "]";
            tg.putString(x + 2, row, MenuComponent.padRight(meta, Math.max(0, innerWidth - badge.length() - 1)));
            if (innerWidth > badge.length() + 2) {
                tg.setForegroundColor(game.isAvailable() ? palette.primaryAccent() : palette.badgeWarning());
                tg.enableModifiers(SGR.BOLD);
                tg.putString(x + width - 2 - badge.length(), row, badge);
                tg.disableModifiers(SGR.BOLD);
            }
            row++;
        }

        // Description wrapped to available lines
        List<String> lines = wrapText(game.description(), innerWidth);
        tg.setForegroundColor(selected ? palette.textPrimary() : palette.textMuted());
        for (int i = 0; i < lines.size() && row < y + height - 1; i++) {
            tg.putString(x + 2, row, lines.get(i));
            row++;
        }
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (maxWidth <= 0 || text == null || text.isEmpty()) {
            return lines;
        }
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.isEmpty()) {
                current.append(word);
            } else if (current.length() + 1 + word.length() <= maxWidth) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }
}
