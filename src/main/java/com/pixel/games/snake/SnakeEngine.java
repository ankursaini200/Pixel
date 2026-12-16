package com.pixel.games.snake;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Pure game logic for Snake, independent of any terminal or UI framework.
 */
public class SnakeEngine {

    private final int width;
    private final int height;
    private final Random random;
    private final Deque<Direction> directionQueue = new ArrayDeque<>(2);

    private Snake snake;
    private Food food;
    private int score;
    private int highScore;
    private boolean gameOver;
    private boolean paused;
    private String gameOverReason = "";

    public SnakeEngine() {
        this(SnakeConfig.DEFAULT_WIDTH, SnakeConfig.DEFAULT_HEIGHT, new Random());
    }

    public SnakeEngine(int width, int height, Random random) {
        this.width = width;
        this.height = height;
        this.random = random;
        reset();
    }

    public void reset() {
        Position startHead = new Position(width / 2, height / 2);
        this.snake = new Snake(startHead, SnakeConfig.INITIAL_LENGTH, Direction.RIGHT);
        this.directionQueue.clear();
        this.score = 0;
        this.gameOver = false;
        this.paused = false;
        this.gameOverReason = "";
        this.food = new Food(spawnFoodPosition());
    }

    public boolean queueDirection(Direction nextDirection) {
        if (nextDirection == null || gameOver || paused) {
            return false;
        }
        Direction reference = directionQueue.isEmpty() ? snake.getDirection() : directionQueue.peekLast();
        if (reference == nextDirection || reference.isOpposite(nextDirection)) {
            return false;
        }
        if (directionQueue.size() < 2) {
            directionQueue.addLast(nextDirection);
            return true;
        }
        return false;
    }

    public void step() {
        if (gameOver || paused) {
            return;
        }

        if (!directionQueue.isEmpty()) {
            snake.setDirection(directionQueue.pollFirst());
        }

        Position nextHead = snake.nextHeadPosition();

        if (isOutOfBounds(nextHead)) {
            triggerGameOver("Wall collision!");
            return;
        }

        boolean willEat = nextHead.equals(food.getPosition());
        if (snake.willCollideWithSelf(nextHead, willEat)) {
            triggerGameOver("Self collision!");
            return;
        }

        snake.move(willEat);

        if (willEat) {
            score += SnakeConfig.POINTS_PER_FOOD;
            if (score > highScore) {
                highScore = score;
            }
            Position nextFood = spawnFoodPosition();
            if (nextFood == null) {
                triggerGameOver("Board cleared — You Win!");
            } else {
                food.setPosition(nextFood);
            }
        }
    }

    private void triggerGameOver(String reason) {
        this.gameOver = true;
        this.gameOverReason = reason;
    }

    private boolean isOutOfBounds(Position pos) {
        return pos.x() < 0 || pos.x() >= width || pos.y() < 0 || pos.y() >= height;
    }

    private Position spawnFoodPosition() {
        int totalCells = width * height;
        if (snake.length() >= totalCells) {
            return null;
        }
        // Fast random probing first to avoid allocating a full cell list on most spawns
        for (int attempt = 0; attempt < 32; attempt++) {
            Position candidate = new Position(random.nextInt(width), random.nextInt(height));
            if (!snake.occupies(candidate)) {
                return candidate;
            }
        }
        List<Position> freeCells = new ArrayList<>(totalCells - snake.length());
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position p = new Position(x, y);
                if (!snake.occupies(p)) {
                    freeCells.add(p);
                }
            }
        }
        return freeCells.isEmpty() ? null : freeCells.get(random.nextInt(freeCells.size()));
    }

    public int getCurrentTickIntervalMs() {
        int foodEaten = score / SnakeConfig.POINTS_PER_FOOD;
        int interval = SnakeConfig.BASE_TICK_INTERVAL_MS - (foodEaten * SnakeConfig.SPEED_STEP_MS);
        return Math.max(SnakeConfig.MIN_TICK_INTERVAL_MS, interval);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Snake getSnake() {
        return snake;
    }

    public Food getFood() {
        return food;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = Math.max(this.highScore, highScore);
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getGameOverReason() {
        return gameOverReason;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public void placeFoodForTest(Position position) {
        this.food.setPosition(position);
    }
}
