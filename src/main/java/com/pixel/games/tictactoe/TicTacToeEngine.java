package com.pixel.games.tictactoe;

import com.pixel.engine.GameMode;

/**
 * Pure game engine for 3x3 Tic-Tac-Toe managing turns, cursor, AI moves, and match stats.
 */
public class TicTacToeEngine {

    private final TicTacToeBoard board = new TicTacToeBoard();
    private final TicTacToeAI ai;

    private GameMode mode;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private boolean selectingDifficulty;
    private int selectedDifficultyIndex = 1; // Default MEDIUM

    private TicTacToePlayer currentPlayer = TicTacToePlayer.X;
    private GameResult result = GameResult.IN_PROGRESS;
    private int cursorRow = 1;
    private int cursorCol = 1;
    private boolean paused = false;
    private String statusMessage = "";

    private int xWins = 0;
    private int oWins = 0;
    private int draws = 0;
    private int matchesPlayed = 0;

    public TicTacToeEngine() {
        this(new TicTacToeAI());
    }

    public TicTacToeEngine(TicTacToeAI ai) {
        this.ai = ai;
        startNewSession(GameMode.HUMAN_VS_HUMAN);
    }

    public void startNewSession(GameMode mode) {
        this.mode = mode;
        this.selectingDifficulty = (mode == GameMode.HUMAN_VS_COMPUTER);
        resetMatchState();
    }

    public void startRematch() {
        this.selectingDifficulty = false;
        resetMatchState();
    }

    private void resetMatchState() {
        this.board.clear();
        this.currentPlayer = TicTacToePlayer.X;
        this.result = GameResult.IN_PROGRESS;
        this.cursorRow = 1;
        this.cursorCol = 1;
        this.paused = false;
        this.statusMessage = selectingDifficulty
                ? "Select AI difficulty before starting"
                : "Player X's turn";
    }

    public void moveDifficultySelection(int delta) {
        if (!selectingDifficulty) {
            return;
        }
        Difficulty[] values = Difficulty.values();
        selectedDifficultyIndex = (selectedDifficultyIndex + delta + values.length) % values.length;
        difficulty = values[selectedDifficultyIndex];
    }

    public void confirmDifficulty() {
        if (!selectingDifficulty) {
            return;
        }
        difficulty = Difficulty.values()[selectedDifficultyIndex];
        selectingDifficulty = false;
        statusMessage = "Player X's turn (vs " + difficulty.getLabel() + " AI)";
    }

    public void moveCursor(int dRow, int dCol) {
        if (selectingDifficulty || paused || result.isTerminal()) {
            return;
        }
        cursorRow = (cursorRow + dRow + TicTacToeBoard.SIZE) % TicTacToeBoard.SIZE;
        cursorCol = (cursorCol + dCol + TicTacToeBoard.SIZE) % TicTacToeBoard.SIZE;
    }

    public boolean playAtCursor() {
        return playMove(new Move(cursorRow, cursorCol));
    }

    public boolean playMove(Move move) {
        if (selectingDifficulty || paused || result.isTerminal()) {
            return false;
        }
        if (!board.makeMove(move, currentPlayer)) {
            statusMessage = "Cell already occupied! Choose an empty square.";
            return false;
        }

        evaluateAndAdvance();

        // Trigger AI move immediately if Human vs Computer and match continues
        if (!result.isTerminal()
                && mode == GameMode.HUMAN_VS_COMPUTER
                && currentPlayer == TicTacToePlayer.O) {
            Move aiMove = ai.chooseMove(board, TicTacToePlayer.O, difficulty);
            board.makeMove(aiMove, TicTacToePlayer.O);
            evaluateAndAdvance();
        }
        return true;
    }

    private void evaluateAndAdvance() {
        this.result = board.evaluateResult();
        if (result.isTerminal()) {
            matchesPlayed++;
            switch (result) {
                case X_WINS -> {
                    xWins++;
                    statusMessage = "Player X wins!";
                }
                case O_WINS -> {
                    oWins++;
                    statusMessage = mode == GameMode.HUMAN_VS_COMPUTER
                            ? "Computer (O) wins!"
                            : "Player O wins!";
                }
                case DRAW -> {
                    draws++;
                    statusMessage = "Match ended in a draw!";
                }
                default -> {
                }
            }
        } else {
            currentPlayer = currentPlayer.opposite();
            statusMessage = "Player " + currentPlayer.name() + "'s turn";
        }
    }

    public TicTacToeBoard getBoard() {
        return board;
    }

    public GameMode getMode() {
        return mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.selectedDifficultyIndex = difficulty.ordinal();
    }

    public boolean isSelectingDifficulty() {
        return selectingDifficulty;
    }

    public int getSelectedDifficultyIndex() {
        return selectedDifficultyIndex;
    }

    public TicTacToePlayer getCurrentPlayer() {
        return currentPlayer;
    }

    public GameResult getResult() {
        return result;
    }

    public int getCursorRow() {
        return cursorRow;
    }

    public int getCursorCol() {
        return cursorCol;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public int getXWins() {
        return xWins;
    }

    public int getOWins() {
        return oWins;
    }

    public int getDraws() {
        return draws;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }
}
