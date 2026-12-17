package com.pixel.games.roguelikearena;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;

import java.util.List;

/**
 * Neon ASCII dungeon renderer for Roguelike Arena with atmospheric floor textures,
 * multi-color hero/enemy sprites, colored status bars, and combat log.
 */
public class ArenaRenderer {

    private long frameCounter = 0;

    public void render(GameRenderer renderer, ArenaEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        int gridBoxW = engine.getWidth() + 2;
        int gridBoxH = engine.getHeight() + 2;
        int sideW = 34;

        int startX = Math.max(1, (screenW - (gridBoxW + 2 + sideW)) / 2);
        int startY = Math.max(1, (screenH - (gridBoxH + 8)) / 2);

        if (screenW < gridBoxW + 4 || screenH < gridBoxH + 6) {
            renderer.drawText(2, 2, "Terminal too small for Roguelike Arena", GameColor.YELLOW);
            return;
        }

        // Arena Dungeon Grid
        renderer.drawAsciiBox(startX, startY, gridBoxW, gridBoxH, "=== ARENA WAVE " + engine.getCurrentWave() + " ===", GameColor.PURPLE);
        int ox = startX + 1;
        int oy = startY + 1;

        for (int y = 0; y < engine.getHeight(); y++) {
            for (int x = 0; x < engine.getWidth(); x++) {
                char tile = ((x + y) % 5 == 0) ? ':' : '.';
                renderer.drawChar(ox + x, oy + y, tile, GameColor.DIM_BLUE);
            }
        }
        ParticleField.render(renderer, ox, oy, engine.getWidth(), engine.getHeight(), frameCounter / 4);

        // Enemies with multi-color aura/weapon markers
        for (Enemy enemy : engine.getEnemies()) {
            if (!enemy.isAlive()) {
                continue;
            }
            int ex = ox + enemy.getX();
            int ey = oy + enemy.getY();
            renderer.drawChar(ex, ey, enemy.getType().getSymbol().charAt(0), enemy.getType().getColor());
            if (enemy.getType() == Enemy.Type.BOSS && ex + 1 < ox + engine.getWidth()) {
                renderer.drawChar(ex + 1, ey, '!', GameColor.YELLOW);
            }
        }

        // Hero '@' with bright cyan/white highlight
        Player p = engine.getPlayer();
        int px = ox + p.getX();
        int py = oy + p.getY();
        renderer.drawChar(px, py, '@', GameColor.WHITE);
        if (px + 1 < ox + engine.getWidth() && isCellEmptyOfEnemy(engine, p.getX() + 1, p.getY())) {
            renderer.drawChar(px + 1, py, '/', GameColor.BRIGHT_CYAN);
        }

        // Side Stats Panel
        if (startX + gridBoxW + 2 + sideW <= screenW) {
            int sx = startX + gridBoxW + 2;
            renderer.drawAsciiBox(sx, startY, sideW, 11, " HERO HUD ", GameColor.BRIGHT_GREEN);
            renderer.drawText(sx + 2, startY + 2, "HP ", GameColor.RED);
            renderer.drawProgressBar(sx + 5, startY + 2, 16, p.getHp(), p.getMaxHp(), GameColor.RED, GameColor.DIM_GRAY);
            renderer.drawText(sx + 22, startY + 2, p.getHp() + "/" + p.getMaxHp(), GameColor.WHITE);

            renderer.drawText(sx + 2, startY + 3, "STM", GameColor.BRIGHT_CYAN);
            renderer.drawProgressBar(sx + 5, startY + 3, 16, p.getStamina(), p.getMaxStamina(), GameColor.BRIGHT_CYAN, GameColor.DIM_GRAY);
            renderer.drawText(sx + 22, startY + 3, p.getStamina() + "/" + p.getMaxStamina(), GameColor.WHITE);

            renderer.drawText(sx + 2, startY + 4, "LVL " + p.getLevel(), GameColor.YELLOW);
            renderer.drawProgressBar(sx + 9, startY + 4, 14, p.getXp(), p.getXpToNextLevel(), GameColor.YELLOW, GameColor.DIM_GRAY);

            renderer.drawText(sx + 2, startY + 6, "WEAPON: " + p.getWeapon().name(), GameColor.ORANGE);
            renderer.drawText(sx + 2, startY + 7, "DEF   : " + p.getDefense() + "   KILLS: " + engine.getEnemiesDefeated(), GameColor.BRIGHT_GREEN);
            renderer.drawText(sx + 2, startY + 8, "SCORE : " + engine.getScore(), GameColor.BRIGHT_CYAN);
            if (!engine.getLastLootNotice().isEmpty()) {
                renderer.drawText(sx + 2, startY + 9, truncate(engine.getLastLootNotice(), sideW - 4), GameColor.MAGENTA);
            }

            renderer.drawAsciiBox(sx, startY + 12, sideW, 6, " CONTROLS ", GameColor.DIM_CYAN);
            renderer.drawText(sx + 2, startY + 13, "[WASD/Arrows] Move/Bump", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 14, "[Space] Strike  [E] Whirlwind", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 15, "[H] Heal  [I] Bag  [P] Pause", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 16, "[R] Restart        [Esc] Exit", GameColor.WHITE);
        }

        // Combat Log below grid
        int logY = startY + gridBoxH;
        int logW = Math.min(screenW - startX - 1, gridBoxW + 2 + sideW);
        renderer.drawAsciiBox(startX, logY, logW, 7, " COMBAT LOG ", GameColor.DIM_PURPLE);
        List<String> logs = engine.getCombatLog();
        for (int i = 0; i < logs.size() && i < 5; i++) {
            renderer.drawText(startX + 2, logY + 1 + i, truncate(logs.get(i), logW - 4),
                    i == 0 ? GameColor.YELLOW : GameColor.GRAY);
        }

        // Overlays
        if (engine.isInventoryOpen()) {
            renderInventoryModal(renderer, screenW, screenH, engine);
        } else if (engine.isPaused() && !engine.getResult().isTerminal()) {
            int mx = Math.max(1, (screenW - 34) / 2);
            int my = Math.max(1, (screenH - 5) / 2);
            renderer.drawAsciiBox(mx, my, 34, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.getResult().isTerminal()) {
            int mx = Math.max(1, (screenW - 42) / 2);
            int my = Math.max(1, (screenH - 7) / 2);
            String title = engine.getResult() == GameResult.VICTORY ? " VICTORY! " : " GAME OVER ";
            GameColor border = engine.getResult() == GameResult.VICTORY ? GameColor.BRIGHT_GREEN : GameColor.RED;
            renderer.drawAsciiBox(mx, my, 42, 7, title, border);
            renderer.drawText(mx + 2, my + 2, "Wave Reached: " + engine.getCurrentWave() + "  Score: " + engine.getScore(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 4, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }

    private boolean isCellEmptyOfEnemy(ArenaEngine engine, int x, int y) {
        return engine.getEnemies().stream().noneMatch(e -> e.isAlive() && e.getX() == x && e.getY() == y);
    }

    private void renderInventoryModal(GameRenderer renderer, int screenW, int screenH, ArenaEngine engine) {
        List<Item> items = engine.getPlayer().getInventory();
        int mw = 44;
        int mh = Math.max(7, items.size() + 5);
        int mx = Math.max(1, (screenW - mw) / 2);
        int my = Math.max(1, (screenH - mh) / 2);
        renderer.drawAsciiBox(mx, my, mw, mh, " INVENTORY ", GameColor.YELLOW);

        if (items.isEmpty()) {
            renderer.drawText(mx + 3, my + 2, "Your pack is empty.", GameColor.GRAY);
        } else {
            for (int i = 0; i < items.size(); i++) {
                boolean sel = (i == engine.getSelectedInventoryIndex());
                renderer.drawText(mx + 3, my + 2 + i, (sel ? "> " : "  ") + items.get(i).name(),
                        sel ? GameColor.BRIGHT_GREEN : GameColor.WHITE);
            }
        }
        renderer.drawText(mx + 3, my + mh - 2, "[Up/Down] Select  [Enter] Use  [I/Esc] Close", GameColor.BRIGHT_CYAN);
    }

    private String truncate(String s, int max) {
        if (max <= 0) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }
}
