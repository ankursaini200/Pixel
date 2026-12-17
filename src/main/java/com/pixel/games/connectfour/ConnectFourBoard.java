package com.pixel.games.connectfour;

import java.util.ArrayList;
import java.util.List;

/**
 * Standard 7-column by 6-row Connect Four board with gravity drop and win/draw detection.
 */
public class ConnectFourBoard {

    public static final int ROWS = 6;
    public static final int COLS = 7;

    private final ConnectFourPlayer[][] grid = new ConnectFourPlayer[ROWS][COLS];

    public void clear() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = null;
            }
        }
    }

    public ConnectFourBoard copy() {
        ConnectFourBoard clone = new ConnectFourBoard();
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(this.grid[r], 0, clone.grid[r], 0, COLS);
        }
        return clone;
    }

    public ConnectFourPlayer getCell(int row, int col) {
        return grid[row][col];
    }

    public boolean isValidColumn(int col) {
        return col >= 0 && col < COLS && grid[0][col] == null;
    }

    public int dropToken(int col, ConnectFourPlayer player) {
        if (player == null || !isValidColumn(col)) {
            return -1;
        }
        for (int r = ROWS - 1; r >= 0; r--) {
            if (grid[r][col] == null) {
                grid[r][col] = player;
                return r;
            }
        }
        return -1;
    }

    public void undoColumn(int col) {
        if (col < 0 || col >= COLS) {
            return;
        }
        for (int r = 0; r < ROWS; r++) {
            if (grid[r][col] != null) {
                grid[r][col] = null;
                return;
            }
        }
    }

    public List<Integer> getValidColumns() {
        List<Integer> cols = new ArrayList<>();
        for (int c = 0; c < COLS; c++) {
            if (isValidColumn(c)) {
                cols.add(c);
            }
        }
        return cols;
    }

    public boolean isFull() {
        for (int c = 0; c < COLS; c++) {
            if (grid[0][c] == null) {
                return false;
            }
        }
        return true;
    }

    public GameResult evaluateResult() {
        // Horizontal
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c <= COLS - 4; c++) {
                ConnectFourPlayer p = grid[r][c];
                if (p != null && p == grid[r][c + 1] && p == grid[r][c + 2] && p == grid[r][c + 3]) {
                    return toWinResult(p);
                }
            }
        }
        // Vertical
        for (int r = 0; r <= ROWS - 4; r++) {
            for (int c = 0; c < COLS; c++) {
                ConnectFourPlayer p = grid[r][c];
                if (p != null && p == grid[r + 1][c] && p == grid[r + 2][c] && p == grid[r + 3][c]) {
                    return toWinResult(p);
                }
            }
        }
        // Diagonal down-right (\)
        for (int r = 0; r <= ROWS - 4; r++) {
            for (int c = 0; c <= COLS - 4; c++) {
                ConnectFourPlayer p = grid[r][c];
                if (p != null && p == grid[r + 1][c + 1] && p == grid[r + 2][c + 2] && p == grid[r + 3][c + 3]) {
                    return toWinResult(p);
                }
            }
        }
        // Diagonal up-right (/)
        for (int r = 3; r < ROWS; r++) {
            for (int c = 0; c <= COLS - 4; c++) {
                ConnectFourPlayer p = grid[r][c];
                if (p != null && p == grid[r - 1][c + 1] && p == grid[r - 2][c + 2] && p == grid[r - 3][c + 3]) {
                    return toWinResult(p);
                }
            }
        }
        return isFull() ? GameResult.DRAW : GameResult.IN_PROGRESS;
    }

    private GameResult toWinResult(ConnectFourPlayer winner) {
        return winner == ConnectFourPlayer.ONE ? GameResult.PLAYER_ONE_WINS : GameResult.PLAYER_TWO_WINS;
    }
}
