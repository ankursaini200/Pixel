package com.pixel.games.connectfour;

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
 * Playable Connect Four game integrated with the PIXEL core game engine.
 */
@Component
public class ConnectFourGame implements ArcadeGame {

    public static final String GAME_ID = "connect-four";

    private final ConnectFourEngine engine = new ConnectFourEngine();
    private final ConnectFourRenderer c4Renderer = new ConnectFourRenderer();
    private GameContext context;
    private long startNanos = 0L;
    private int roundCounter = 0;
    private boolean resultReported = false;

    @Override
    public String getId() {
        return GAME_ID;
    }

    @Override
    public String getName() {
        return "Connect Four";
    }

    @Override
    public String getCategory() {
        return "Strategy";
    }

    @Override
    public String getDescription() {
        return "Drop tokens into a 7x6 grid and connect four in a row.";
    }

    @Override
    public Set<GameMode> getSupportedModes() {
        return EnumSet.of(GameMode.HUMAN_VS_HUMAN, GameMode.HUMAN_VS_COMPUTER);
    }

    @Override
    public GameLoopMode getLoopMode() {
        return GameLoopMode.TURN_BASED;
    }

    @Override
    public int getTickIntervalMs() {
        return 50;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        this.startNanos = System.nanoTime();
        this.roundCounter++;
        this.resultReported = false;
        if (engine.getMode() == context.getMode() && !engine.isSelectingDifficulty() && engine.getResult().isTerminal()) {
            engine.startRematch();
        } else {
            engine.startNewSession(context.getMode());
        }
    }

    @Override
    public void update() {
        if (engine.getResult().isTerminal() && context != null) {
            reportTerminalOutcome();
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        c4Renderer.render(renderer, engine);
    }

    @Override
    public void handleInput(GameInput input) {
        if (input == null) {
            return;
        }
        if (engine.isSelectingDifficulty()) {
            switch (input.key()) {
                case UP, W -> engine.moveDifficultySelection(-1);
                case DOWN, S -> engine.moveDifficultySelection(1);
                case ENTER, SPACE -> engine.confirmDifficulty();
                default -> {
                }
            }
            return;
        }

        switch (input.key()) {
            case LEFT, A -> engine.moveColumnSelection(-1);
            case RIGHT, D -> engine.moveColumnSelection(1);
            case ENTER, SPACE -> engine.dropAtSelectedColumn();
            case CHARACTER -> {
                char ch = input.character();
                if (ch >= '1' && ch <= '7') {
                    engine.playColumn(ch - '1');
                }
            }
            default -> {
            }
        }
    }

    @Override
    public void pause() {
        engine.setPaused(true);
    }

    @Override
    public void resume() {
        engine.setPaused(false);
    }

    @Override
    public void shutdown() {
        engine.setPaused(false);
        if (!resultReported) {
            reportTerminalOutcome();
        }
    }

    private void reportTerminalOutcome() {
        if (resultReported || context == null) {
            return;
        }
        resultReported = true;
        long durationSec = Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000_000L);
        GameOutcomeReport.Outcome outcome = switch (engine.getResult()) {
            case PLAYER_ONE_WINS -> GameOutcomeReport.Outcome.WIN;
            case PLAYER_TWO_WINS -> GameOutcomeReport.Outcome.LOSS;
            case DRAW -> GameOutcomeReport.Outcome.DRAW;
            case IN_PROGRESS -> GameOutcomeReport.Outcome.INTERRUPTED;
        };
        int score = outcome == GameOutcomeReport.Outcome.WIN ? 150 : (outcome == GameOutcomeReport.Outcome.DRAW ? 60 : 0);
        int hardWin = (context.getMode() == GameMode.HUMAN_VS_COMPUTER
                && outcome == GameOutcomeReport.Outcome.WIN
                && engine.getDifficulty() == Difficulty.HARD) ? 1 : 0;

        context.reportResult(new GameOutcomeReport(
                context.getSessionId() + "-" + roundCounter,
                GAME_ID,
                context.getMode(),
                score,
                durationSec,
                outcome,
                Map.of("aiHardWin", hardWin)
        ));
    }
}
