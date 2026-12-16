package com.pixel.common;

/**
 * Application-wide constants for PIXEL.
 */
public final class AppConstants {

    public static final String APP_NAME = "PIXEL";
    public static final String APP_VERSION = "v0.1.0";
    public static final String APP_PHASE = "PHASE 1";
    public static final String APP_TAGLINE = "Games live beyond the GUI.";
    public static final String WELCOME_MESSAGE = "Welcome to PIXEL Terminal Arcade — select a module to begin.";

    public static final int MIN_TERMINAL_COLUMNS = 72;
    public static final int MIN_TERMINAL_ROWS = 22;
    public static final long FRAME_POLL_INTERVAL_MS = 50L;
    public static final int ANIMATION_TICK_INTERVAL = 8;

    private AppConstants() {
    }
}
