package com.pixel.games.roguelikearena;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

import java.util.List;

/**
 * Renders the Roguelike Arena grid, stats, combat log, inventory, and overlays via GameRenderer.
 */
public class ArenaRenderer {

    public void render(GameRenderer renderer, ArenaEngine engine) {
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

        // Arena Grid
        renderer.drawBox(startX, startY, gridBoxW, gridBoxH, " ROGUELIKE ARENA — WAVE " + engine.getCurrentWave() + " ", GameColor.BRIGHT_CYAN);
        int ox = startX + 1;
        int oy = startY + 1;

        for (int y = 0; y < engine.getHeight(); y++) {
            for (int x = 0; x < engine.getWidth(); x++) {
                renderer.drawText(ox + x, oy + y, ".", GameColor.GRAY);
            }
        }

        for (Enemy enemy : engine.getEnemies()) {
            if (enemy.isAlive()) {
                renderer.drawText(ox + enemy.getX(), oy + enemy.getY(), enemy.getType().getSymbol(), enemy.getType().getColor());
            }
        }

        Player p = engine.getPlayer();
        renderer.drawText(ox + p.getX(), oy + p.getY(), "@", GameColor.BRIGHT_GREEN);

        // Side Stats Panel
        if (startX + gridBoxW + 2 + sideW <= screenW) {
            int sx = startX + gridBoxW + 2;
            renderer.drawBox(sx, startY, sideW, 9, " HERO STATUS ", GameColor.BRIGHT_GREEN);
            renderer.drawText(sx + 2, startY + 2, "HP     : " + p.getHp() + "/" + p.getMaxHp() + "  DEF:" + p.getDefense(), GameColor.RED);
            renderer.drawText(sx + 2, startY + 3, "Stamina: " + p.getStamina() + "/" + p.getMaxStamina(), GameColor.BRIGHT_CYAN);
            renderer.drawText(sx + 2, startY + 4, "Level  : " + p.getLevel() + " (XP " + p.getXp() + "/" + p.getXpToNextLevel() + ")", GameColor.YELLOW);
            renderer.drawText(sx + 2, startY + 5, "Weapon : " + p.getWeapon().name(), GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 6, "Score  : " + engine.getScore() + "  Kills:" + engine.getEnemiesDefeated(), GameColor.BRIGHT_GREEN);
            if (!engine.getLastLootNotice().isEmpty()) {
                renderer.drawText(sx + 2, startY + 7, truncate(engine.getLastLootNotice(), sideW - 4), GameColor.YELLOW);
            }

            renderer.drawBox(sx, startY + 10, sideW, 6, " CONTROLS ", GameColor.GRAY);
            renderer.drawText(sx + 2, startY + 11, "[WASD/Arrows] Move/Bump", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 12, "[Space] Strike  [E] Whirlwind", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 13, "[I] Inventory   [P] Pause", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 14, "[R] Restart     [Esc] Exit", GameColor.WHITE);
        }

        // Combat Log below grid
        int logY = startY + gridBoxH;
        int logW = Math.min(screenW - startX - 1, gridBoxW + 2 + sideW);
        renderer.drawBox(startX, logY, logW, 7, " COMBAT LOG ", GameColor.GRAY);
        List<String> logs = engine.getCombatLog();
        for (int i = 0; i < logs.size() && i < 5; i++) {
            renderer.drawText(startX + 2, logY + 1 + i, truncate(logs.get(i), logW - 4),
                    i == 0 ? GameColor.BRIGHT_CYAN : GameColor.WHITE);
        }

        // Overlays
        if (engine.isInventoryOpen()) {
            renderInventoryModal(renderer, screenW, screenH, engine);
        } else if (engine.isPaused() && !engine.getResult().isTerminal()) {
            int mx = Math.max(1, (screenW - 34) / 2);
            int my = Math.max(1, (screenH - 5) / 2);
            renderer.drawBox(mx, my, 34, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.getResult().isTerminal()) {
            int mx = Math.max(1, (screenW - 42) / 2);
            int my = Math.max(1, (screenH - 7) / 2);
            String title = engine.getResult() == GameResult.VICTORY ? " VICTORY! " : " GAME OVER ";
            GameColor border = engine.getResult() == GameResult.VICTORY ? GameColor.BRIGHT_GREEN : GameColor.RED;
            renderer.drawBox(mx, my, 42, 7, title, border);
            renderer.drawText(mx + 2, my + 2, "Wave Reached: " + engine.getCurrentWave() + "  Score: " + engine.getScore(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 4, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }

    private void renderInventoryModal(GameRenderer renderer, int screenW, int screenH, ArenaEngine engine) {
        List<Item> items = engine.getPlayer().getInventory();
        int mw = 44;
        int mh = Math.max(7, items.size() + 5);
        int mx = Math.max(1, (screenW - mw) / 2);
        int my = Math.max(1, (screenH - mh) / 2);
        renderer.drawBox(mx, my, mw, mh, " INVENTORY ", GameColor.YELLOW);

        if (items.isEmpty()) {
            renderer.drawText(mx + 3, my + 2, "Your pack is empty.", GameColor.GRAY);
        } else {
            for (int i = 0; i < items.size(); i++) {
                boolean sel = (i == engine.getSelectedInventoryIndex());
                renderer.drawText(mx + 3, my + 2 + i, (sel ? "▸ " : "  ") + items.get(i).name(),
                        sel ? GameColor.BRIGHT_GREEN : GameColor.WHITE);
            }
        }
        renderer.drawText(mx + 3, my + mh - 2, "[↑↓] Select  [Enter] Use  [I/Esc] Close", GameColor.CYAN);
    }

    private String truncate(String s, int max) {
        if (max <= 0) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
