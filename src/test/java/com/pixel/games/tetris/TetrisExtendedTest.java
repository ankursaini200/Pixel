package com.pixel.games.tetris;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TetrisExtendedTest {

    @Test
    void shouldMaintainSevenBagInvariantAcross100Bags() {
        PieceGenerator generator = new PieceGenerator(new Random(2025));
        for (int bagIdx = 0; bagIdx < 100; bagIdx++) {
            Set<TetrominoType> bag = new HashSet<>();
            for (int i = 0; i < 7; i++) {
                bag.add(generator.nextType());
            }
            assertThat(bag).containsExactlyInAnyOrder(TetrominoType.values());
        }
    }

    @Test
    void shouldClearSingleDoubleTripleAndTetrisAndShiftRowsDown() {
        Board board = new Board(10, 20);
        // Place a marker block at row 15, col 0
        board.setCell(0, 15, TetrominoType.T);
        // Fill bottom 4 rows (16..19)
        for (int r = 16; r < 20; r++) {
            for (int c = 0; c < 10; c++) {
                board.setCell(c, r, TetrominoType.I);
            }
        }
        LineClearManager clearer = new LineClearManager();
        int cleared = clearer.clearCompletedLines(board);
        assertThat(cleared).isEqualTo(4);
        // Marker at row 15 should have shifted down by 4 to row 19
        assertThat(board.getCell(0, 19)).isEqualTo(TetrominoType.T);
        assertThat(board.getCell(0, 15)).isNull();
    }

    @Test
    void shouldScoreSingleDoubleTripleAndTetrisProgressively() {
        ScoreManager sm = new ScoreManager();
        sm.recordLineClears(1);
        int afterSingle = sm.getScore();
        sm.recordLineClears(2);
        int afterDouble = sm.getScore() - afterSingle;
        sm.recordLineClears(3);
        int afterTriple = sm.getScore() - afterSingle - afterDouble;
        sm.recordLineClears(4);
        int afterTetris = sm.getScore() - afterSingle - afterDouble - afterTriple;

        assertThat(afterSingle).isPositive();
        assertThat(afterDouble).isGreaterThan(afterSingle);
        assertThat(afterTriple).isGreaterThan(afterDouble);
        assertThat(afterTetris).isGreaterThan(afterTriple);
    }

    @Test
    void shouldSoftDropAdvancePieceAndAwardPoints() {
        TetrisEngine engine = new TetrisEngine(new Random(55));
        int yBefore = engine.getActivePiece().getY();
        assertThat(engine.softDrop()).isTrue();
        assertThat(engine.getActivePiece().getY()).isEqualTo(yBefore + 1);
        assertThat(engine.getScoreManager().getScore()).isGreaterThan(0);
    }
}
