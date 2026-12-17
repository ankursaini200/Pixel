package com.pixel.games.pacman;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;

/**
 * Neon ASCII arcade renderer for PAC-MAN with pure printable ASCII maze,
 * directional multi-color Pac-Man & ghost sprites, bonus fruits, and HUD.
 */
public class PacManRenderer {

    private long frameCounter = 0;

    public void render(GameRenderer renderer, PacManEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        Maze maze = engine.getMaze();
        int mazePixelW = maze.getWidth() * 2;
        int boxW = mazePixelW + 2;
        int boxH = maze.getHeight() + 2;
        int sideW = 28;

        int startX = Math.max(1, (screenW - (boxW + 2 + sideW)) / 2);
        int startY = Math.max(2, (screenH - boxH - 2) / 2);

        if (screenW < boxW + 4 || screenH < boxH + 3) {
            renderer.drawText(2, 2, "Terminal too small for PAC-MAN (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least " + (boxW + 4) + "x" + (boxH + 3), GameColor.GRAY);
            return;
        }

        // Subtle atmospheric backdrop outside the maze
        ParticleField.render(renderer, 0, 0, screenW, screenH, frameCounter / 4);

        boolean flashLevel = engine.getState() == PacManState.LEVEL_CLEAR && (frameCounter % 2 == 0);
        GameColor wallColor = flashLevel ? GameColor.WHITE : GameColor.BRIGHT_BLUE;
        renderer.drawAsciiBox(startX, startY, boxW, boxH, "=== PAC-MAN ===", GameColor.YELLOW);

        int ox = startX + 1;
        int oy = startY + 1;

        // Render Maze Tiles (2 chars wide per tile)
        boolean powerPulse = (frameCounter / 2) % 2 == 0;
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                int drawX = ox + x * 2;
                int drawY = oy + y;
                Maze.Tile tile = maze.getTile(x, y);
                switch (tile) {
                    case WALL -> {
                        renderer.drawChar(drawX, drawY, '[', wallColor);
                        renderer.drawChar(drawX + 1, drawY, ']', GameColor.CYAN);
                    }
                    case PELLET -> renderer.drawChar(drawX, drawY, '.', GameColor.YELLOW);
                    case POWER_PELLET -> {
                        renderer.drawChar(drawX, drawY, powerPulse ? '(' : '*', GameColor.ORANGE);
                        renderer.drawChar(drawX + 1, drawY, powerPulse ? ')' : '*', GameColor.WHITE);
                    }
                    case GATE -> renderer.drawText(drawX, drawY, "--", GameColor.MAGENTA);
                    case GHOST_HOUSE -> renderer.drawChar(drawX, drawY, ':', GameColor.DIM_PURPLE);
                    case EMPTY -> {
                    }
                }
            }
        }

        // Bonus Fruit
        if (engine.getActiveFruit() != null) {
            BonusFruit fruit = engine.getActiveFruit();
            Position fp = maze.getFruitSpawn();
            renderer.drawText(ox + fp.x() * 2, oy + fp.y(), fruit.getSymbol(), fruit.getColor());
            renderer.drawChar(ox + fp.x() * 2 + 1, oy + fp.y(), '^', GameColor.BRIGHT_GREEN);
        }

        // Ghosts
        for (Ghost ghost : engine.getGhosts()) {
            renderGhost(renderer, ox + ghost.getPosition().x() * 2, oy + ghost.getPosition().y(), ghost, engine);
        }

        // Pac-Man
        renderPacMan(renderer, ox + engine.getPlayer().getPosition().x() * 2,
                oy + engine.getPlayer().getPosition().y(), engine);

        // Side HUD Panel
        if (startX + boxW + 2 + sideW <= screenW) {
            int sx = startX + boxW + 2;
            renderer.drawAsciiBox(sx, startY, sideW, 10, " ARCADE HUD ", GameColor.BRIGHT_CYAN);
            renderer.drawText(sx + 2, startY + 2, "SCORE   : " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(sx + 2, startY + 3, "HI-SCORE: " + engine.getHighScore(), GameColor.YELLOW);
            renderer.drawText(sx + 2, startY + 4, "LEVEL   : " + engine.getLevel() + "/" + PacManConfig.MAX_LEVELS, GameColor.BRIGHT_CYAN);
            renderer.drawText(sx + 2, startY + 5, "LIVES   : " + "C ".repeat(Math.max(0, engine.getPlayer().getLives())), GameColor.YELLOW);
            renderer.drawText(sx + 2, startY + 6, "PELLETS : " + engine.getMaze().getPelletsRemaining() + " left", GameColor.WHITE);

            if (engine.getPowerTicksRemaining() > 0) {
                renderer.drawText(sx + 2, startY + 7, "POWER!  :", GameColor.MAGENTA);
                renderer.drawProgressBar(sx + 11, startY + 7, 15, engine.getPowerTicksRemaining(),
                        PacManConfig.POWER_MODE_TICKS, GameColor.BRIGHT_CYAN, GameColor.DIM_GRAY);
            } else {
                renderer.drawText(sx + 2, startY + 7, "GHOSTS  : " + engine.getGlobalCycleMode().name(), GameColor.ORANGE);
            }

            renderer.drawAsciiBox(sx, startY + 11, sideW, 6, " CONTROLS ", GameColor.DIM_CYAN);
            renderer.drawText(sx + 2, startY + 12, "[WASD/Arrows] Move", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 13, "[P] Pause   [R] Restart", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 14, "[Esc / Q]   Exit", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 15, "C:Pac  A:Ghost  (*):Power", GameColor.YELLOW);
        }

        renderOverlays(renderer, startX, startY, boxW, boxH, engine);
    }

    private void renderPacMan(GameRenderer renderer, int x, int y, PacManEngine engine) {
        if (engine.getState() == PacManState.DYING) {
            char[] deathChars = {'*', '+', ':', '.'};
            char dc = deathChars[(int) (frameCounter % deathChars.length)];
            renderer.drawChar(x, y, dc, GameColor.YELLOW);
            renderer.drawChar(x + 1, y, dc, GameColor.ORANGE);
            return;
        }
        PacManPlayer p = engine.getPlayer();
        boolean open = p.isMouthOpen();
        char body = switch (p.getDirection()) {
            case RIGHT, NONE -> open ? 'C' : 'O';
            case LEFT -> open ? ')' : 'O';
            case UP -> open ? 'V' : 'O';
            case DOWN -> open ? '^' : 'O';
        };
        char eye = open ? '.' : '-';
        renderer.drawChar(x, y, body, GameColor.YELLOW);
        renderer.drawChar(x + 1, y, eye, GameColor.WHITE);
    }

    private void renderGhost(GameRenderer renderer, int x, int y, Ghost ghost, PacManEngine engine) {
        if (ghost.getMode() == GhostMode.EATEN) {
            renderer.drawChar(x, y, 'o', GameColor.WHITE);
            renderer.drawChar(x + 1, y, 'o', GameColor.BRIGHT_CYAN);
            return;
        }

        GameColor bodyColor = ghost.getType().getColor();
        if (ghost.getMode() == GhostMode.FRIGHTENED) {
            boolean flashing = engine.getPowerTicksRemaining() <= PacManConfig.POWER_FLASH_THRESHOLD
                    && (frameCounter % 2 == 0);
            bodyColor = flashing ? GameColor.WHITE : GameColor.BRIGHT_BLUE;
        }

        char eye = switch (ghost.getDirection()) {
            case LEFT -> '<';
            case RIGHT -> '>';
            case UP -> '^';
            case DOWN -> 'v';
            case NONE -> ':';
        };
        renderer.drawChar(x, y, 'A', bodyColor);
        renderer.drawChar(x + 1, y, eye, GameColor.WHITE);
    }

    private void renderOverlays(
            GameRenderer renderer,
            int originX,
            int originY,
            int boxW,
            int boxH,
            PacManEngine engine
    ) {
        PacManState state = engine.getState();
        if (state == PacManState.READY) {
            int w = Math.min(38, boxW - 2);
            int mx = originX + (boxW - w) / 2;
            int my = originY + (boxH - 5) / 2;
            renderer.drawAsciiBox(mx, my, w, 5, " READY! ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "Press [Arrows/WASD/Enter] to Play", GameColor.WHITE);
        } else if (state == PacManState.PAUSED) {
            int w = Math.min(32, boxW - 2);
            int mx = originX + (boxW - w) / 2;
            int my = originY + (boxH - 5) / 2;
            renderer.drawAsciiBox(mx, my, w, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (state == PacManState.VICTORY) {
            int w = Math.min(38, boxW - 2);
            int mx = originX + (boxW - w) / 2;
            int my = originY + (boxH - 7) / 2;
            renderer.drawAsciiBox(mx, my, w, 7, " VICTORY! ", GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 2, "All Mazes Cleared!", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 3, "Final Score: " + engine.getScore(), GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 5, "[R] Play Again  [Esc] Exit", GameColor.WHITE);
        } else if (state == PacManState.GAME_OVER) {
            int w = Math.min(38, boxW - 2);
            int mx = originX + (boxW - w) / 2;
            int my = originY + (boxH - 7) / 2;
            renderer.drawAsciiBox(mx, my, w, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(mx + 2, my + 2, "Level Reached: " + engine.getLevel(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 3, "Final Score  : " + engine.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 5, "[R] Restart     [Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }
}
