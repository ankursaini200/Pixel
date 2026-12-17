package com.pixel.games.connectfour;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Computer opponent for Connect Four supporting Easy, Medium, and Hard (Minimax + Alpha-Beta Pruning).
 */
public class ConnectFourAI {

    private static final int[] CENTER_ORDER = {3, 2, 4, 1, 5, 0, 6};
    private static final int DEFAULT_MAX_DEPTH = 5;

    private final Random random;
    private final int maxDepth;

    public ConnectFourAI() {
        this(new Random(), DEFAULT_MAX_DEPTH);
    }

    public ConnectFourAI(Random random, int maxDepth) {
        this.random = random;
        this.maxDepth = Math.max(1, maxDepth);
    }

    public int chooseColumn(ConnectFourBoard board, ConnectFourPlayer aiPlayer, Difficulty difficulty) {
        List<Integer> validCols = board.getValidColumns();
        if (validCols.isEmpty() || board.evaluateResult().isTerminal()) {
            throw new IllegalStateException("No valid columns available");
        }

        return switch (difficulty) {
            case EASY -> validCols.get(random.nextInt(validCols.size()));
            case MEDIUM -> chooseMediumColumn(board, aiPlayer, validCols);
            case HARD -> chooseHardColumnMinimax(board.copy(), aiPlayer);
        };
    }

    private int chooseMediumColumn(ConnectFourBoard board, ConnectFourPlayer aiPlayer, List<Integer> validCols) {
        ConnectFourBoard scratch = board.copy();

        Integer winCol = findImmediateWinningColumn(scratch, aiPlayer, validCols);
        if (winCol != null) {
            return winCol;
        }

        Integer blockCol = findImmediateWinningColumn(scratch, aiPlayer.opposite(), validCols);
        if (blockCol != null) {
            return blockCol;
        }

        for (int preferred : CENTER_ORDER) {
            if (board.isValidColumn(preferred)) {
                return preferred;
            }
        }
        return validCols.getFirst();
    }

    private Integer findImmediateWinningColumn(
            ConnectFourBoard board,
            ConnectFourPlayer player,
            List<Integer> validCols
    ) {
        GameResult target = player == ConnectFourPlayer.ONE
                ? GameResult.PLAYER_ONE_WINS
                : GameResult.PLAYER_TWO_WINS;
        for (int col : validCols) {
            board.dropToken(col, player);
            boolean wins = board.evaluateResult() == target;
            board.undoColumn(col);
            if (wins) {
                return col;
            }
        }
        return null;
    }

    private int chooseHardColumnMinimax(ConnectFourBoard board, ConnectFourPlayer aiPlayer) {
        List<Integer> orderedCols = getCenterOrderedValidColumns(board);
        int bestCol = orderedCols.getFirst();
        int bestScore = Integer.MIN_VALUE;

        for (int col : orderedCols) {
            board.dropToken(col, aiPlayer);
            int score = minimaxAlphaBeta(board, maxDepth - 1, false, aiPlayer, Integer.MIN_VALUE, Integer.MAX_VALUE);
            board.undoColumn(col);
            if (score > bestScore) {
                bestScore = score;
                bestCol = col;
            }
        }
        return bestCol;
    }

    public int minimaxAlphaBeta(
            ConnectFourBoard board,
            int depth,
            boolean isMaximizing,
            ConnectFourPlayer aiPlayer,
            int alpha,
            int beta
    ) {
        GameResult result = board.evaluateResult();
        if (result.isTerminal()) {
            return scoreTerminal(result, aiPlayer, depth);
        }
        if (depth == 0) {
            return evaluateHeuristic(board, aiPlayer);
        }

        List<Integer> orderedCols = getCenterOrderedValidColumns(board);
        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int col : orderedCols) {
                board.dropToken(col, aiPlayer);
                int eval = minimaxAlphaBeta(board, depth - 1, false, aiPlayer, alpha, beta);
                board.undoColumn(col);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            ConnectFourPlayer human = aiPlayer.opposite();
            for (int col : orderedCols) {
                board.dropToken(col, human);
                int eval = minimaxAlphaBeta(board, depth - 1, true, aiPlayer, alpha, beta);
                board.undoColumn(col);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return minEval;
        }
    }

    private int scoreTerminal(GameResult result, ConnectFourPlayer aiPlayer, int remainingDepth) {
        if (result == GameResult.DRAW) {
            return 0;
        }
        GameResult aiWin = (aiPlayer == ConnectFourPlayer.ONE)
                ? GameResult.PLAYER_ONE_WINS
                : GameResult.PLAYER_TWO_WINS;
        return (result == aiWin) ? (100_000 + remainingDepth * 100) : (-100_000 - remainingDepth * 100);
    }

    private int evaluateHeuristic(ConnectFourBoard board, ConnectFourPlayer aiPlayer) {
        int score = 0;
        ConnectFourPlayer human = aiPlayer.opposite();

        // Center column control bonus
        int centerCol = ConnectFourBoard.COLS / 2;
        for (int r = 0; r < ConnectFourBoard.ROWS; r++) {
            if (board.getCell(r, centerCol) == aiPlayer) {
                score += 4;
            } else if (board.getCell(r, centerCol) == human) {
                score -= 4;
            }
        }

        // Evaluate all 4-cell windows
        for (int r = 0; r < ConnectFourBoard.ROWS; r++) {
            for (int c = 0; c <= ConnectFourBoard.COLS - 4; c++) {
                score += evaluateWindow(board, r, c, 0, 1, aiPlayer);
            }
        }
        for (int r = 0; r <= ConnectFourBoard.ROWS - 4; r++) {
            for (int c = 0; c < ConnectFourBoard.COLS; c++) {
                score += evaluateWindow(board, r, c, 1, 0, aiPlayer);
            }
        }
        for (int r = 0; r <= ConnectFourBoard.ROWS - 4; r++) {
            for (int c = 0; c <= ConnectFourBoard.COLS - 4; c++) {
                score += evaluateWindow(board, r, c, 1, 1, aiPlayer);
            }
        }
        for (int r = 3; r < ConnectFourBoard.ROWS; r++) {
            for (int c = 0; c <= ConnectFourBoard.COLS - 4; c++) {
                score += evaluateWindow(board, r, c, -1, 1, aiPlayer);
            }
        }
        return score;
    }

    private int evaluateWindow(
            ConnectFourBoard board,
            int startR,
            int startC,
            int dR,
            int dC,
            ConnectFourPlayer aiPlayer
    ) {
        int aiCount = 0;
        int humanCount = 0;
        int emptyCount = 0;
        ConnectFourPlayer human = aiPlayer.opposite();

        for (int i = 0; i < 4; i++) {
            ConnectFourPlayer cell = board.getCell(startR + i * dR, startC + i * dC);
            if (cell == aiPlayer) aiCount++;
            else if (cell == human) humanCount++;
            else emptyCount++;
        }

        if (aiCount > 0 && humanCount > 0) {
            return 0;
        }
        if (aiCount == 3 && emptyCount == 1) return 15;
        if (aiCount == 2 && emptyCount == 2) return 3;
        if (humanCount == 3 && emptyCount == 1) return -18;
        if (humanCount == 2 && emptyCount == 2) return -3;
        return 0;
    }

    private List<Integer> getCenterOrderedValidColumns(ConnectFourBoard board) {
        List<Integer> ordered = new ArrayList<>();
        for (int col : CENTER_ORDER) {
            if (board.isValidColumn(col)) {
                ordered.add(col);
            }
        }
        return ordered;
    }
}
