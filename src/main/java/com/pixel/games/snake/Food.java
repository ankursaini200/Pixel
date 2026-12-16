package com.pixel.games.snake;

import java.util.Objects;

/**
 * Represents a food item on the Snake board.
 */
public class Food {

    private Position position;

    public Food(Position position) {
        this.position = Objects.requireNonNull(position, "position must not be null");
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, "position must not be null");
    }
}
