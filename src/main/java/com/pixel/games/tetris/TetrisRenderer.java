package com.pixel.games.tetris;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

/**
 * Renders the 10x20 Tetris board, ghost piece, next/hold previews, score/level, and overlays.
 */
public class TetrisRenderer {

    private static final String BLOCK_CELL = "[]";
    private static final String GHOST_CELL = "::";
    private static final String EMPTY_CELL = " .";

    public void render(GameRenderer renderer, TetrisEngine engine) {
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        Board board = engine.getBoard();
        int boardBoxW = board.getWidth() * 2 + 2; // 22 cols
        int boardBoxH = board.getHeight() + 2;    // 22 rows
        int sideW = 24;

        int startX = Math.max(1, (screenW - (boardBoxW + 2 + sideW + 2 + 16)) / 2);
        int startY = Math.max(1, (screenH - boardBoxH) / 2);

        if (screenW < boardBoxW + 4 || screenH < boardBoxH) {
            renderer.drawText(2, 2, "Terminal too small for Tetris (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least " + (boardBoxW + 4) + "x" + boardBoxH, GameColor.GRAY);
            return;
        }

        // Left: Hold Piece + Stats
        int boardX = startX;
        if (screenW >= boardBoxW + sideW + 6) {
            int leftW = 16;
            renderer.drawBox(startX, startY, leftW, 7, " HOLD [C] ", GameColor.CYAN);
            if (engine.getHeldPieceType() != null) {
                renderMiniPiece(renderer, startX + 3, startY + 2, engine.getHeldPieceType());
            } else {
                renderer.drawText(startX + 4, startY + 3, "(empty)", GameColor.GRAY);
            }

            ScoreManager sm = engine.getScoreManager();
            renderer.drawBox(startX, startY + 8, leftW, 10, " STATS ", GameColor.BRIGHT_GREEN);
            renderer.drawText(startX + 2, startY + 10, "Score: " + sm.getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(startX + 2, startY + 11, "Best : " + sm.getHighScore(), GameColor.YELLOW);
            renderer.drawText(startX + 2, startY + 13, "Level: " + sm.getLevel(), GameColor.BRIGHT_CYAN);
            renderer.drawText(startX + 2, startY + 14, "Lines: " + sm.getLinesCleared(), GameColor.WHITE);
            renderer.drawText(startX + 2, startY + 16, "Drop : " + sm.getGravityIntervalMs() + "ms", GameColor.GRAY);

            boardX = startX + leftW + 2;
        }

        // Center: Playfield
        renderer.drawBox(boardX, startY, boardBoxW, boardBoxH, " TETRIS ", GameColor.BRIGHT_CYAN);
        int ox = boardX + 1;
        int oy = startY + 1;

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                TetrominoType cell = board.getCell(c, r);
                if (cell != null) {
                    renderer.drawText(ox + c * 2, oy + r, BLOCK_CELL, cell.getColor());
                } else {
                    renderer.drawText(ox + c * 2, oy + r, EMPTY_CELL, GameColor.GRAY);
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
                    renderer.drawText(ox + gx * 2, oy + gy, GHOST_CELL, GameColor.GRAY);
                }
            }
            for (int[] offset : active.getCells()) {
                int px = active.getX() + offset[0];
                int py = active.getY() + offset[1];
                if (board.isInBounds(px, py)) {
                    renderer.drawText(ox + px * 2, oy + py, BLOCK_CELL, active.getType().getColor());
                }
            }
        }

        // Right: Next Piece + Controls
        int rightX = boardX + boardBoxW + 2;
        if (rightX + sideW <= screenW) {
            renderer.drawBox(rightX, startY, sideW, 7, " NEXT ", GameColor.YELLOW);
            if (engine.getNextPieceType() != null) {
                renderMiniPiece(renderer, rightX + 6, startY + 2, engine.getNextPieceType());
            }

            renderer.drawBox(rightX, startY + 8, sideW, 12, " CONTROLS ", GameColor.GRAY);
            renderer.drawText(rightX + 2, startY + 10, "[← / →] Move", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 11, "[↓]     Soft Drop", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 12, "[Space] Hard Drop", GameColor.WHITE);
            renderer.drawText(rightX + 2, startY + 13, "[↑ / X] Rotate CW", GameColor.WHITE);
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
            renderer.drawBox(mx, my, 18, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume", GameColor.WHITE);
        } else if (engine.isGameOver()) {
            int mx = Math.max(1, boardX - 4);
            int my = startY + (boardBoxH - 7) / 2;
            renderer.drawBox(mx, my, 30, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(mx + 2, my + 2, "Score: " + engine.getScoreManager().getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 3, "Lines: " + engine.getScoreManager().getLinesCleared(), GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 5, "[R] Restart  [Esc] Exit", GameColor.WHITE);
        }
    }

    private void renderMiniPiece(GameRenderer renderer, int x, int y, TetrominoType type) {
        for (int[] offset : type.getOffsets(0)) {
            renderer.drawText(x + offset[0] * 2, y + offset[1], BLOCK_CELL, type.getColor());
        }
    }
}
