package com.pixel.games.pacman;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Grid-based PAC-MAN maze with walls, pellets, power pellets, tunnels, and solvability verification.
 */
public class Maze {

    public enum Tile {
        WALL,
        EMPTY,
        PELLET,
        POWER_PELLET,
        GHOST_HOUSE,
        GATE
    }

    private final int width;
    private final int height;
    private final Tile[][] grid;
    private final Position playerStart;
    private final Position ghostHome;
    private final Position fruitSpawn;
    private int pelletsRemaining;

    public Maze(String[] layout) {
        this.height = layout.length;
        this.width = layout[0].length();
        this.grid = new Tile[height][width];

        Position pStart = new Position(width / 2, height - 4);
        Position gHome = new Position(width / 2, height / 2);
        Position fSpawn = new Position(width / 2, height / 2 + 2);
        int pellets = 0;

        for (int y = 0; y < height; y++) {
            String row = layout[y];
            for (int x = 0; x < width; x++) {
                char ch = x < row.length() ? row.charAt(x) : '#';
                switch (ch) {
                    case '#' -> grid[y][x] = Tile.WALL;
                    case '.' -> {
                        grid[y][x] = Tile.PELLET;
                        pellets++;
                    }
                    case 'o' -> {
                        grid[y][x] = Tile.POWER_PELLET;
                        pellets++;
                    }
                    case 'G' -> grid[y][x] = Tile.GHOST_HOUSE;
                    case '-' -> grid[y][x] = Tile.GATE;
                    case 'P' -> {
                        grid[y][x] = Tile.EMPTY;
                        pStart = new Position(x, y);
                    }
                    case 'H' -> {
                        grid[y][x] = Tile.GHOST_HOUSE;
                        gHome = new Position(x, y);
                    }
                    case 'F' -> {
                        grid[y][x] = Tile.EMPTY;
                        fSpawn = new Position(x, y);
                    }
                    default -> grid[y][x] = Tile.EMPTY;
                }
            }
        }
        this.playerStart = pStart;
        this.ghostHome = gHome;
        this.fruitSpawn = fSpawn;
        this.pelletsRemaining = pellets;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Position getPlayerStart() { return playerStart; }
    public Position getGhostHome() { return ghostHome; }
    public Position getFruitSpawn() { return fruitSpawn; }
    public int getPelletsRemaining() { return pelletsRemaining; }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return Tile.WALL;
        }
        return grid[y][x];
    }

    public Position wrapPosition(Position pos) {
        int wx = Math.floorMod(pos.x(), width);
        return new Position(wx, pos.y());
    }

    public boolean isWalkableForPlayer(Position pos) {
        Position wrapped = wrapPosition(pos);
        if (wrapped.y() < 0 || wrapped.y() >= height) {
            return false;
        }
        Tile t = grid[wrapped.y()][wrapped.x()];
        return t != Tile.WALL && t != Tile.GHOST_HOUSE && t != Tile.GATE;
    }

    public boolean isWalkableForGhost(Position pos) {
        Position wrapped = wrapPosition(pos);
        if (wrapped.y() < 0 || wrapped.y() >= height) {
            return false;
        }
        return grid[wrapped.y()][wrapped.x()] != Tile.WALL;
    }

    public Tile consumePelletAt(Position pos) {
        if (pos.x() < 0 || pos.x() >= width || pos.y() < 0 || pos.y() >= height) {
            return Tile.EMPTY;
        }
        Tile current = grid[pos.y()][pos.x()];
        if (current == Tile.PELLET || current == Tile.POWER_PELLET) {
            grid[pos.y()][pos.x()] = Tile.EMPTY;
            pelletsRemaining = Math.max(0, pelletsRemaining - 1);
            return current;
        }
        return Tile.EMPTY;
    }

    /**
     * Verifies via BFS that every pellet and power pellet in the maze is reachable from playerStart.
     */
    public boolean isSolvable() {
        boolean[][] visited = new boolean[height][width];
        Queue<Position> queue = new ArrayDeque<>();
        queue.add(playerStart);
        visited[playerStart.y()][playerStart.x()] = true;
        int reachablePellets = 0;

        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            Tile t = grid[curr.y()][curr.x()];
            if (t == Tile.PELLET || t == Tile.POWER_PELLET) {
                reachablePellets++;
            }
            for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT}) {
                Position next = wrapPosition(curr.move(dir));
                if (next.y() >= 0 && next.y() < height
                        && !visited[next.y()][next.x()]
                        && isWalkableForPlayer(next)) {
                    visited[next.y()][next.x()] = true;
                    queue.add(next);
                }
            }
        }
        return pelletsRemaining > 0 && reachablePellets == pelletsRemaining;
    }
}
