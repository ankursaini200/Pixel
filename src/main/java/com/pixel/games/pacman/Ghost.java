package com.pixel.games.pacman;

/**
 * Individual ghost state including position, direction, mode, and spawn home.
 */
public class Ghost {

    private final GhostType type;
    private final Position homePosition;
    private Position position;
    private Direction direction = Direction.UP;
    private GhostMode mode = GhostMode.SCATTER;

    public Ghost(GhostType type, Position homePosition) {
        this.type = type;
        this.homePosition = homePosition;
        this.position = homePosition;
    }

    public void resetToHome(GhostMode initialMode) {
        this.position = homePosition;
        this.direction = Direction.UP;
        this.mode = initialMode;
    }

    public GhostType getType() { return type; }
    public Position getHomePosition() { return homePosition; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public GhostMode getMode() { return mode; }
    public void setMode(GhostMode mode) { this.mode = mode; }
}
