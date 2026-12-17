package com.pixel.games.pacman;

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
 * Playable PAC-MAN arcade game integrated with the PIXEL core game engine.
 */
@Component
public class PacManGame implements ArcadeGame {

    public static final String GAME_ID = "pac-man";

    private final PacManRenderer pacManRenderer = new PacManRenderer();
    private PacManEngine engine;
    private GameContext context;
    private int sessionHighScore = 0;
    private long startNanos = 0L;
    private int roundCounter = 0;
    private boolean resultReported = false;

    @Override
    public String getId() {
        return GAME_ID;
    }

    @Override
    public String getName() {
        return "PAC-MAN";
    }

    @Override
    public String getCategory() {
        return "Arcade";
    }

    @Override
    public String getDescription() {
        return "Classic maze chase with four ghosts, power pellets & fruit.";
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
        return engine != null ? engine.getCurrentTickIntervalMs() : PacManConfig.BASE_TICK_INTERVAL_MS;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        this.engine = new PacManEngine();
        this.engine.setHighScore(sessionHighScore);
        this.startNanos = System.nanoTime();
        this.roundCounter++;
        this.resultReported = false;
    }

    @Override
    public void update() {
        if (engine == null) {
            return;
        }
        boolean wasTerminal = engine.isTerminalState();
        engine.step();
        if (engine.getHighScore() > sessionHighScore) {
            sessionHighScore = engine.getHighScore();
        }
        if (!wasTerminal && engine.isTerminalState() && context != null) {
            reportOutcome(engine.getState() == PacManState.VICTORY
                    ? GameOutcomeReport.Outcome.WIN
                    : GameOutcomeReport.Outcome.LOSS);
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        if (engine != null) {
            pacManRenderer.render(renderer, engine);
        }
    }

    @Override
    public void handleInput(GameInput input) {
        if (engine == null || input == null) {
            return;
        }
        switch (input.key()) {
            case UP, W -> engine.requestDirection(Direction.UP);
            case DOWN, S -> engine.requestDirection(Direction.DOWN);
            case LEFT, A -> engine.requestDirection(Direction.LEFT);
            case RIGHT, D -> engine.requestDirection(Direction.RIGHT);
            case ENTER, SPACE -> engine.startPlaying();
            default -> {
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
            engine.resume();
        }
    }

    @Override
    public void shutdown() {
        if (engine != null) {
            if (engine.getHighScore() > sessionHighScore) {
                sessionHighScore = engine.getHighScore();
            }
            if (!resultReported) {
                reportOutcome(GameOutcomeReport.Outcome.INTERRUPTED);
            }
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
                engine.getScore(),
                durationSec,
                outcome,
                Map.of(
                        "level", engine.getLevel(),
                        "pelletsCollected", engine.getPelletsCollected(),
                        "ghostsEaten", engine.getGhostsEaten(),
                        "fruitsCollected", engine.getFruitsCollected()
                )
        ));
    }
}
