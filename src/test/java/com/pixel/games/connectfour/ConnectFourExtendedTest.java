package com.pixel.games.connectfour;

import com.pixel.engine.GameMode;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectFourExtendedTest {

    @Test
    void shouldDetectAntiDiagonalWinAndDrawAndRejectOutOfBoundsColumns() {
        ConnectFourBoard board = new ConnectFourBoard();
        assertThat(board.isValidColumn(-1)).isFalse();
        assertThat(board.isValidColumn(ConnectFourBoard.COLS)).isFalse();
        assertThat(board.dropToken(-1, ConnectFourPlayer.ONE)).isEqualTo(-1);
        assertThat(board.dropToken(7, ConnectFourPlayer.ONE)).isEqualTo(-1);

        // Anti-diagonal win for PLAYER_TWO: (2,3), (3,2), (4,1), (5,0)
        // Col 3: P2 at bottom (row 5) -> wait: let's build (5,0), (4,1), (3,2), (2,3)
        board.dropToken(0, ConnectFourPlayer.TWO); // (5,0)
        board.dropToken(1, ConnectFourPlayer.ONE);
        board.dropToken(1, ConnectFourPlayer.TWO); // (4,1)
        board.dropToken(2, ConnectFourPlayer.ONE);
        board.dropToken(2, ConnectFourPlayer.ONE);
        board.dropToken(2, ConnectFourPlayer.TWO); // (3,2)
        board.dropToken(3, ConnectFourPlayer.ONE);
        board.dropToken(3, ConnectFourPlayer.ONE);
        board.dropToken(3, ConnectFourPlayer.ONE);
        board.dropToken(3, ConnectFourPlayer.TWO); // (2,3)

        assertThat(board.evaluateResult()).isEqualTo(GameResult.PLAYER_TWO_WINS);
    }

    @Test
    void shouldDetectDrawOnFullBoardWithoutFourInARow() {
        ConnectFourBoard board = new ConnectFourBoard();
        // Known draw pattern for 7x6: alternate pairs of columns with staggered rows
        ConnectFourPlayer[][] pattern = {
                {ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE},
                {ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE},
                {ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO},
                {ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO},
                {ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE},
                {ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE, ConnectFourPlayer.TWO, ConnectFourPlayer.ONE}
        };
        for (int r = ConnectFourBoard.ROWS - 1; r >= 0; r--) {
            for (int c = 0; c < ConnectFourBoard.COLS; c++) {
                board.dropToken(c, pattern[r][c]);
            }
        }
        assertThat(board.evaluateResult()).isEqualTo(GameResult.DRAW);
    }

    @Test
    void shouldHardAiTakeImmediateWinAndBlockImmediateThreat() {
        ConnectFourAI ai = new ConnectFourAI(new Random(9), 4);

        // Immediate win for TWO at col 3
        ConnectFourBoard winBoard = new ConnectFourBoard();
        winBoard.dropToken(0, ConnectFourPlayer.TWO);
        winBoard.dropToken(1, ConnectFourPlayer.TWO);
        winBoard.dropToken(2, ConnectFourPlayer.TWO);
        assertThat(ai.chooseColumn(winBoard, ConnectFourPlayer.TWO, Difficulty.HARD)).isEqualTo(3);

        // Immediate block of ONE at col 4
        ConnectFourBoard blockBoard = new ConnectFourBoard();
        blockBoard.dropToken(4, ConnectFourPlayer.ONE);
        blockBoard.dropToken(4, ConnectFourPlayer.ONE);
        blockBoard.dropToken(4, ConnectFourPlayer.ONE);
        assertThat(ai.chooseColumn(blockBoard, ConnectFourPlayer.TWO, Difficulty.HARD)).isEqualTo(4);
    }

    @Test
    void shouldResetEngineStateOnRestart() {
        ConnectFourEngine engine = new ConnectFourEngine();
        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);
        engine.playColumn(3);
        assertThat(engine.getCurrentPlayer()).isEqualTo(ConnectFourPlayer.TWO);

        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);
        assertThat(engine.getCurrentPlayer()).isEqualTo(ConnectFourPlayer.ONE);
        assertThat(engine.getResult()).isEqualTo(GameResult.IN_PROGRESS);
    }
}
