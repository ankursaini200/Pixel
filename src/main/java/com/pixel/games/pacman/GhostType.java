package com.pixel.games.pacman;

import com.pixel.engine.GameColor;

/**
 * The four classic PAC-MAN ghosts with distinct colors and scatter corners.
 */
public enum GhostType {
    BLINKY("Blinky", GameColor.RED, 19, 1),
    PINKY("Pinky", GameColor.MAGENTA, 1, 1),
    INKY("Inky", GameColor.BRIGHT_CYAN, 19, 13),
    CLYDE("Clyde", GameColor.ORANGE, 1, 13);

    private final String name;
    private final GameColor color;
    private final int scatterX;
    private final int scatterY;

    GhostType(String name, GameColor color, int scatterX, int scatterY) {
        this.name = name;
        this.color = color;
        this.scatterX = scatterX;
        this.scatterY = scatterY;
    }

    public String getName() { return name; }
    public GameColor getColor() { return color; }
    public Position getScatterTarget() { return new Position(scatterX, scatterY); }
}
