package com.pixel.games.tictactoe;

/**
 * Represents a player mark in Tic-Tac-Toe.
 */
public enum TicTacToePlayer {
    X(Cell.X),
    O(Cell.O);

    private final Cell cell;

    TicTacToePlayer(Cell cell) {
        this.cell = cell;
    }

    public Cell toCell() {
        return cell;
    }

    public TicTacToePlayer opposite() {
        return this == X ? O : X;
    }
}
