package com.pixel.games.pacman;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Grid-based AI for the four PAC-MAN ghosts (Blinky, Pinky, Inky, Clyde).
 */
public class GhostAI {

    private static final Direction[] PRIORITY_ORDER = {
            Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT
    };

    private final Random random;

    public GhostAI(Random random) {
        this.random = random;
    }

    public Direction chooseNextDirection(
            Ghost ghost,
            Maze maze,
            PacManPlayer player,
            Position blinkyPosition,
            GhostMode globalCycleMode
    ) {
        List<Direction> candidates = getCandidateDirections(ghost, maze);
        if (candidates.isEmpty()) {
            return Direction.NONE;
        }
        if (candidates.size() == 1) {
            return candidates.getFirst();
        }

        if (ghost.getMode() == GhostMode.FRIGHTENED) {
            return candidates.get(random.nextInt(candidates.size()));
        }

        Position target = resolveTarget(ghost, player, blinkyPosition, globalCycleMode);
        Direction bestDir = candidates.getFirst();
        int bestDist = Integer.MAX_VALUE;

        for (Direction dir : candidates) {
            Position next = maze.wrapPosition(ghost.getPosition().move(dir));
            int dist = next.squaredDistance(target);
            if (dist < bestDist) {
                bestDist = dist;
                bestDir = dir;
            }
        }
        return bestDir;
    }

    public Position resolveTarget(
            Ghost ghost,
            PacManPlayer player,
            Position blinkyPosition,
            GhostMode globalCycleMode
    ) {
        if (ghost.getMode() == GhostMode.EATEN) {
            return ghost.getHomePosition();
        }
        if (globalCycleMode == GhostMode.SCATTER || ghost.getMode() == GhostMode.SCATTER) {
            return ghost.getType().getScatterTarget();
        }

        Position pacPos = player.getPosition();
        Direction pacDir = player.getDirection();

        return switch (ghost.getType()) {
            case BLINKY -> pacPos;
            case PINKY -> new Position(
                    pacPos.x() + pacDir.dx() * 4,
                    pacPos.y() + pacDir.dy() * 4
            );
            case INKY -> {
                Position ahead = new Position(
                        pacPos.x() + pacDir.dx() * 2,
                        pacPos.y() + pacDir.dy() * 2
                );
                yield new Position(
                        2 * ahead.x() - blinkyPosition.x(),
                        2 * ahead.y() - blinkyPosition.y()
                );
            }
            case CLYDE -> {
                int dist = ghost.getPosition().manhattanDistance(pacPos);
                yield dist > 6 ? pacPos : GhostType.CLYDE.getScatterTarget();
            }
        };
    }

    private List<Direction> getCandidateDirections(Ghost ghost, Maze maze) {
        Direction reverse = ghost.getDirection().opposite();
        List<Direction> nonReverse = new ArrayList<>(4);
        List<Direction> allValid = new ArrayList<>(4);

        for (Direction dir : PRIORITY_ORDER) {
            Position next = maze.wrapPosition(ghost.getPosition().move(dir));
            if (maze.isWalkableForGhost(next)) {
                allValid.add(dir);
                if (dir != reverse) {
                    nonReverse.add(dir);
                }
            }
        }
        return nonReverse.isEmpty() ? allValid : nonReverse;
    }
}
