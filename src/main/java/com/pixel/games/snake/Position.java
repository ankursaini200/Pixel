package com.pixel.games.snake;

/**
 * Immutable 2D grid coordinate for Snake.
 */
public record Position(int x, int y) {

    public Position move(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }
}
