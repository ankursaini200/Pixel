package com.pixel.games.tictactoe;

import java.util.ArrayList;
import java.util.List;

/**
 * 3x3 Tic-Tac-Toe board with move validation and win/draw evaluation.
 */
public class TicTacToeBoard {

    public static final int SIZE = 3;

    private final Cell[][] grid = new Cell[SIZE][SIZE];

    public TicTacToeBoard() {
        clear();
    }

    public void clear() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = Cell.EMPTY;
            }
        }
    }

    public TicTacToeBoard copy() {
        TicTacToeBoard clone = new TicTacToeBoard();
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(this.grid[r], 0, clone.grid[r], 0, SIZE);
        }
        return clone;
    }

    public Cell getCell(int row, int col) {
        if (!isInBounds(row, col)) {
            throw new IllegalArgumentException("Out of bounds: (" + row + ", " + col + ")");
        }
        return grid[row][col];
    }

    public boolean isInBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isValidMove(Move move) {
        return move != null
                && isInBounds(move.row(), move.col())
                && grid[move.row()][move.col()] == Cell.EMPTY;
    }

    public boolean makeMove(Move move, TicTacToePlayer player) {
        if (player == null || !isValidMove(move)) {
            return false;
        }
        grid[move.row()][move.col()] = player.toCell();
        return true;
    }

    public void undoMove(Move move) {
        if (move != null && isInBounds(move.row(), move.col())) {
            grid[move.row()][move.col()] = Cell.EMPTY;
        }
    }

    public List<Move> getAvailableMoves() {
        List<Move> moves = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == Cell.EMPTY) {
                    moves.add(new Move(r, c));
                }
            }
        }
        return moves;
    }

    public boolean isFull() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == Cell.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public GameResult evaluateResult() {
        // Rows and columns
        for (int i = 0; i < SIZE; i++) {
            if (grid[i][0] != Cell.EMPTY && grid[i][0] == grid[i][1] && grid[i][1] == grid[i][2]) {
                return toWinResult(grid[i][0]);
            }
            if (grid[0][i] != Cell.EMPTY && grid[0][i] == grid[1][i] && grid[1][i] == grid[2][i]) {
                return toWinResult(grid[0][i]);
            }
        }
        // Diagonals
        if (grid[0][0] != Cell.EMPTY && grid[0][0] == grid[1][1] && grid[1][1] == grid[2][2]) {
            return toWinResult(grid[0][0]);
        }
        if (grid[0][2] != Cell.EMPTY && grid[0][2] == grid[1][1] && grid[1][1] == grid[2][0]) {
            return toWinResult(grid[0][2]);
        }
        return isFull() ? GameResult.DRAW : GameResult.IN_PROGRESS;
    }

    private GameResult toWinResult(Cell winner) {
        return winner == Cell.X ? GameResult.X_WINS : GameResult.O_WINS;
    }
}
