package com.pixel.games.tictactoe;

import java.util.List;
import java.util.Random;

/**
 * AI opponent for Tic-Tac-Toe supporting Easy, Medium, and Hard (Minimax + Alpha-Beta Pruning).
 */
public class TicTacToeAI {

    private static final List<Move> CORNERS = List.of(
            new Move(0, 0),
            new Move(0, 2),
            new Move(2, 0),
            new Move(2, 2)
    );

    private final Random random;

    public TicTacToeAI() {
        this(new Random());
    }

    public TicTacToeAI(Random random) {
        this.random = random;
    }

    public Move chooseMove(TicTacToeBoard board, TicTacToePlayer aiPlayer, Difficulty difficulty) {
        if (board == null || aiPlayer == null || difficulty == null) {
            throw new IllegalArgumentException("Board, AI player, and difficulty must not be null");
        }
        List<Move> available = board.getAvailableMoves();
        if (available.isEmpty() || board.evaluateResult().isTerminal()) {
            throw new IllegalStateException("No valid moves available on board");
        }

        return switch (difficulty) {
            case EASY -> chooseRandomMove(available);
            case MEDIUM -> chooseMediumMove(board, aiPlayer, available);
            case HARD -> chooseBestMoveMinimax(board.copy(), aiPlayer, available);
        };
    }

    private Move chooseRandomMove(List<Move> available) {
        return available.get(random.nextInt(available.size()));
    }

    private Move chooseMediumMove(TicTacToeBoard board, TicTacToePlayer aiPlayer, List<Move> available) {
        TicTacToeBoard scratch = board.copy();

        // 1. Take immediate winning move if available
        Move winningMove = findImmediateWinningMove(scratch, aiPlayer, available);
        if (winningMove != null) {
            return winningMove;
        }

        // 2. Block immediate opponent winning move
        Move blockingMove = findImmediateWinningMove(scratch, aiPlayer.opposite(), available);
        if (blockingMove != null) {
            return blockingMove;
        }

        // 3. Prefer center
        Move center = new Move(1, 1);
        if (board.isValidMove(center)) {
            return center;
        }

        // 4. Prefer available corners
        for (Move corner : CORNERS) {
            if (board.isValidMove(corner)) {
                return corner;
            }
        }

        // 5. Fallback to any valid move
        return chooseRandomMove(available);
    }

    private Move findImmediateWinningMove(
            TicTacToeBoard board,
            TicTacToePlayer player,
            List<Move> available
    ) {
        GameResult targetResult = (player == TicTacToePlayer.X) ? GameResult.X_WINS : GameResult.O_WINS;
        for (Move move : available) {
            board.makeMove(move, player);
            boolean wins = board.evaluateResult() == targetResult;
            board.undoMove(move);
            if (wins) {
                return move;
            }
        }
        return null;
    }

    private Move chooseBestMoveMinimax(
            TicTacToeBoard board,
            TicTacToePlayer aiPlayer,
            List<Move> available
    ) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = available.getFirst();

        for (Move move : available) {
            board.makeMove(move, aiPlayer);
            int score = minimaxAlphaBeta(board, 0, false, aiPlayer, Integer.MIN_VALUE, Integer.MAX_VALUE);
            board.undoMove(move);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimaxAlphaBeta(
            TicTacToeBoard board,
            int depth,
            boolean isMaximizing,
            TicTacToePlayer aiPlayer,
            int alpha,
            int beta
    ) {
        GameResult result = board.evaluateResult();
        if (result.isTerminal()) {
            return evaluateTerminalScore(result, aiPlayer, depth);
        }

        List<Move> available = board.getAvailableMoves();
        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : available) {
                board.makeMove(move, aiPlayer);
                int eval = minimaxAlphaBeta(board, depth + 1, false, aiPlayer, alpha, beta);
                board.undoMove(move);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            TicTacToePlayer human = aiPlayer.opposite();
            for (Move move : available) {
                board.makeMove(move, human);
                int eval = minimaxAlphaBeta(board, depth + 1, true, aiPlayer, alpha, beta);
                board.undoMove(move);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return minEval;
        }
    }

    /**
     * Evaluates a terminal board outcome from the AI player's perspective.
     * Prefers faster wins and slower losses.
     */
    public int evaluateTerminalScore(GameResult result, TicTacToePlayer aiPlayer, int depth) {
        if (result == GameResult.DRAW) {
            return 0;
        }
        GameResult aiWin = (aiPlayer == TicTacToePlayer.X) ? GameResult.X_WINS : GameResult.O_WINS;
        if (result == aiWin) {
            return 10 - depth;
        }
        return depth - 10;
    }
}
