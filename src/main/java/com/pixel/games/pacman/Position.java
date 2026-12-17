package com.pixel.games.pacman;

/**
 * Immutable 2D maze grid coordinate.
 */
public record Position(int x, int y) {

    public Position move(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }

    public int manhattanDistance(Position other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    public int squaredDistance(Position other) {
        int dx = this.x - other.x;
        int dy = this.y - other.y;
        return dx * dx + dy * dy;
    }
}
