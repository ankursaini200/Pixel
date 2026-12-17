package com.pixel.games.snake;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;

/**
 * Neon ASCII arcade renderer for Snake with multi-color head/body, animated food, and particle backdrop.
 */
public class SnakeRenderer {

    private long frameCounter = 0;

    public void render(GameRenderer renderer, SnakeEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        int arenaBoxW = engine.getWidth() + 2;
        int arenaBoxH = engine.getHeight() + 2;
        int sidebarW = 30;

        int totalW = arenaBoxW + 2 + sidebarW;
        int startX = Math.max(1, (screenW - totalW) / 2);
        int startY = Math.max(1, (screenH - arenaBoxH - 2) / 2);

        if (screenW < arenaBoxW + 4 || screenH < arenaBoxH + 3) {
            renderer.drawText(2, 2, "Terminal too small for Snake (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least " + (arenaBoxW + 4) + "x" + (arenaBoxH + 3), GameColor.GRAY);
            return;
        }

        // Pure ASCII Neon Border
        renderer.drawAsciiBox(startX, startY, arenaBoxW, arenaBoxH, "=== SNAKE ===", GameColor.BRIGHT_CYAN);

        int originX = startX + 1;
        int originY = startY + 1;

        // Atmospheric dark background particles
        ParticleField.render(renderer, originX, originY, engine.getWidth(), engine.getHeight(), frameCounter / 4);

        // Animated multi-color Food + spark aura
        Position foodPos = engine.getFood().getPosition();
        boolean pulse = (frameCounter / 3) % 2 == 0;
        renderer.drawChar(originX + foodPos.x(), originY + foodPos.y(), pulse ? '$' : '*', pulse ? GameColor.YELLOW : GameColor.MAGENTA);
        if (foodPos.x() > 0) {
            renderer.drawChar(originX + foodPos.x() - 1, originY + foodPos.y(), pulse ? ':' : '.', GameColor.ORANGE);
        }
        if (foodPos.x() + 1 < engine.getWidth()) {
            renderer.drawChar(originX + foodPos.x() + 1, originY + foodPos.y(), pulse ? ':' : '.', GameColor.ORANGE);
        }

        // Multi-color Snake Body & Head
        Position head = engine.getSnake().getHead();
        Direction dir = engine.getSnake().getDirection();
        int idx = 0;
        for (Position seg : engine.getSnake().getSegments()) {
            if (seg.equals(head)) {
                renderSnakeHead(renderer, originX + seg.x(), originY + seg.y(), dir, pulse);
            } else {
                char bodyChar = (idx % 3 == 0) ? '#' : ((idx % 2 == 0) ? 'O' : 'o');
                GameColor bodyColor = switch (idx % 4) {
                    case 0 -> GameColor.BRIGHT_CYAN;
                    case 1 -> GameColor.BRIGHT_GREEN;
                    case 2 -> GameColor.GREEN;
                    default -> GameColor.PURPLE;
                };
                renderer.drawChar(originX + seg.x(), originY + seg.y(), bodyChar, bodyColor);
            }
            idx++;
        }

        // Score & Speed Sidebar
        if (startX + arenaBoxW + 2 + sidebarW <= screenW) {
            int sideX = startX + arenaBoxW + 2;
            renderer.drawAsciiBox(sideX, startY, sidebarW, 10, " HUD ", GameColor.PURPLE);
            renderer.drawText(sideX + 2, startY + 2, "SCORE   : " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(sideX + 2, startY + 3, "HI-SCORE: " + engine.getHighScore(), GameColor.YELLOW);
            renderer.drawText(sideX + 2, startY + 4, "LENGTH  : " + engine.getSnake().length(), GameColor.BRIGHT_CYAN);
            renderer.drawText(sideX + 2, startY + 5, "SPEED   :", GameColor.WHITE);
            int speedPct = SnakeConfig.BASE_TICK_INTERVAL_MS - engine.getCurrentTickIntervalMs();
            int maxGain = SnakeConfig.BASE_TICK_INTERVAL_MS - SnakeConfig.MIN_TICK_INTERVAL_MS;
            renderer.drawProgressBar(sideX + 12, startY + 5, 14, speedPct, maxGain, GameColor.MAGENTA, GameColor.DIM_GRAY);

            String stateLabel = engine.isGameOver() ? "GAME OVER" : (engine.isPaused() ? "PAUSED" : "RUNNING");
            GameColor stateColor = engine.isGameOver() ? GameColor.RED : (engine.isPaused() ? GameColor.YELLOW : GameColor.BRIGHT_GREEN);
            renderer.drawText(sideX + 2, startY + 7, "STATUS  : " + stateLabel, stateColor);

            int ctrlY = startY + 11;
            if (ctrlY + 8 <= startY + arenaBoxH) {
                renderer.drawAsciiBox(sideX, ctrlY, sidebarW, 9, " CONTROLS ", GameColor.DIM_CYAN);
                renderer.drawText(sideX + 2, ctrlY + 2, "[WASD/Arrows] Steer", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 3, "[P]           Pause", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 4, "[R]           Restart", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 5, "[Esc / Q]     Exit", GameColor.WHITE);
                renderer.drawText(sideX + 2, ctrlY + 7, "@:Head  #:Body  $:Food", GameColor.MAGENTA);
            }
        } else {
            renderer.drawText(startX, startY + arenaBoxH,
                    "SCORE:" + engine.getScore() + " HI:" + engine.getHighScore() + " [P]ause [R]estart [Esc]Exit",
                    GameColor.BRIGHT_CYAN);
        }

        // Overlays
        if (engine.isPaused() && !engine.isGameOver()) {
            int modalW = Math.min(34, arenaBoxW - 2);
            int modalX = startX + (arenaBoxW - modalW) / 2;
            int modalY = startY + (arenaBoxH - 5) / 2;
            renderer.drawAsciiBox(modalX, modalY, modalW, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.isGameOver()) {
            int modalW = Math.min(36, arenaBoxW);
            int modalX = startX + (arenaBoxW - modalW) / 2;
            int modalY = startY + (arenaBoxH - 7) / 2;
            renderer.drawAsciiBox(modalX, modalY, modalW, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(modalX + 2, modalY + 2, engine.getGameOverReason(), GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 3, "Final Score: " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(modalX + 2, modalY + 5, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }

    private void renderSnakeHead(GameRenderer renderer, int x, int y, Direction dir, boolean pulse) {
        char headGlyph = switch (dir) {
            case UP -> '^';
            case DOWN -> 'v';
            case LEFT -> '<';
            case RIGHT -> '>';
        };
        renderer.drawChar(x, y, '@', GameColor.WHITE);
        // Tongue / directional highlight without overflowing
        int tx = x + dir.dx();
        int ty = y + dir.dy();
        renderer.drawChar(tx, ty, pulse ? headGlyph : '-', GameColor.RED);
    }
}
