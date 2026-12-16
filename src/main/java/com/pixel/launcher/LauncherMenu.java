package com.pixel.launcher;

/**
 * Top-level sections of the PIXEL main launcher.
 */
public enum LauncherMenu {
    HOME("HOME", "1", "Overview & platform status"),
    GAMES("GAMES", "2", "Browse the arcade catalog"),
    STATISTICS("STATISTICS", "3", "Player metrics & records"),
    ACHIEVEMENTS("ACHIEVEMENTS", "4", "Unlocked badges & milestones"),
    SETTINGS("SETTINGS", "5", "Display, animations & terminal info"),
    EXIT("EXIT", "6", "Close PIXEL safely");

    private final String label;
    private final String shortcut;
    private final String subtitle;

    LauncherMenu(String label, String shortcut, String subtitle) {
        this.label = label;
        this.shortcut = shortcut;
        this.subtitle = subtitle;
    }

    public String getLabel() {
        return label;
    }

    public String getShortcut() {
        return shortcut;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public static LauncherMenu fromIndex(int index) {
        LauncherMenu[] values = values();
        if (index < 0 || index >= values.length) {
            return HOME;
        }
        return values[index];
    }
}
