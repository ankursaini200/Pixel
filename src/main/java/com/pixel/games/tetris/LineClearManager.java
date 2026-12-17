package com.pixel.games.tetris;

/**
 * Detects and clears completed horizontal lines on the Tetris board.
 */
public class LineClearManager {

    public int clearCompletedLines(Board board) {
        int cleared = 0;
        for (int r = board.getHeight() - 1; r >= 0; r--) {
            if (board.isRowFull(r)) {
                board.removeRow(r);
                cleared++;
                r++; // Re-check same row index after upper rows shift down
            }
        }
        return cleared;
    }
}
