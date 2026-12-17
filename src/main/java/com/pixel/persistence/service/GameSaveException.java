package com.pixel.persistence.service;

/**
 * Thrown when saving, loading, or validating a serialized game state fails.
 */
public class GameSaveException extends RuntimeException {
    public GameSaveException(String message) {
        super(message);
    }

    public GameSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
