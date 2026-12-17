package com.pixel.games.roguelikearena;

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
 * Playable Roguelike Arena game integrated with the PIXEL core game engine.
 */
@Component
public class RoguelikeArenaGame implements ArcadeGame {

    public static final String GAME_ID = "roguelike-arena";

    private final ArenaRenderer arenaRenderer = new ArenaRenderer();
    private ArenaEngine engine;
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
        return "Roguelike Arena";
    }

    @Override
    public String getCategory() {
        return "Roguelike";
    }

    @Override
    public String getDescription() {
        return "Turn-based grid survival with loot, abilities & boss waves.";
    }

    @Override
    public Set<GameMode> getSupportedModes() {
        return EnumSet.of(GameMode.SINGLE_PLAYER);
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
        this.engine = new ArenaEngine();
        this.startNanos = System.nanoTime();
        this.roundCounter++;
        this.resultReported = false;
    }

    @Override
    public void update() {
        if (engine != null && engine.getResult().isTerminal() && context != null) {
            reportOutcome(engine.getResult() == GameResult.VICTORY
                    ? GameOutcomeReport.Outcome.WIN
                    : GameOutcomeReport.Outcome.LOSS);
            context.requestFinish();
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        if (engine != null) {
            arenaRenderer.render(renderer, engine);
        }
    }

    @Override
    public void handleInput(GameInput input) {
        if (engine == null || input == null) {
            return;
        }

        if (input.key() == GameInput.Key.CHARACTER) {
            char ch = Character.toLowerCase(input.character());
            if (ch == 'i') {
                engine.toggleInventory();
                return;
            }
            if (ch == 'e') {
                engine.useSpecialAbility(Ability.WHIRLWIND);
                return;
            }
            if (ch == 'h') {
                engine.useSpecialAbility(Ability.SECOND_WIND);
                return;
            }
        }

        if (engine.isInventoryOpen()) {
            switch (input.key()) {
                case UP, W -> engine.moveInventorySelection(-1);
                case DOWN, S -> engine.moveInventorySelection(1);
                case ENTER, SPACE -> engine.useSelectedInventoryItem();
                default -> {
                }
            }
            return;
        }

        switch (input.key()) {
            case UP, W -> engine.movePlayer(0, -1);
            case DOWN, S -> engine.movePlayer(0, 1);
            case LEFT, A -> engine.movePlayer(-1, 0);
            case RIGHT, D -> engine.movePlayer(1, 0);
            case SPACE -> engine.playerBasicAttack();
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
            engine.setPaused(false);
        }
    }

    @Override
    public void shutdown() {
        if (engine != null) {
            engine.setPaused(false);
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
        int bossesDefeated = engine.getCurrentWave() / ArenaConfig.BOSS_WAVE_INTERVAL;
        if (outcome == GameOutcomeReport.Outcome.LOSS && engine.getCurrentWave() % ArenaConfig.BOSS_WAVE_INTERVAL == 0) {
            bossesDefeated = Math.max(0, bossesDefeated - 1);
        }
        context.reportResult(new GameOutcomeReport(
                context.getSessionId() + "-" + roundCounter,
                GAME_ID,
                context.getMode(),
                engine.getScore(),
                durationSec,
                outcome,
                Map.of(
                        "wave", engine.getCurrentWave(),
                        "wavesCleared", Math.max(0, engine.getCurrentWave() - 1),
                        "enemiesDefeated", engine.getEnemiesDefeated(),
                        "bossesDefeated", bossesDefeated
                )
        ));
    }
}
