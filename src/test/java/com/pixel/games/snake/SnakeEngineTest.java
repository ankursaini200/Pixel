package com.pixel.games.snake;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class SnakeEngineTest {

    private SnakeEngine engine;

    @BeforeEach
    void setUp() {
        engine = new SnakeEngine(20, 12, new Random(42));
    }

    @Test
    void shouldInitializeSnakeAtCenterWithDefaultLength() {
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(10, 6));
        assertThat(engine.getSnake().length()).isEqualTo(SnakeConfig.INITIAL_LENGTH);
        assertThat(engine.getSnake().getDirection()).isEqualTo(Direction.RIGHT);
        assertThat(engine.isGameOver()).isFalse();
    }

    @Test
    void shouldMoveInAllDirections() {
        // Starts facing RIGHT
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(11, 6));

        engine.queueDirection(Direction.UP);
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(11, 5));

        engine.queueDirection(Direction.LEFT);
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(10, 5));

        engine.queueDirection(Direction.DOWN);
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(10, 6));
    }

    @Test
    void shouldPreventInvalidReverseMovement() {
        boolean accepted = engine.queueDirection(Direction.LEFT);
        assertThat(accepted).isFalse();
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(new Position(11, 6));
    }

    @Test
    void shouldGrowAndIncreaseScoreOnFoodConsumption() {
        Position nextHead = engine.getSnake().nextHeadPosition();
        engine.placeFoodForTest(nextHead);
        int initialLength = engine.getSnake().length();

        engine.step();

        assertThat(engine.getSnake().length()).isEqualTo(initialLength + 1);
        assertThat(engine.getScore()).isEqualTo(SnakeConfig.POINTS_PER_FOOD);
        assertThat(engine.getHighScore()).isEqualTo(SnakeConfig.POINTS_PER_FOOD);
    }

    @Test
    void shouldDetectWallCollision() {
        for (int i = 0; i < 20; i++) {
            engine.step();
        }
        assertThat(engine.isGameOver()).isTrue();
        assertThat(engine.getGameOverReason()).contains("Wall collision");
    }

    @Test
    void shouldDetectSelfCollision() {
        // Grow snake enough to loop back onto itself
        for (int i = 0; i < 4; i++) {
            engine.placeFoodForTest(engine.getSnake().nextHeadPosition());
            engine.step();
        }
        engine.queueDirection(Direction.DOWN);
        engine.step();
        engine.queueDirection(Direction.LEFT);
        engine.step();
        engine.queueDirection(Direction.UP);
        engine.step();

        assertThat(engine.isGameOver()).isTrue();
        assertThat(engine.getGameOverReason()).contains("Self collision");
    }

    @Test
    void shouldIncreaseSpeedAsScoreGrows() {
        int baseInterval = engine.getCurrentTickIntervalMs();
        engine.placeFoodForTest(engine.getSnake().nextHeadPosition());
        engine.step();

        assertThat(engine.getCurrentTickIntervalMs()).isLessThan(baseInterval);
        assertThat(engine.getCurrentTickIntervalMs()).isGreaterThanOrEqualTo(SnakeConfig.MIN_TICK_INTERVAL_MS);
    }

    @Test
    void shouldResetStateWhilePreservingHighScoreOnRestart() {
        engine.placeFoodForTest(engine.getSnake().nextHeadPosition());
        engine.step();
        assertThat(engine.getScore()).isEqualTo(SnakeConfig.POINTS_PER_FOOD);

        engine.reset();

        assertThat(engine.getScore()).isZero();
        assertThat(engine.getHighScore()).isEqualTo(SnakeConfig.POINTS_PER_FOOD);
        assertThat(engine.getSnake().length()).isEqualTo(SnakeConfig.INITIAL_LENGTH);
        assertThat(engine.isGameOver()).isFalse();
    }
}
