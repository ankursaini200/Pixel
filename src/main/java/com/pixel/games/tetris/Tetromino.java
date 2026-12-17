package com.pixel.games.tetris;

/**
 * Active falling tetromino instance with position and rotation state.
 */
public class Tetromino {

    private final TetrominoType type;
    private int x;
    private int y;
    private int rotation;

    public Tetromino(TetrominoType type, int x, int y) {
        this(type, x, y, 0);
    }

    public Tetromino(TetrominoType type, int x, int y, int rotation) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.rotation = Math.floorMod(rotation, 4);
    }

    public TetrominoType getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getRotation() {
        return rotation;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setRotation(int rotation) {
        this.rotation = Math.floorMod(rotation, 4);
    }

    public int[][] getCells() {
        return type.getOffsets(rotation);
    }
}
