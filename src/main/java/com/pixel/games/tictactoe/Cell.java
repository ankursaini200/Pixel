package com.pixel.games.tictactoe;

/**
 * Represents the state of a single cell on the 3x3 Tic-Tac-Toe board.
 */
public enum Cell {
    EMPTY(" "),
    X("X"),
    O("O");

    private final String symbol;

    Cell(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}
