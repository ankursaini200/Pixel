package com.pixel.games.tictactoe;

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
 * Playable 3x3 Tic-Tac-Toe game integrated with the PIXEL core game engine.
 */
@Component
public class TicTacToeGame implements ArcadeGame {

    public static final String GAME_ID = "tic-tac-toe";

    private final TicTacToeEngine engine = new TicTacToeEngine();
    private final TicTacToeRenderer tttRenderer = new TicTacToeRenderer();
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
        return "Tic-Tac-Toe";
    }

    @Override
    public String getCategory() {
        return "Strategy";
    }

    @Override
    public String getDescription() {
        return "Tactical 3x3 duel against an AI opponent or local player.";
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
        tttRenderer.render(renderer, engine);
    }

    @Override
    public void handleInput(GameInput input) {
        if (input == null) {
            return;
        }
        if (engine.isSelectingDifficulty()) {
            handleDifficultyInput(input);
            return;
        }
        switch (input.key()) {
            case UP, W -> engine.moveCursor(-1, 0);
            case DOWN, S -> engine.moveCursor(1, 0);
            case LEFT, A -> engine.moveCursor(0, -1);
            case RIGHT, D -> engine.moveCursor(0, 1);
            case ENTER, SPACE -> engine.playAtCursor();
            case CHARACTER -> handleNumericShortcut(input.character());
            default -> {
                // Ignored
            }
        }
    }

    private void handleDifficultyInput(GameInput input) {
        switch (input.key()) {
            case UP, W -> engine.moveDifficultySelection(-1);
            case DOWN, S -> engine.moveDifficultySelection(1);
            case ENTER, SPACE -> engine.confirmDifficulty();
            case CHARACTER -> {
                if (input.character() == '1') {
                    engine.setDifficulty(Difficulty.EASY);
                    engine.confirmDifficulty();
                } else if (input.character() == '2') {
                    engine.setDifficulty(Difficulty.MEDIUM);
                    engine.confirmDifficulty();
                } else if (input.character() == '3') {
                    engine.setDifficulty(Difficulty.HARD);
                    engine.confirmDifficulty();
                }
            }
            default -> {
            }
        }
    }

    private void handleNumericShortcut(char ch) {
        if (ch >= '1' && ch <= '9') {
            int idx = ch - '1';
            engine.playMove(new Move(idx / 3, idx % 3));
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
            case X_WINS -> GameOutcomeReport.Outcome.WIN;
            case O_WINS -> GameOutcomeReport.Outcome.LOSS;
            case DRAW -> GameOutcomeReport.Outcome.DRAW;
            case IN_PROGRESS -> GameOutcomeReport.Outcome.INTERRUPTED;
        };
        int score = outcome == GameOutcomeReport.Outcome.WIN ? 100 : (outcome == GameOutcomeReport.Outcome.DRAW ? 50 : 0);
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
