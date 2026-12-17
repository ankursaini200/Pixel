package com.pixel.games.tetris;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;

/**
 * Neon ASCII arcade renderer for Tetris with distinct multi-character block styles,
 * ghost piece, atmospheric backdrop, and pure ASCII HUD.
 */
public class TetrisRenderer {

    private static final String GHOST_CELL = "::";
    private static final String EMPTY_CELL = " .";

    private long frameCounter = 0;

    public void render(GameRenderer renderer, TetrisEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        Board board = engine.getBoard();
        int boardBoxW = board.getWidth() * 2 + 2; // 22 cols
        int boardBoxH = board.getHeight() + 2;    // 22 rows
        int sideW = 24;

        int startX = Math.max(1, (screenW - (boardBoxW + 2 + sideW + 2 + 18)) / 2);
        int startY = Math.max(1, (screenH - boardBoxH) / 2);

        if (screenW < boardBoxW + 4 || screenH < boardBoxH) {
            renderer.drawText(2, 2, "Terminal too small for Tetris (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least " + (boardBoxW + 4) + "x" + boardBoxH, GameColor.GRAY);
            return;
        }

        // Left: Hold Piece + Stats
        int boardX = startX;
        if (screenW >= boardBoxW + sideW + 6) {
            int leftW = 18;
            renderer.drawAsciiBox(startX, startY, leftW, 7, " HOLD [C] ", GameColor.PURPLE);
            if (engine.getHeldPieceType() != null) {
                renderMiniPiece(renderer, startX + 4, startY + 2, engine.getHeldPieceType());
            } else {
                renderer.drawText(startX + 5, startY + 3, "(empty)", GameColor.DIM_GRAY);
            }

            ScoreManager sm = engine.getScoreManager();
            renderer.drawAsciiBox(startX, startY + 8, leftW, 12, " STATS ", GameColor.BRIGHT_GREEN);
            renderer.drawText(startX + 2, startY + 10, "SCORE: " + sm.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(startX + 2, startY + 11, "BEST : " + sm.getHighScore(), GameColor.YELLOW);
            renderer.drawText(startX + 2, startY + 13, "LEVEL: " + sm.getLevel(), GameColor.BRIGHT_CYAN);
            renderer.drawText(startX + 2, startY + 14, "LINES: " + sm.getLinesCleared(), GameColor.WHITE);
            int levelProgress = sm.getLinesCleared() % TetrisConfig.LINES_PER_LEVEL;
            renderer.drawProgressBar(startX + 2, startY + 16, 14, levelProgress, TetrisConfig.LINES_PER_LEVEL,
                    GameColor.MAGENTA, GameColor.DIM_GRAY);
            renderer.drawText(startX + 2, startY + 18, "DROP : " + sm.getGravityIntervalMs() + "ms", GameColor.ORANGE);

            boardX = startX + leftW + 2;
        }

        // Center: Playfield
        renderer.drawAsciiBox(boardX, startY, boardBoxW, boardBoxH, "=== TETRIS ===", GameColor.BRIGHT_CYAN);
        int ox = boardX + 1;
        int oy = startY + 1;

        ParticleField.render(renderer, ox, oy, board.getWidth() * 2, board.getHeight(), frameCounter / 8);

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                TetrominoType cell = board.getCell(c, r);
                if (cell != null) {
                    renderCellBlock(renderer, ox + c * 2, oy + r, cell);
                } else {
                    renderer.drawText(ox + c * 2, oy + r, EMPTY_CELL, GameColor.DIM_BLUE);
                }
            }
        }

        // Ghost + Active Piece
        Tetromino active = engine.getActivePiece();
        if (active != null && !engine.isGameOver()) {
            int ghostY = engine.getGhostY();
            for (int[] offset : active.getCells()) {
                int gx = active.getX() + offset[0];
                int gy = ghostY + offset[1];
                if (board.isInBounds(gx, gy)) {
                    renderer.drawText(ox + gx * 2, oy + gy, GHOST_CELL, GameColor.DIM_CYAN);
                }
            }
            for (int[] offset : active.getCells()) {
                int px = active.getX() + offset[0];
                int py = active.getY() + offset[1];
                if (board.isInBounds(px, py)) {
                    renderCellBlock(renderer, ox + px * 2, oy + py, active.getType());
                }
            }
        }

        // Right: Next Piece + Controls
        int rightX = boardX + boardBoxW + 2;
        if (rightX + sideW <= screenW) {
            renderer.drawAsciiBox(rightX, startY, sideW, 7, " NEXT ", GameColor.YELLOW);
            if (engine.getNextPieceType() != null) {
                renderMiniPiece(renderer, rightX + 6, startY + 2, engine.getNextPieceType());
            }

            renderer.drawAsciiBox(rightX, startY + 8, sideW, 12, " CONTROLS ", GameColor.DIM_CYAN);
            renderer.drawText(rightX + 2, startY + 10, "[<-/->] Move", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 11, "[v]     Soft Drop", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 12, "[Space] Hard Drop", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 13, "[^ / X] Rotate CW", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 14, "[Z]     Rotate CCW", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 15, "[C]     Hold Piece", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 16, "[P]     Pause", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 17, "[R]     Restart", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 18, "[Esc/Q] Exit", GameColor.WHITE);
        }

        // Overlays
        if (engine.isPaused() && !engine.isGameOver()) {
            int mx = boardX + (boardBoxW - 18) / 2;
            int my = startY + (boardBoxH - 5) / 2;
            renderer.drawAsciiBox(mx, my, 18, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume", GameColor.WHITE);
        } else if (engine.isGameOver()) {
            int mx = Math.max(1, boardX - 4);
            int my = startY + (boardBoxH - 7) / 2;
            renderer.drawAsciiBox(mx, my, 30, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(mx + 2, my + 2, "Score: " + engine.getScoreManager().getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 3, "Lines: " + engine.getScoreManager().getLinesCleared(), GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 5, "[R] Restart  [Esc] Exit", GameColor.WHITE);
        }
    }

    private void renderCellBlock(GameRenderer renderer, int x, int y, TetrominoType type) {
        char left = switch (type) {
            case I -> '[';
            case O -> '(';
            case T -> '{';
            case S -> '<';
            case Z -> '#';
            case J -> '$';
            case L -> '%';
        };
        char right = switch (type) {
            case I -> ']';
            case O -> ')';
            case T -> '}';
            case S -> '>';
            case Z -> '#';
            case J -> '$';
            case L -> '%';
        };
        renderer.drawChar(x, y, left, type.getColor());
        renderer.drawChar(x + 1, y, right, GameColor.WHITE);
    }

    private void renderMiniPiece(GameRenderer renderer, int x, int y, TetrominoType type) {
        for (int[] offset : type.getOffsets(0)) {
            renderCellBlock(renderer, x + offset[0] * 2, y + offset[1], type);
        }
    }
}
