package com.pixel.games.pacman;

/**
 * Player entity for PAC-MAN supporting buffered turning and directional mouth animation.
 */
public class PacManPlayer {

    private Position position;
    private Direction direction = Direction.LEFT;
    private Direction bufferedDirection = Direction.NONE;
    private int lives;
    private boolean mouthOpen = true;

    public PacManPlayer(Position startPosition, int lives) {
        this.position = startPosition;
        this.lives = lives;
    }

    public void resetPosition(Position startPosition) {
        this.position = startPosition;
        this.direction = Direction.LEFT;
        this.bufferedDirection = Direction.NONE;
        this.mouthOpen = true;
    }

    public void requestDirection(Direction dir) {
        if (dir != null && dir != Direction.NONE) {
            this.bufferedDirection = dir;
        }
    }

    public void step(Maze maze) {
        mouthOpen = !mouthOpen;

        if (bufferedDirection != Direction.NONE) {
            Position bufferedNext = maze.wrapPosition(position.move(bufferedDirection));
            if (maze.isWalkableForPlayer(bufferedNext)) {
                direction = bufferedDirection;
                bufferedDirection = Direction.NONE;
                position = bufferedNext;
                return;
            }
        }

        if (direction != Direction.NONE) {
            Position next = maze.wrapPosition(position.move(direction));
            if (maze.isWalkableForPlayer(next)) {
                position = next;
            }
        }
    }

    public void loseLife() {
        this.lives = Math.max(0, this.lives - 1);
    }

    public Position getPosition() { return position; }
    public Direction getDirection() { return direction; }
    public Direction getBufferedDirection() { return bufferedDirection; }
    public int getLives() { return lives; }
    public boolean isMouthOpen() { return mouthOpen; }
}
