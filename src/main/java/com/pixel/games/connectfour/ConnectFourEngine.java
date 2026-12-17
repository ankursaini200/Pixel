package com.pixel.games.connectfour;

import com.pixel.engine.GameMode;

/**
 * Turn-based Connect Four game engine independent of Lanterna.
 */
public class ConnectFourEngine {

    private final ConnectFourBoard board = new ConnectFourBoard();
    private final ConnectFourAI ai;

    private GameMode mode;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private boolean selectingDifficulty;
    private int selectedDifficultyIndex = 1;

    private ConnectFourPlayer currentPlayer = ConnectFourPlayer.ONE;
    private GameResult result = GameResult.IN_PROGRESS;
    private int selectedColumn = 3;
    private boolean paused = false;
    private String statusMessage = "";

    private int p1Wins = 0;
    private int p2Wins = 0;
    private int draws = 0;

    public ConnectFourEngine() {
        this(new ConnectFourAI());
    }

    public ConnectFourEngine(ConnectFourAI ai) {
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
        this.currentPlayer = ConnectFourPlayer.ONE;
        this.result = GameResult.IN_PROGRESS;
        this.selectedColumn = 3;
        this.paused = false;
        this.statusMessage = selectingDifficulty
                ? "Select AI difficulty"
                : "Player 1 (●)'s turn";
    }

    public void moveDifficultySelection(int delta) {
        if (!selectingDifficulty) return;
        Difficulty[] values = Difficulty.values();
        selectedDifficultyIndex = (selectedDifficultyIndex + delta + values.length) % values.length;
        difficulty = values[selectedDifficultyIndex];
    }

    public void confirmDifficulty() {
        if (!selectingDifficulty) return;
        difficulty = Difficulty.values()[selectedDifficultyIndex];
        selectingDifficulty = false;
        statusMessage = "Player 1 (●)'s turn (vs " + difficulty.getLabel() + " AI)";
    }

    public void moveColumnSelection(int delta) {
        if (selectingDifficulty || paused || result.isTerminal()) return;
        selectedColumn = (selectedColumn + delta + ConnectFourBoard.COLS) % ConnectFourBoard.COLS;
    }

    public boolean dropAtSelectedColumn() {
        return playColumn(selectedColumn);
    }

    public boolean playColumn(int col) {
        if (selectingDifficulty || paused || result.isTerminal()) {
            return false;
        }
        int row = board.dropToken(col, currentPlayer);
        if (row < 0) {
            statusMessage = "Column " + (col + 1) + " is full! Pick another column.";
            return false;
        }

        evaluateAndAdvance();

        if (!result.isTerminal()
                && mode == GameMode.HUMAN_VS_COMPUTER
                && currentPlayer == ConnectFourPlayer.TWO) {
            int aiCol = ai.chooseColumn(board, ConnectFourPlayer.TWO, difficulty);
            board.dropToken(aiCol, ConnectFourPlayer.TWO);
            evaluateAndAdvance();
        }
        return true;
    }

    private void evaluateAndAdvance() {
        this.result = board.evaluateResult();
        if (result.isTerminal()) {
            switch (result) {
                case PLAYER_ONE_WINS -> {
                    p1Wins++;
                    statusMessage = "Player 1 (●) wins!";
                }
                case PLAYER_TWO_WINS -> {
                    p2Wins++;
                    statusMessage = mode == GameMode.HUMAN_VS_COMPUTER
                            ? "Computer (◎) wins!"
                            : "Player 2 (◎) wins!";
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
            statusMessage = currentPlayer.getLabel() + " (" + currentPlayer.getToken() + ")'s turn";
        }
    }

    public ConnectFourBoard getBoard() { return board; }
    public GameMode getMode() { return mode; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.selectedDifficultyIndex = difficulty.ordinal();
    }
    public boolean isSelectingDifficulty() { return selectingDifficulty; }
    public int getSelectedDifficultyIndex() { return selectedDifficultyIndex; }
    public ConnectFourPlayer getCurrentPlayer() { return currentPlayer; }
    public GameResult getResult() { return result; }
    public int getSelectedColumn() { return selectedColumn; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }
    public String getStatusMessage() { return statusMessage; }
    public int getP1Wins() { return p1Wins; }
    public int getP2Wins() { return p2Wins; }
    public int getDraws() { return draws; }
}
