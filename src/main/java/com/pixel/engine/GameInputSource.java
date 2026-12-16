package com.pixel.engine;

import java.util.Optional;

/**
 * Non-blocking source of terminal-agnostic GameInput events.
 */
@FunctionalInterface
public interface GameInputSource {
    Optional<GameInput> pollInput();
}
