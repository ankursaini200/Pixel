package com.pixel.games.tictactoe;

import com.pixel.engine.GameMode;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class TicTacToeExtendedTest {

    private static final int[][][] ALL_WIN_LINES = {
            {{0, 0}, {0, 1}, {0, 2}},
            {{1, 0}, {1, 1}, {1, 2}},
            {{2, 0}, {2, 1}, {2, 2}},
            {{0, 0}, {1, 0}, {2, 0}},
            {{0, 1}, {1, 1}, {2, 1}},
            {{0, 2}, {1, 2}, {2, 2}},
            {{0, 0}, {1, 1}, {2, 2}},
            {{0, 2}, {1, 1}, {2, 0}}
    };

    @Test
    void shouldDetectAllEightWinningCombinationsForBothPlayers() {
        for (int[][] line : ALL_WIN_LINES) {
            TicTacToeBoard boardX = new TicTacToeBoard();
            TicTacToeBoard boardO = new TicTacToeBoard();
            for (int[] cell : line) {
                boardX.makeMove(new Move(cell[0], cell[1]), TicTacToePlayer.X);
                boardO.makeMove(new Move(cell[0], cell[1]), TicTacToePlayer.O);
            }
            assertThat(boardX.evaluateResult()).isEqualTo(GameResult.X_WINS);
            assertThat(boardO.evaluateResult()).isEqualTo(GameResult.O_WINS);
        }
    }

    @Test
    void shouldRejectMovesAfterGameCompletionAndSupportReset() {
        TicTacToeEngine engine = new TicTacToeEngine();
        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);

        engine.playMove(new Move(0, 0)); // X
        engine.playMove(new Move(1, 0)); // O
        engine.playMove(new Move(0, 1)); // X
        engine.playMove(new Move(1, 1)); // O
        engine.playMove(new Move(0, 2)); // X wins

        assertThat(engine.getResult()).isEqualTo(GameResult.X_WINS);
        assertThat(engine.playMove(new Move(2, 2))).isFalse();

        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);
        assertThat(engine.getResult()).isEqualTo(GameResult.IN_PROGRESS);
        assertThat(engine.getCurrentPlayer()).isEqualTo(TicTacToePlayer.X);
    }

    @Test
    void shouldHardAiNeverLoseAgainstRandomPlayer() {
        TicTacToeAI ai = new TicTacToeAI(new Random(1));
        Random rng = new Random(42);

        for (int game = 0; game < 20; game++) {
            TicTacToeBoard board = new TicTacToeBoard();
            TicTacToePlayer turn = TicTacToePlayer.X;

            while (board.evaluateResult() == GameResult.IN_PROGRESS) {
                if (turn == TicTacToePlayer.X) {
                    List<Move> moves = board.getAvailableMoves();
                    board.makeMove(moves.get(rng.nextInt(moves.size())), TicTacToePlayer.X);
                } else {
                    Move aiMove = ai.chooseMove(board, TicTacToePlayer.O, Difficulty.HARD);
                    assertThat(board.makeMove(aiMove, TicTacToePlayer.O)).isTrue();
                }
                turn = (turn == TicTacToePlayer.X) ? TicTacToePlayer.O : TicTacToePlayer.X;
            }

            assertThat(board.evaluateResult()).isNotEqualTo(GameResult.X_WINS);
        }
    }
}
