package com.pixel.engine;

/**
 * Unchecked exception thrown for game engine lifecycle, registration, or session errors.
 */
public class GameEngineException extends RuntimeException {

    public GameEngineException(String message) {
        super(message);
    }

    public GameEngineException(String message, Throwable cause) {
        super(message, cause);
    }
}
