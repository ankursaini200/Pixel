package com.pixel.games.tetris;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TetrisEngineTest {

    private TetrisEngine engine;

    @BeforeEach
    void setUp() {
        engine = new TetrisEngine(new Random(99));
    }

    @Test
    void shouldInitialize10x20BoardAndSevenBagRandomizer() {
        assertThat(engine.getBoard().getWidth()).isEqualTo(10);
        assertThat(engine.getBoard().getHeight()).isEqualTo(20);
        assertThat(engine.getActivePiece()).isNotNull();

        PieceGenerator generator = new PieceGenerator(new Random(123));
        Set<TetrominoType> bag = new HashSet<>();
        for (int i = 0; i < 7; i++) {
            bag.add(generator.nextType());
        }
        assertThat(bag).containsExactlyInAnyOrder(TetrominoType.values());
    }

    @Test
    void shouldMoveRotateRespectWallAndFloorCollisions() {
        int startX = engine.getActivePiece().getX();
        assertThat(engine.moveLeft()).isTrue();
        assertThat(engine.getActivePiece().getX()).isEqualTo(startX - 1);

        assertThat(engine.moveRight()).isTrue();
        assertThat(engine.getActivePiece().getX()).isEqualTo(startX);

        assertThat(engine.rotateClockwise()).isTrue();
        assertThat(engine.rotateCounterClockwise()).isTrue();

        for (int i = 0; i < 20; i++) {
            engine.moveLeft();
        }
        assertThat(engine.getActivePiece().getX()).isGreaterThanOrEqualTo(-2);
    }

    @Test
    void shouldClearCompletedLinesCalculateScoreAndLevelUp() {
        Board board = engine.getBoard();
        for (int c = 0; c < board.getWidth(); c++) {
            board.setCell(c, board.getHeight() - 1, TetrominoType.I);
        }
        LineClearManager clearer = new LineClearManager();
        int cleared = clearer.clearCompletedLines(board);
        assertThat(cleared).isEqualTo(1);

        ScoreManager sm = new ScoreManager();
        sm.recordLineClears(4); // Tetris = 800
        assertThat(sm.getScore()).isEqualTo(800);
        sm.recordLineClears(4);
        sm.recordLineClears(2); // 10 lines -> level 2
        assertThat(sm.getLevel()).isEqualTo(2);
    }

    @Test
    void shouldSupportGhostPieceHoldRestrictionHardDropAndRestart() {
        int ghostY = engine.getGhostY();
        assertThat(ghostY).isGreaterThan(engine.getActivePiece().getY());

        assertThat(engine.holdPiece()).isTrue();
        assertThat(engine.getHeldPieceType()).isNotNull();
        // Cannot hold twice in the same turn
        assertThat(engine.holdPiece()).isFalse();

        int dropped = engine.hardDrop();
        assertThat(dropped).isGreaterThan(0);
        assertThat(engine.getScoreManager().getScore()).isGreaterThan(0);
        assertThat(engine.isHoldUsedThisTurn()).isFalse();

        engine.reset();
        assertThat(engine.getScoreManager().getScore()).isZero();
        assertThat(engine.getHeldPieceType()).isNull();
        assertThat(engine.isGameOver()).isFalse();
    }

    @Test
    void shouldDetectGameOverWhenTopRowsAreBlocked() {
        Board board = engine.getBoard();
        // Block spawn zone without completing full 10-cell rows
        for (int c = 1; c < board.getWidth(); c++) {
            board.setCell(c, 0, TetrominoType.O);
            board.setCell(c, 1, TetrominoType.O);
        }
        engine.hardDrop();
        assertThat(engine.isGameOver()).isTrue();
    }
}
