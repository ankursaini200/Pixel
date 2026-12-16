package com.pixel.games;

import com.pixel.engine.ArcadeGame;
import com.pixel.engine.GameColor;
import com.pixel.engine.GameContext;
import com.pixel.engine.GameInput;
import com.pixel.engine.GameLoopMode;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;

import java.util.EnumSet;
import java.util.Set;

/**
 * Diagnostic game used in Phase 2 unit tests to verify the full game engine lifecycle.
 */
public class TestLifecycleGame implements ArcadeGame {

    public static final String GAME_ID = "engine-test";

    private GameContext context;
    private long tickCount = 0;
    private int cursorX = 10;
    private int cursorY = 5;
    private String lastInput = "NONE";
    private boolean paused = false;
    private boolean finished = false;
    private boolean shutdownCalled = false;

    @Override
    public String getId() {
        return GAME_ID;
    }

    @Override
    public String getName() {
        return "Engine Testbed";
    }

    @Override
    public String getCategory() {
        return "Diagnostic";
    }

    @Override
    public String getDescription() {
        return "Phase 2 testbed verifying lifecycle, input, pause & game loop.";
    }

    @Override
    public Set<GameMode> getSupportedModes() {
        return EnumSet.of(GameMode.SINGLE_PLAYER, GameMode.HUMAN_VS_HUMAN);
    }

    @Override
    public GameLoopMode getLoopMode() {
        return GameLoopMode.REAL_TIME;
    }

    @Override
    public int getTickIntervalMs() {
        return 100;
    }

    @Override
    public void initialize(GameContext context) {
        this.context = context;
        this.tickCount = 0;
        this.cursorX = 10;
        this.cursorY = 5;
        this.lastInput = "INITIALIZED";
        this.paused = false;
        this.finished = false;
        this.shutdownCalled = false;
    }

    @Override
    public void update() {
        if (!paused && !finished) {
            tickCount++;
        }
    }

    @Override
    public void render(GameRenderer renderer) {
        int width = renderer.getWidth();
        int height = renderer.getHeight();

        renderer.drawBox(0, 0, width, height, " PIXEL ENGINE TESTBED ", GameColor.BRIGHT_GREEN);
        renderer.drawText(3, 2, "Session: " + (context != null ? context.getSessionId() : "N/A")
                + "  |  Mode: " + (context != null ? context.getMode().getDisplayName() : "N/A")
                + "  |  Ticks: " + tickCount, GameColor.BRIGHT_CYAN);

        renderer.drawText(3, 3, "Last Input: " + lastInput
                + "  |  State: " + (finished ? "FINISHED" : (paused ? "PAUSED" : "RUNNING")), GameColor.WHITE);

        int arenaX = 3;
        int arenaY = 5;
        int arenaW = Math.max(20, width - 6);
        int arenaH = Math.max(8, height - 10);
        renderer.drawBox(arenaX, arenaY, arenaW, arenaH, " TEST ARENA ", GameColor.CYAN);

        int maxInnerX = Math.max(1, arenaW - 3);
        int maxInnerY = Math.max(1, arenaH - 3);
        int drawX = arenaX + 1 + Math.min(cursorX, maxInnerX);
        int drawY = arenaY + 1 + Math.min(cursorY, maxInnerY);
        renderer.drawText(drawX, drawY, "@", GameColor.BRIGHT_GREEN);

        if (paused) {
            renderer.drawBox(arenaX + 4, arenaY + 2, Math.min(44, arenaW - 8), 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(arenaX + 6, arenaY + 4, "[P] Resume   [R] Restart   [Esc] Exit", GameColor.WHITE);
        } else if (finished) {
            renderer.drawBox(arenaX + 4, arenaY + 2, Math.min(48, arenaW - 8), 5, " FINISHED ", GameColor.BRIGHT_GREEN);
            renderer.drawText(arenaX + 6, arenaY + 4, "[R] Restart   [Enter/Esc] Return to Launcher", GameColor.WHITE);
        }

        renderer.drawText(3, height - 2,
                "[Arrows/WASD] Move @   [Space] Finish   [P] Pause/Resume   [R] Restart   [Esc/Q] Exit",
                GameColor.GRAY);
    }

    @Override
    public void handleInput(GameInput input) {
        if (input == null) {
            return;
        }
        this.lastInput = input.key().name();
        switch (input.key()) {
            case UP, W -> cursorY = Math.max(0, cursorY - 1);
            case DOWN, S -> cursorY = cursorY + 1;
            case LEFT, A -> cursorX = Math.max(0, cursorX - 1);
            case RIGHT, D -> cursorX = cursorX + 1;
            case SPACE -> {
                this.finished = true;
                if (context != null) {
                    context.requestFinish();
                }
            }
            default -> {
                // Other keys recorded in lastInput
            }
        }
    }

    @Override
    public void pause() {
        this.paused = true;
    }

    @Override
    public void resume() {
        this.paused = false;
    }

    @Override
    public void shutdown() {
        this.shutdownCalled = true;
    }

    public long getTickCount() {
        return tickCount;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isShutdownCalled() {
        return shutdownCalled;
    }
}
