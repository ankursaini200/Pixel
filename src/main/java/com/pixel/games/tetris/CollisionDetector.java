package com.pixel.games.tetris;

/**
 * Validates tetromino placement against board walls, floor, and locked cells.
 */
public class CollisionDetector {

    public boolean canPlace(Board board, TetrominoType type, int rotation, int x, int y) {
        int[][] cells = type.getOffsets(rotation);
        for (int[] offset : cells) {
            int cx = x + offset[0];
            int cy = y + offset[1];
            if (!board.isInBounds(cx, cy) || board.isOccupied(cx, cy)) {
                return false;
            }
        }
        return true;
    }

    public boolean canPlace(Board board, Tetromino piece, int dx, int dy) {
        return canPlace(board, piece.getType(), piece.getRotation(), piece.getX() + dx, piece.getY() + dy);
    }
}
