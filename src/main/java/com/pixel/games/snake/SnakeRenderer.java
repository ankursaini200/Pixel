package com.pixel.games.snake;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

/**
 * Renders the Snake arena, score sidebar, controls, and pause/game-over overlays via GameRenderer.
 */
public class SnakeRenderer {

    private static final String HEAD_CHAR = "@";
    private static final String BODY_CHAR = "o";
    private static final String FOOD_CHAR = "*";

    public void render(GameRenderer renderer, SnakeEngine engine) {
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        int arenaBoxW = engine.getWidth() + 2;
        int arenaBoxH = engine.getHeight() + 2;
        int sidebarW = 28;

        int totalW = arenaBoxW + 2 + sidebarW;
        int startX = Math.max(1, (screenW - totalW) / 2);
        int startY = Math.max(1, (screenH - arenaBoxH - 2) / 2);

        if (screenW < arenaBoxW + 4 || screenH < arenaBoxH + 3) {
            renderer.drawText(2, 2, "Terminal too small for Snake (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least " + (arenaBoxW + 4) + "x" + (arenaBoxH + 3), GameColor.GRAY);
            return;
        }

        // Arena border
        renderer.drawBox(startX, startY, arenaBoxW, arenaBoxH, " SNAKE ARENA ", GameColor.BRIGHT_GREEN);

        int originX = startX + 1;
        int originY = startY + 1;

        // Draw Food
        Position foodPos = engine.getFood().getPosition();
        renderer.drawText(originX + foodPos.x(), originY + foodPos.y(), FOOD_CHAR, GameColor.RED);

        // Draw Snake segments
        Position head = engine.getSnake().getHead();
        for (Position seg : engine.getSnake().getSegments()) {
            if (seg.equals(head)) {
                renderer.drawText(originX + seg.x(), originY + seg.y(), HEAD_CHAR, GameColor.BRIGHT_GREEN);
            } else {
                renderer.drawText(originX + seg.x(), originY + seg.y(), BODY_CHAR, GameColor.GREEN);
            }
        }

        // Score & Status Sidebar (if enough horizontal space)
        if (startX + arenaBoxW + 2 + sidebarW <= screenW) {
            int sideX = startX + arenaBoxW + 2;
            renderer.drawBox(sideX, startY, sidebarW, 8, " SCOREBOARD ", GameColor.BRIGHT_CYAN);
            renderer.drawText(sideX + 2, startY + 2, "Score      : " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(sideX + 2, startY + 3, "High Score : " + engine.getHighScore(), GameColor.YELLOW);
            renderer.drawText(sideX + 2, startY + 4, "Length     : " + engine.getSnake().length(), GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 5, "Tick Speed : " + engine.getCurrentTickIntervalMs() + "ms", GameColor.CYAN);

            String stateLabel = engine.isGameOver() ? "GAME OVER" : (engine.isPaused() ? "PAUSED" : "RUNNING");
            GameColor stateColor = engine.isGameOver() ? GameColor.RED : (engine.isPaused() ? GameColor.YELLOW : GameColor.BRIGHT_GREEN);
            renderer.drawText(sideX + 2, startY + 6, "Status     : " + stateLabel, stateColor);

            int ctrlY = startY + 9;
            if (ctrlY + 8 <= startY + arenaBoxH) {
                renderer.drawBox(sideX, ctrlY, sidebarW, 9, " CONTROLS ", GameColor.GRAY);
                renderer.drawText(sideX + 2, ctrlY + 2, "[Arrows/WASD] Move", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 3, "[P]           Pause", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 4, "[R]           Restart", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 5, "[Esc / Q]     Exit", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 7, "@ Head  o Body  * Food", GameColor.GRAY);
            }
        } else {
            renderer.drawText(startX, startY + arenaBoxH,
                    "Score: " + engine.getScore() + "  Best: " + engine.getHighScore() + "  [P]ause [R]estart [Esc]Exit",
                    GameColor.BRIGHT_CYAN);
        }

        // Overlays
        if (engine.isPaused() && !engine.isGameOver()) {
            int modalW = Math.min(34, arenaBoxW - 2);
            int modalX = startX + (arenaBoxW - modalW) / 2;
            int modalY = startY + (arenaBoxH - 5) / 2;
            renderer.drawBox(modalX, modalY, modalW, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.isGameOver()) {
            int modalW = Math.min(36, arenaBoxW);
            int modalX = startX + (arenaBoxW - modalW) / 2;
            int modalY = startY + (arenaBoxH - 7) / 2;
            renderer.drawBox(modalX, modalY, modalW, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(modalX + 2, modalY + 2, engine.getGameOverReason(), GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 3, "Final Score: " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(modalX + 2, modalY + 5, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }
}
