package com.pixel.games.snake;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameContext;
import com.pixel.engine.GameInput;
import com.pixel.engine.GameLoopMode;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

/**
 * Playable Snake game integrated with the PIXEL core game engine.
 */
@Component
public class SnakeGame implements ArcadeGame {

    public static final String GAME_ID = "snake";

    private final SnakeRenderer snakeRenderer = new SnakeRenderer();
    private SnakeEngine engine;
    private GameContext context;
    private int sessionHighScore = 0;

    @Override
    public String getId() {
        return GAME_ID;
    }

    @Override
    public String getName() {
        return "Snake";
    }

    @Override
    public String getCategory() {
        return "Arcade";
    }

    @Override
    public String getDescription() {
        return "Classic grid-based serpent survival with growing speed.";
    }

    @Override
    public Set<GameMode> getSupportedModes() {
        return EnumSet.of(GameMode.SINGLE_PLAYER);
    }

    @Override
    public GameLoopMode getLoopMode() {
        return GameLoopMode.REAL_TIME;
    }

    @Override
    public int getTickIntervalMs() {
        return engine != null ? engine.getCurrentTickIntervalMs() : SnakeConfig.BASE_TICK_INTERVAL_MS;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        this.engine = new SnakeEngine();
        this.engine.setHighScore(sessionHighScore);
    }

    @Override
    public void update() {
        if (engine == null) {
            return;
        }
        boolean wasGameOver = engine.isGameOver();
        engine.step();
        if (engine.getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getHighScore();
        }
        if (!wasGameOver && engine.isGameOver() && context != null) {
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        if (engine != null) {
            snakeRenderer.render(renderer, engine);
        }
    }

    @Override
    public void handleInput(GameInput input) {
        if (engine == null || input == null) {
            return;
        }
        switch (input.key()) {
            case UP, W -> engine.queueDirection(Direction.UP);
            case DOWN, S -> engine.queueDirection(Direction.DOWN);
            case LEFT, A -> engine.queueDirection(Direction.LEFT);
            case RIGHT, D -> engine.queueDirection(Direction.RIGHT);
            default -> {
                // Other keys ignored
            }
        }
    }

    @Override
    public void pause() {
        if (engine != null) {
            engine.setPaused(true);
        }
    }

    @Override
    public void resume() {
        if (engine != null) {
            engine.setPaused(false);
        }
    }

    @Override
    public void shutdown() {
        if (engine != null && engine.getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getHighScore();
        }
    }
}
