package com.pixel.games.tictactoe;

import com.pixel.engine.GameMode;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class TicTacToeTest {

    @Test
    void shouldValidateMovesAndRejectOccupiedCells() {
        TicTacToeBoard board = new TicTacToeBoard();
        assertThat(board.isValidMove(new Move(0, 0))).isTrue();
        assertThat(board.isValidMove(new Move(-1, 0))).isFalse();
        assertThat(board.isValidMove(new Move(3, 3))).isFalse();

        assertThat(board.makeMove(new Move(1, 1), TicTacToePlayer.X)).isTrue();
        assertThat(board.isValidMove(new Move(1, 1))).isFalse();
        assertThat(board.makeMove(new Move(1, 1), TicTacToePlayer.O)).isFalse();
    }

    @Test
    void shouldDetectHorizontalVerticalDiagonalWinsAndDraw() {
        TicTacToeBoard horiz = new TicTacToeBoard();
        horiz.makeMove(new Move(0, 0), TicTacToePlayer.X);
        horiz.makeMove(new Move(0, 1), TicTacToePlayer.X);
        horiz.makeMove(new Move(0, 2), TicTacToePlayer.X);
        assertThat(horiz.evaluateResult()).isEqualTo(GameResult.X_WINS);

        TicTacToeBoard vert = new TicTacToeBoard();
        vert.makeMove(new Move(0, 2), TicTacToePlayer.O);
        vert.makeMove(new Move(1, 2), TicTacToePlayer.O);
        vert.makeMove(new Move(2, 2), TicTacToePlayer.O);
        assertThat(vert.evaluateResult()).isEqualTo(GameResult.O_WINS);

        TicTacToeBoard diag = new TicTacToeBoard();
        diag.makeMove(new Move(0, 0), TicTacToePlayer.X);
        diag.makeMove(new Move(1, 1), TicTacToePlayer.X);
        diag.makeMove(new Move(2, 2), TicTacToePlayer.X);
        assertThat(diag.evaluateResult()).isEqualTo(GameResult.X_WINS);

        TicTacToeBoard draw = new TicTacToeBoard();
        draw.makeMove(new Move(0, 0), TicTacToePlayer.X);
        draw.makeMove(new Move(0, 1), TicTacToePlayer.O);
        draw.makeMove(new Move(0, 2), TicTacToePlayer.X);
        draw.makeMove(new Move(1, 0), TicTacToePlayer.X);
        draw.makeMove(new Move(1, 1), TicTacToePlayer.O);
        draw.makeMove(new Move(1, 2), TicTacToePlayer.O);
        draw.makeMove(new Move(2, 0), TicTacToePlayer.O);
        draw.makeMove(new Move(2, 1), TicTacToePlayer.X);
        draw.makeMove(new Move(2, 2), TicTacToePlayer.X);
        assertThat(draw.evaluateResult()).isEqualTo(GameResult.DRAW);
    }

    @Test
    void shouldSwitchTurnsInHumanVsHumanMode() {
        TicTacToeEngine engine = new TicTacToeEngine();
        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);

        assertThat(engine.getCurrentPlayer()).isEqualTo(TicTacToePlayer.X);
        assertThat(engine.playMove(new Move(0, 0))).isTrue();
        assertThat(engine.getCurrentPlayer()).isEqualTo(TicTacToePlayer.O);

        // Occupied cell should not switch turn
        assertThat(engine.playMove(new Move(0, 0))).isFalse();
        assertThat(engine.getCurrentPlayer()).isEqualTo(TicTacToePlayer.O);
    }

    @Test
    void shouldEasyAiAlwaysReturnValidMove() {
        TicTacToeBoard board = new TicTacToeBoard();
        board.makeMove(new Move(1, 1), TicTacToePlayer.X);
        TicTacToeAI ai = new TicTacToeAI(new Random(7));

        Move move = ai.chooseMove(board, TicTacToePlayer.O, Difficulty.EASY);
        assertThat(board.isValidMove(move)).isTrue();
    }

    @Test
    void shouldMediumAiTakeWinAndBlockOpponent() {
        TicTacToeAI ai = new TicTacToeAI(new Random(1));

        // Immediate winning move for O
        TicTacToeBoard winBoard = new TicTacToeBoard();
        winBoard.makeMove(new Move(0, 0), TicTacToePlayer.O);
        winBoard.makeMove(new Move(0, 1), TicTacToePlayer.O);
        winBoard.makeMove(new Move(1, 0), TicTacToePlayer.X);
        assertThat(ai.chooseMove(winBoard, TicTacToePlayer.O, Difficulty.MEDIUM))
                .isEqualTo(new Move(0, 2));

        // Immediate block against X
        TicTacToeBoard blockBoard = new TicTacToeBoard();
        blockBoard.makeMove(new Move(2, 0), TicTacToePlayer.X);
        blockBoard.makeMove(new Move(2, 1), TicTacToePlayer.X);
        blockBoard.makeMove(new Move(0, 0), TicTacToePlayer.O);
        assertThat(ai.chooseMove(blockBoard, TicTacToePlayer.O, Difficulty.MEDIUM))
                .isEqualTo(new Move(2, 2));
    }

    @Test
    void shouldHardAiMakeOptimalDecisionsAndEvaluateTerminalStates() {
        TicTacToeAI ai = new TicTacToeAI();

        assertThat(ai.evaluateTerminalScore(GameResult.O_WINS, TicTacToePlayer.O, 2)).isEqualTo(8);
        assertThat(ai.evaluateTerminalScore(GameResult.X_WINS, TicTacToePlayer.O, 2)).isEqualTo(-8);
        assertThat(ai.evaluateTerminalScore(GameResult.DRAW, TicTacToePlayer.O, 4)).isZero();

        // Must block immediate threat
        TicTacToeBoard board = new TicTacToeBoard();
        board.makeMove(new Move(0, 0), TicTacToePlayer.X);
        board.makeMove(new Move(1, 1), TicTacToePlayer.X);
        board.makeMove(new Move(0, 2), TicTacToePlayer.O);
        assertThat(ai.chooseMove(board, TicTacToePlayer.O, Difficulty.HARD))
                .isEqualTo(new Move(2, 2));
    }
}
