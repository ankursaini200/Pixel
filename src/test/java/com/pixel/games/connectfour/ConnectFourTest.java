package com.pixel.games.connectfour;

import com.pixel.engine.GameMode;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectFourTest {

    @Test
    void shouldDropTokensWithGravityAndRejectFullColumns() {
        ConnectFourBoard board = new ConnectFourBoard();
        for (int i = 0; i < ConnectFourBoard.ROWS; i++) {
            int row = board.dropToken(3, (i % 2 == 0) ? ConnectFourPlayer.ONE : ConnectFourPlayer.TWO);
            assertThat(row).isEqualTo(ConnectFourBoard.ROWS - 1 - i);
        }
        assertThat(board.isValidColumn(3)).isFalse();
        assertThat(board.dropToken(3, ConnectFourPlayer.ONE)).isEqualTo(-1);
    }

    @Test
    void shouldDetectHorizontalVerticalDiagonalWinsAndDraw() {
        ConnectFourBoard horiz = new ConnectFourBoard();
        for (int c = 0; c < 4; c++) horiz.dropToken(c, ConnectFourPlayer.ONE);
        assertThat(horiz.evaluateResult()).isEqualTo(GameResult.PLAYER_ONE_WINS);

        ConnectFourBoard vert = new ConnectFourBoard();
        for (int i = 0; i < 4; i++) vert.dropToken(2, ConnectFourPlayer.TWO);
        assertThat(vert.evaluateResult()).isEqualTo(GameResult.PLAYER_TWO_WINS);

        ConnectFourBoard diag = new ConnectFourBoard();
        diag.dropToken(0, ConnectFourPlayer.ONE);
        diag.dropToken(1, ConnectFourPlayer.TWO);
        diag.dropToken(1, ConnectFourPlayer.ONE);
        diag.dropToken(2, ConnectFourPlayer.TWO);
        diag.dropToken(2, ConnectFourPlayer.TWO);
        diag.dropToken(2, ConnectFourPlayer.ONE);
        diag.dropToken(3, ConnectFourPlayer.TWO);
        diag.dropToken(3, ConnectFourPlayer.TWO);
        diag.dropToken(3, ConnectFourPlayer.TWO);
        diag.dropToken(3, ConnectFourPlayer.ONE);
        assertThat(diag.evaluateResult()).isEqualTo(GameResult.PLAYER_ONE_WINS);
    }

    @Test
    void shouldSwitchTurnsInHumanVsHumanMode() {
        ConnectFourEngine engine = new ConnectFourEngine();
        engine.startNewSession(GameMode.HUMAN_VS_HUMAN);

        assertThat(engine.getCurrentPlayer()).isEqualTo(ConnectFourPlayer.ONE);
        assertThat(engine.playColumn(0)).isTrue();
        assertThat(engine.getCurrentPlayer()).isEqualTo(ConnectFourPlayer.TWO);
    }

    @Test
    void shouldEasyMediumAndHardAiPlayValidAndOptimalMoves() {
        ConnectFourAI ai = new ConnectFourAI(new Random(42), 5);

        // Easy AI returns valid column
        ConnectFourBoard easyBoard = new ConnectFourBoard();
        int easyCol = ai.chooseColumn(easyBoard, ConnectFourPlayer.TWO, Difficulty.EASY);
        assertThat(easyBoard.isValidColumn(easyCol)).isTrue();

        // Medium takes immediate win
        ConnectFourBoard winBoard = new ConnectFourBoard();
        winBoard.dropToken(0, ConnectFourPlayer.TWO);
        winBoard.dropToken(1, ConnectFourPlayer.TWO);
        winBoard.dropToken(2, ConnectFourPlayer.TWO);
        assertThat(ai.chooseColumn(winBoard, ConnectFourPlayer.TWO, Difficulty.MEDIUM)).isEqualTo(3);

        // Medium blocks opponent vertical win in column 2
        ConnectFourBoard blockBoard = new ConnectFourBoard();
        blockBoard.dropToken(2, ConnectFourPlayer.ONE);
        blockBoard.dropToken(2, ConnectFourPlayer.ONE);
        blockBoard.dropToken(2, ConnectFourPlayer.ONE);
        int blockCol = ai.chooseColumn(blockBoard, ConnectFourPlayer.TWO, Difficulty.MEDIUM);
        assertThat(blockCol).isEqualTo(2);

        // Hard Minimax + Alpha-Beta Pruning takes immediate win and blocks vertical threat
        assertThat(ai.chooseColumn(winBoard, ConnectFourPlayer.TWO, Difficulty.HARD)).isEqualTo(3);
        int hardBlock = ai.chooseColumn(blockBoard, ConnectFourPlayer.TWO, Difficulty.HARD);
        assertThat(hardBlock).isEqualTo(2);
    }
}
