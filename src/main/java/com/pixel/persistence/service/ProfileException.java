package com.pixel.persistence.service;

/**
 * Thrown when a player profile operation violates business rules (e.g., duplicate name, last profile deletion).
 */
public class ProfileException extends RuntimeException {
    public ProfileException(String message) {
        super(message);
    }
}
