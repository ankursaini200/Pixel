package com.pixel.games.snake;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class SnakeExtendedTest {

    @Test
    void shouldNeverSpawnFoodInsideSnakeAcrossMultiplePlacements() {
        SnakeEngine engine = new SnakeEngine(10, 10, new Random(7));
        for (int i = 0; i < 40; i++) {
            Position next = engine.getSnake().nextHeadPosition();
            if (next.x() >= 0 && next.x() < 10 && next.y() >= 0 && next.y() < 10
                    && !engine.getSnake().occupies(next)) {
                engine.placeFoodForTest(next);
                engine.step();
            }
            if (engine.isGameOver()) {
                engine.reset();
            }
            assertThat(engine.getSnake().occupies(engine.getFood().getPosition())).isFalse();
        }
    }

    @Test
    void shouldDecreaseTickIntervalAsScoreIncreasesAndRespectMinimum() {
        SnakeEngine engine = new SnakeEngine(30, 20, new Random(11));
        int initialTick = engine.getCurrentTickIntervalMs();

        for (int i = 0; i < 15; i++) {
            engine.placeFoodForTest(engine.getSnake().nextHeadPosition());
            engine.step();
            if (i % 4 == 3) {
                engine.queueDirection(engine.getSnake().getDirection() == Direction.RIGHT ? Direction.DOWN : Direction.RIGHT);
            }
        }

        assertThat(engine.getCurrentTickIntervalMs()).isLessThan(initialTick);
        assertThat(engine.getCurrentTickIntervalMs()).isGreaterThanOrEqualTo(SnakeConfig.MIN_TICK_INTERVAL_MS);
    }

    @Test
    void shouldHandlePauseResumeAndRestartCleanly() {
        SnakeEngine engine = new SnakeEngine(20, 12, new Random(42));
        engine.placeFoodForTest(engine.getSnake().nextHeadPosition());
        engine.step();
        assertThat(engine.getScore()).isGreaterThan(0);

        engine.setPaused(true);
        Position posAtPause = engine.getSnake().getHead();
        engine.step();
        assertThat(engine.getSnake().getHead()).isEqualTo(posAtPause);

        engine.setPaused(false);
        engine.step();
        assertThat(engine.getSnake().getHead()).isNotEqualTo(posAtPause);

        engine.reset();
        assertThat(engine.getScore()).isZero();
        assertThat(engine.isGameOver()).isFalse();
        assertThat(engine.getSnake().length()).isEqualTo(SnakeConfig.INITIAL_LENGTH);
    }

    @Test
    void shouldMaintainInvariantsOverRandomizedPlaythrough() {
        Random rng = new Random(2025);
        SnakeEngine engine = new SnakeEngine(16, 12, new Random(99));
        Direction[] dirs = Direction.values();

        for (int step = 0; step < 200; step++) {
            if (engine.isGameOver()) {
                engine.reset();
            }
            engine.queueDirection(dirs[rng.nextInt(dirs.length)]);
            engine.step();
            if (!engine.isGameOver()) {
                Position head = engine.getSnake().getHead();
                assertThat(head.x()).isBetween(0, 15);
                assertThat(head.y()).isBetween(0, 11);
            }
        }
    }
}
