package com.pixel.engine;

import java.util.Set;

/**
 * Core contract implemented by all playable games in the PIXEL platform.
 */
public interface ArcadeGame {

    String getId();

    String getName();

    String getCategory();

    String getDescription();

    Set<GameMode> getSupportedModes();

    default GameLoopMode getLoopMode() {
        return GameLoopMode.REAL_TIME;
    }

    default int getTickIntervalMs() {
        return 100;
    }

    void initialize(GameContext context);

    void update();

    void render(GameRenderer renderer);

    void handleInput(GameInput input);

    void pause();

    void resume();

    void shutdown();
}
