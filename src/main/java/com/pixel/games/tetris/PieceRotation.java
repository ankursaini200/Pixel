package com.pixel.games.tetris;

/**
 * Handles clockwise and counterclockwise tetromino rotation with SRS-style wall kicks.
 */
public class PieceRotation {

    private static final int[][] WALL_KICK_OFFSETS = {
            {0, 0},
            {-1, 0},
            {1, 0},
            {-2, 0},
            {2, 0},
            {0, -1},
            {-1, -1},
            {1, -1}
    };

    private final CollisionDetector collisionDetector;

    public PieceRotation(CollisionDetector collisionDetector) {
        this.collisionDetector = collisionDetector;
    }

    public boolean rotateClockwise(Board board, Tetromino piece) {
        return tryRotate(board, piece, piece.getRotation() + 1);
    }

    public boolean rotateCounterClockwise(Board board, Tetromino piece) {
        return tryRotate(board, piece, piece.getRotation() - 1);
    }

    private boolean tryRotate(Board board, Tetromino piece, int targetRotation) {
        if (piece.getType() == TetrominoType.O) {
            return true;
        }
        int normalized = Math.floorMod(targetRotation, 4);
        for (int[] kick : WALL_KICK_OFFSETS) {
            int testX = piece.getX() + kick[0];
            int testY = piece.getY() + kick[1];
            if (collisionDetector.canPlace(board, piece.getType(), normalized, testX, testY)) {
                piece.setPosition(testX, testY);
                piece.setRotation(normalized);
                return true;
            }
        }
        return false;
    }
}
