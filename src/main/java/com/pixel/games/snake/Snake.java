package com.pixel.games.snake;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents the snake body using an ArrayDeque for O(1) head/tail operations
 * and a HashSet for O(1) self-collision and food-placement checks.
 */
public class Snake {

    private final Deque<Position> body = new ArrayDeque<>();
    private final Set<Position> occupied = new HashSet<>();
    private Direction direction;

    public Snake(Position startHead, int initialLength, Direction initialDirection) {
        this.direction = initialDirection;
        for (int i = 0; i < initialLength; i++) {
            Position segment = new Position(
                    startHead.x() - i * initialDirection.dx(),
                    startHead.y() - i * initialDirection.dy()
            );
            body.addLast(segment);
            occupied.add(segment);
        }
    }

    public Position getHead() {
        return body.peekFirst();
    }

    public Collection<Position> getSegments() {
        return Collections.unmodifiableCollection(body);
    }

    public int length() {
        return body.size();
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean setDirection(Direction nextDirection) {
        if (nextDirection == null || direction.isOpposite(nextDirection)) {
            return false;
        }
        this.direction = nextDirection;
        return true;
    }

    public Position nextHeadPosition() {
        return getHead().move(direction);
    }

    public void move(boolean grow) {
        Position nextHead = nextHeadPosition();
        if (!grow) {
            Position tail = body.removeLast();
            occupied.remove(tail);
        }
        body.addFirst(nextHead);
        occupied.add(nextHead);
    }

    public boolean occupies(Position position) {
        return occupied.contains(position);
    }

    /**
     * Checks if moving into nextHead will collide with the snake's own body
     * (excluding the tail if the snake is not growing on this step).
     */
    public boolean willCollideWithSelf(Position nextHead, boolean willGrow) {
        if (!occupied.contains(nextHead)) {
            return false;
        }
        if (!willGrow && nextHead.equals(body.peekLast())) {
            return false;
        }
        return true;
    }
}
