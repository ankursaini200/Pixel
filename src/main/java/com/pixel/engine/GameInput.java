package com.pixel.engine;

/**
 * Terminal-agnostic keyboard input abstraction for PIXEL games.
 */
public record GameInput(
        Key key,
        char character,
        boolean ctrlDown,
        boolean shiftDown
) {

    public enum Key {
        UP,
        DOWN,
        LEFT,
        RIGHT,
        ENTER,
        ESCAPE,
        SPACE,
        BACKSPACE,
        W,
        A,
        S,
        D,
        P,
        R,
        Q,
        CHARACTER,
        UNKNOWN
    }

    public static GameInput of(Key key) {
        return new GameInput(key, '\0', false, false);
    }

    public static GameInput ofChar(char ch) {
        return new GameInput(Key.CHARACTER, ch, false, false);
    }
}
