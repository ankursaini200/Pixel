package com.pixel.games.tetris;

/**
 * 10x20 Tetris playfield grid storing locked tetromino cells.
 */
public class Board {

    private final int width;
    private final int height;
    private final TetrominoType[][] grid;

    public Board() {
        this(TetrisConfig.BOARD_WIDTH, TetrisConfig.BOARD_HEIGHT);
    }

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new TetrominoType[height][width];
    }

    public void clear() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                grid[r][c] = null;
            }
        }
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean isOccupied(int x, int y) {
        if (!isInBounds(x, y)) {
            return true;
        }
        return grid[y][x] != null;
    }

    public TetrominoType getCell(int x, int y) {
        if (!isInBounds(x, y)) {
            return null;
        }
        return grid[y][x];
    }

    public void setCell(int x, int y, TetrominoType type) {
        if (isInBounds(x, y)) {
            grid[y][x] = type;
        }
    }

    public void lockPiece(Tetromino piece) {
        for (int[] offset : piece.getCells()) {
            int cx = piece.getX() + offset[0];
            int cy = piece.getY() + offset[1];
            if (isInBounds(cx, cy)) {
                grid[cy][cx] = piece.getType();
            }
        }
    }

    public boolean isRowFull(int row) {
        for (int c = 0; c < width; c++) {
            if (grid[row][c] == null) {
                return false;
            }
        }
        return true;
    }

    public void removeRow(int rowToRemove) {
        for (int r = rowToRemove; r > 0; r--) {
            System.arraycopy(grid[r - 1], 0, grid[r], 0, width);
        }
        for (int c = 0; c < width; c++) {
            grid[0][c] = null;
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
