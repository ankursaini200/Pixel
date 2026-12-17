package com.pixel.games.tetris;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameContext;
import com.pixel.engine.GameInput;
import com.pixel.engine.GameLoopMode;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameOutcomeReport;
import com.pixel.engine.GameRenderer;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Playable Tetris game integrated with the PIXEL core game engine.
 */
@Component
public class TetrisGame implements ArcadeGame {

    public static final String GAME_ID = "tetris";

    private final TetrisRenderer tetrisRenderer = new TetrisRenderer();
    private TetrisEngine engine;
    private GameContext context;
    private int sessionHighScore = 0;
    private long lastUpdateNanos = 0L;
    private long startNanos = 0L;
    private int roundCounter = 0;
    private boolean resultReported = false;

    @Override
    public String getId() {
        return GAME_ID;
    }

    @Override
    public String getName() {
        return "Tetris";
    }

    @Override
    public String getCategory() {
        return "Puzzle";
    }

    @Override
    public String getDescription() {
        return "Classic 10x20 falling-block puzzle with 7-bag, hold & ghost.";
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
        return TetrisConfig.TICK_INTERVAL_MS;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        this.engine = new TetrisEngine();
        this.engine.getScoreManager().setHighScore(sessionHighScore);
        this.lastUpdateNanos = System.nanoTime();
        this.startNanos = this.lastUpdateNanos;
        this.roundCounter++;
        this.resultReported = false;
    }

    @Override
    public void update() {
        if (engine == null) {
            return;
        }
        long now = System.nanoTime();
        long elapsedMs = Math.min(200L, Math.max(0L, (now - lastUpdateNanos) / 1_000_000L));
        lastUpdateNanos = now;

        boolean wasGameOver = engine.isGameOver();
        engine.update(elapsedMs);
        if (engine.getScoreManager().getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getScoreManager().getHighScore();
        }
        if (!wasGameOver && engine.isGameOver() && context != null) {
            reportOutcome(GameOutcomeReport.Outcome.COMPLETED);
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        if (engine != null) {
            tetrisRenderer.render(renderer, engine);
        }
    }

    @Override
    public void handleInput(GameInput input) {
        if (engine == null || input == null) {
            return;
        }
        switch (input.key()) {
            case LEFT, A -> engine.moveLeft();
            case RIGHT, D -> engine.moveRight();
            case DOWN, S -> engine.softDrop();
            case UP, W -> engine.rotateClockwise();
            case SPACE -> engine.hardDrop();
            case CHARACTER -> {
                char ch = Character.toLowerCase(input.character());
                if (ch == 'x') engine.rotateClockwise();
                else if (ch == 'z') engine.rotateCounterClockwise();
                else if (ch == 'c') engine.holdPiece();
            }
            default -> {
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
            lastUpdateNanos = System.nanoTime();
            engine.setPaused(false);
        }
    }

    @Override
    public void shutdown() {
        if (engine != null && engine.getScoreManager().getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getScoreManager().getHighScore();
        }
        if (engine != null && !resultReported) {
            reportOutcome(GameOutcomeReport.Outcome.INTERRUPTED);
        }
    }

    private void reportOutcome(GameOutcomeReport.Outcome outcome) {
        if (resultReported || context == null || engine == null) {
            return;
        }
        resultReported = true;
        long durationSec = Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000_000L);
        context.reportResult(new GameOutcomeReport(
                context.getSessionId() + "-" + roundCounter,
                GAME_ID,
                context.getMode(),
                engine.getScoreManager().getScore(),
                durationSec,
                outcome,
                Map.of(
                        "linesCleared", engine.getScoreManager().getLinesCleared(),
                        "level", engine.getScoreManager().getLevel()
                )
        ));
    }
}
