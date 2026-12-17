package com.pixel.games.pacman;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure PAC-MAN game engine independent of Lanterna and persistence.
 */
public class PacManEngine {

    private final GhostAI ghostAI;
    private Maze maze;
    private PacManPlayer player;
    private List<Ghost> ghosts;

    private PacManState state = PacManState.READY;
    private PacManState stateBeforePause = PacManState.PLAYING;
    private GhostMode globalCycleMode = GhostMode.SCATTER;

    private int level = 1;
    private int score = 0;
    private int highScore = 0;
    private int pelletsCollected = 0;
    private int ghostsEaten = 0;
    private int fruitsCollected = 0;
    private int ghostStreak = 0;

    private int initialLevelPellets = 0;
    private int powerTicksRemaining = 0;
    private int cycleTickCounter = 0;
    private int animTickCounter = 0;
    private long tickCounter = 0;

    private BonusFruit activeFruit = null;
    private int fruitTicksRemaining = 0;
    private boolean fruitSpawnedThisLevel = false;

    public PacManEngine() {
        this(new Random());
    }

    public PacManEngine(Random random) {
        this.ghostAI = new GhostAI(random);
        reset();
    }

    public void reset() {
        this.level = 1;
        this.score = 0;
        this.pelletsCollected = 0;
        this.ghostsEaten = 0;
        this.fruitsCollected = 0;
        this.player = new PacManPlayer(MazeLayouts.forLevel(1).getPlayerStart(), PacManConfig.INITIAL_LIVES);
        loadLevel(1);
        this.state = PacManState.READY;
    }

    private void loadLevel(int targetLevel) {
        this.level = targetLevel;
        this.maze = MazeLayouts.forLevel(targetLevel);
        this.initialLevelPellets = maze.getPelletsRemaining();
        this.player.resetPosition(maze.getPlayerStart());

        Position home = maze.getGhostHome();
        this.ghosts = List.of(
                new Ghost(GhostType.BLINKY, new Position(home.x(), home.y() - 1)),
                new Ghost(GhostType.PINKY, home),
                new Ghost(GhostType.INKY, new Position(Math.max(1, home.x() - 1), home.y())),
                new Ghost(GhostType.CLYDE, new Position(Math.min(maze.getWidth() - 2, home.x() + 1), home.y()))
        );
        this.globalCycleMode = GhostMode.SCATTER;
        this.cycleTickCounter = 0;
        this.powerTicksRemaining = 0;
        this.ghostStreak = 0;
        this.activeFruit = null;
        this.fruitTicksRemaining = 0;
        this.fruitSpawnedThisLevel = false;
    }

    public void startPlaying() {
        if (state == PacManState.READY) {
            state = PacManState.PLAYING;
        }
    }

    public void requestDirection(Direction dir) {
        if (state == PacManState.READY) {
            startPlaying();
        }
        if (state == PacManState.PLAYING) {
            player.requestDirection(dir);
        }
    }

    public void pause() {
        if (state == PacManState.PLAYING) {
            stateBeforePause = state;
            state = PacManState.PAUSED;
        }
    }

    public void resume() {
        if (state == PacManState.PAUSED) {
            state = stateBeforePause;
        }
    }

    public void step() {
        tickCounter++;
        if (state == PacManState.READY || state == PacManState.PAUSED
                || state == PacManState.VICTORY || state == PacManState.GAME_OVER) {
            return;
        }

        if (state == PacManState.DYING) {
            animTickCounter--;
            if (animTickCounter <= 0) {
                if (player.getLives() <= 0) {
                    state = PacManState.GAME_OVER;
                } else {
                    player.resetPosition(maze.getPlayerStart());
                    for (Ghost g : ghosts) {
                        g.resetToHome(globalCycleMode);
                    }
                    powerTicksRemaining = 0;
                    state = PacManState.PLAYING;
                }
            }
            return;
        }

        if (state == PacManState.LEVEL_CLEAR) {
            animTickCounter--;
            if (animTickCounter <= 0) {
                if (level >= PacManConfig.MAX_LEVELS) {
                    state = PacManState.VICTORY;
                } else {
                    loadLevel(level + 1);
                    state = PacManState.PLAYING;
                }
            }
            return;
        }

        // 1. Move Pac-Man and collect pellets / fruit
        player.step(maze);
        handleTileConsumption();
        if (checkGhostCollisions()) {
            return;
        }

        if (maze.getPelletsRemaining() == 0) {
            addScore(PacManConfig.LEVEL_CLEAR_BONUS * level);
            animTickCounter = PacManConfig.LEVEL_CLEAR_ANIM_TICKS;
            state = PacManState.LEVEL_CLEAR;
            return;
        }

        // 2. Update timers (Power mode, Fruit, Scatter/Chase)
        updateTimers();

        // 3. Move ghosts and check collisions again
        moveGhosts();
        checkGhostCollisions();
    }

    private void handleTileConsumption() {
        Position pos = player.getPosition();
        Maze.Tile consumed = maze.consumePelletAt(pos);
        if (consumed == Maze.Tile.PELLET) {
            pelletsCollected++;
            addScore(PacManConfig.PELLET_POINTS);
        } else if (consumed == Maze.Tile.POWER_PELLET) {
            pelletsCollected++;
            addScore(PacManConfig.POWER_PELLET_POINTS);
            activatePowerMode();
        }

        if (activeFruit != null && pos.equals(maze.getFruitSpawn())) {
            fruitsCollected++;
            addScore(activeFruit.getPoints());
            activeFruit = null;
            fruitTicksRemaining = 0;
        }

        if (!fruitSpawnedThisLevel && initialLevelPellets > 0
                && maze.getPelletsRemaining() <= (initialLevelPellets * 3) / 5) {
            fruitSpawnedThisLevel = true;
            activeFruit = BonusFruit.forLevel(level);
            fruitTicksRemaining = PacManConfig.FRUIT_DURATION_TICKS;
        }
    }

    public void activatePowerMode() {
        int duration = Math.max(20, PacManConfig.POWER_MODE_TICKS - (level - 1) * 6);
        this.powerTicksRemaining = duration;
        this.ghostStreak = 0;
        for (Ghost ghost : ghosts) {
            if (ghost.getMode() != GhostMode.EATEN) {
                ghost.setMode(GhostMode.FRIGHTENED);
                ghost.setDirection(ghost.getDirection().opposite());
            }
        }
    }

    private void updateTimers() {
        if (fruitTicksRemaining > 0) {
            fruitTicksRemaining--;
            if (fruitTicksRemaining == 0) {
                activeFruit = null;
            }
        }

        if (powerTicksRemaining > 0) {
            powerTicksRemaining--;
            if (powerTicksRemaining == 0) {
                ghostStreak = 0;
                for (Ghost ghost : ghosts) {
                    if (ghost.getMode() == GhostMode.FRIGHTENED) {
                        ghost.setMode(globalCycleMode);
                    }
                }
            }
        } else {
            cycleTickCounter++;
            if (globalCycleMode == GhostMode.SCATTER && cycleTickCounter >= PacManConfig.SCATTER_TICKS) {
                globalCycleMode = GhostMode.CHASE;
                cycleTickCounter = 0;
                syncNonFrightenedGhostModes();
            } else if (globalCycleMode == GhostMode.CHASE && cycleTickCounter >= PacManConfig.CHASE_TICKS) {
                globalCycleMode = GhostMode.SCATTER;
                cycleTickCounter = 0;
                syncNonFrightenedGhostModes();
            }
        }
    }

    private void syncNonFrightenedGhostModes() {
        for (Ghost ghost : ghosts) {
            if (ghost.getMode() != GhostMode.FRIGHTENED && ghost.getMode() != GhostMode.EATEN) {
                ghost.setMode(globalCycleMode);
            }
        }
    }

    private void moveGhosts() {
        Position blinkyPos = ghosts.getFirst().getPosition();
        for (Ghost ghost : ghosts) {
            int steps = (ghost.getMode() == GhostMode.EATEN) ? 2 : 1;
            if (ghost.getMode() == GhostMode.FRIGHTENED && (tickCounter % 2 == 1)) {
                steps = 0; // Frightened ghosts move slower
            }
            for (int s = 0; s < steps; s++) {
                Direction nextDir = ghostAI.chooseNextDirection(ghost, maze, player, blinkyPos, globalCycleMode);
                if (nextDir != Direction.NONE) {
                    ghost.setDirection(nextDir);
                    ghost.setPosition(maze.wrapPosition(ghost.getPosition().move(nextDir)));
                }
                if (ghost.getMode() == GhostMode.EATEN && ghost.getPosition().equals(ghost.getHomePosition())) {
                    ghost.setMode(powerTicksRemaining > 0 ? GhostMode.FRIGHTENED : globalCycleMode);
                    break;
                }
            }
        }
    }

    private boolean checkGhostCollisions() {
        for (Ghost ghost : ghosts) {
            if (!ghost.getPosition().equals(player.getPosition())) {
                continue;
            }
            if (ghost.getMode() == GhostMode.FRIGHTENED) {
                ghost.setMode(GhostMode.EATEN);
                ghostsEaten++;
                int bonus = PacManConfig.BASE_GHOST_POINTS * (1 << Math.min(3, ghostStreak));
                ghostStreak++;
                addScore(bonus);
            } else if (ghost.getMode() != GhostMode.EATEN) {
                player.loseLife();
                animTickCounter = PacManConfig.DYING_ANIM_TICKS;
                state = PacManState.DYING;
                return true;
            }
        }
        return false;
    }

    private void addScore(int points) {
        score += points;
        if (score > highScore) {
            highScore = score;
        }
    }

    public int getCurrentTickIntervalMs() {
        int interval = PacManConfig.BASE_TICK_INTERVAL_MS - (level - 1) * PacManConfig.LEVEL_SPEED_STEP_MS;
        return Math.max(PacManConfig.MIN_TICK_INTERVAL_MS, interval);
    }

    public Maze getMaze() { return maze; }
    public PacManPlayer getPlayer() { return player; }
    public List<Ghost> getGhosts() { return Collections.unmodifiableList(ghosts); }
    public PacManState getState() { return state; }
    public GhostMode getGlobalCycleMode() { return globalCycleMode; }
    public int getLevel() { return level; }
    public int getScore() { return score; }
    public int getHighScore() { return highScore; }
    public void setHighScore(int highScore) { this.highScore = Math.max(this.highScore, highScore); }
    public int getPelletsCollected() { return pelletsCollected; }
    public int getGhostsEaten() { return ghostsEaten; }
    public int getFruitsCollected() { return fruitsCollected; }
    public int getGhostStreak() { return ghostStreak; }
    public int getPowerTicksRemaining() { return powerTicksRemaining; }
    public BonusFruit getActiveFruit() { return activeFruit; }
    public boolean isTerminalState() { return state == PacManState.VICTORY || state == PacManState.GAME_OVER; }
}
