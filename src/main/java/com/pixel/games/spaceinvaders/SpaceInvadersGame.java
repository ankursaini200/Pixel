package com.pixel.games.spaceinvaders;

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
 * Playable Space Invaders game integrated with the PIXEL core game engine.
 */
@Component
public class SpaceInvadersGame implements ArcadeGame {

    public static final String GAME_ID = "space-invaders";

    private final SpaceInvadersRenderer siRenderer = new SpaceInvadersRenderer();
    private SpaceInvadersEngine engine;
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
        return "Space Invaders";
    }

    @Override
    public String getCategory() {
        return "Shooter";
    }

    @Override
    public String getDescription() {
        return "Defend the terminal against descending alien waves.";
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
        return SpaceInvadersConfig.TICK_INTERVAL_MS;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        int targetW = SpaceInvadersConfig.DEFAULT_WIDTH;
        int targetH = SpaceInvadersConfig.DEFAULT_HEIGHT;
        if (context != null && context.getRenderer() != null) {
            targetW = Math.min(SpaceInvadersConfig.DEFAULT_WIDTH, Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH, context.getRenderer().getWidth() - 4));
            targetH = Math.min(SpaceInvadersConfig.DEFAULT_HEIGHT, Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT, context.getRenderer().getHeight() - 4));
        }
        this.engine = new SpaceInvadersEngine(targetW, targetH, SpaceInvadersConfig.WAVES_BEFORE_BOSS, new java.util.Random());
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
        double dtSeconds = Math.min(0.1, Math.max(0.01, (now - lastUpdateNanos) / 1_000_000_000.0));
        lastUpdateNanos = now;

        boolean wasTerminal = engine.isTerminalState();
        engine.update(dtSeconds);
        if (engine.getScoreManager().getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getScoreManager().getHighScore();
        }
        if (!wasTerminal && engine.isTerminalState() && context != null) {
            reportOutcome(engine.getState() == SpaceInvadersState.VICTORY
                    ? GameOutcomeReport.Outcome.WIN
                    : GameOutcomeReport.Outcome.LOSS);
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        if (engine == null) {
            return;
        }
        engine.resizePlayfield(renderer.getWidth() - 4, renderer.getHeight() - 4);
        siRenderer.render(renderer, engine);
    }

    @Override
    public void handleInput(GameInput input) {
        if (engine == null || input == null) {
            return;
        }
        switch (input.key()) {
            case LEFT, A -> engine.movePlayerLeft();
            case RIGHT, D -> engine.movePlayerRight();
            case SPACE -> engine.firePlayerProjectile();
            case ENTER -> engine.startPlaying();
            default -> {
                // Other keys handled by GameManager or ignored
            }
        }
    }

    @Override
    public void pause() {
        if (engine != null) {
            engine.pause();
        }
    }

    @Override
    public void resume() {
        if (engine != null) {
            lastUpdateNanos = System.nanoTime();
            engine.resume();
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
                        "wave", engine.getWaveManager().getCurrentWave(),
                        "enemiesDestroyed", engine.getScoreManager().getEnemiesDestroyed()
                )
        ));
    }
}
