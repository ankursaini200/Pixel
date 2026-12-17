package com.pixel.games.pacman;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class PacManTest {

    @Test
    void shouldAllThreeMazeLayoutsBeSolvable() {
        assertThat(MazeLayouts.forLevel(1).isSolvable()).isTrue();
        assertThat(MazeLayouts.forLevel(2).isSolvable()).isTrue();
        assertThat(MazeLayouts.forLevel(3).isSolvable()).isTrue();
    }

    @Test
    void shouldPreventWallCollisionAndSupportBufferedTurning() {
        Maze maze = MazeLayouts.forLevel(1);
        PacManPlayer player = new PacManPlayer(maze.getPlayerStart(), 3);

        // Player starts moving LEFT; request UP which is blocked by wall above start, then clears later
        player.requestDirection(Direction.UP);
        player.step(maze);
        assertThat(player.getPosition().y()).isEqualTo(maze.getPlayerStart().y());
        assertThat(player.getPosition().x()).isEqualTo(maze.getPlayerStart().x() - 1);
    }

    @Test
    void shouldCollectPelletsActivatePowerModeAndScore() {
        PacManEngine engine = new PacManEngine(new Random(42));
        engine.startPlaying();
        int initialPellets = engine.getMaze().getPelletsRemaining();

        engine.step();
        assertThat(engine.getMaze().getPelletsRemaining()).isLessThan(initialPellets);
        assertThat(engine.getScore()).isGreaterThanOrEqualTo(PacManConfig.PELLET_POINTS);

        engine.activatePowerMode();
        assertThat(engine.getPowerTicksRemaining()).isGreaterThan(0);
        assertThat(engine.getGhosts()).allSatisfy(g -> assertThat(g.getMode()).isEqualTo(GhostMode.FRIGHTENED));
    }

    @Test
    void shouldComputeDistinctGhostTargetsAndNeverWalkThroughWalls() {
        GhostAI ai = new GhostAI(new Random(1));
        Maze maze = MazeLayouts.forLevel(1);
        PacManPlayer player = new PacManPlayer(new Position(10, 11), 3);
        Position blinkyPos = new Position(10, 5);

        Ghost blinky = new Ghost(GhostType.BLINKY, blinkyPos);
        blinky.setMode(GhostMode.CHASE);
        Ghost pinky = new Ghost(GhostType.PINKY, new Position(10, 7));
        pinky.setMode(GhostMode.CHASE);
        Ghost inky = new Ghost(GhostType.INKY, new Position(9, 7));
        inky.setMode(GhostMode.CHASE);
        Ghost clydeNear = new Ghost(GhostType.CLYDE, new Position(10, 9));
        clydeNear.setMode(GhostMode.CHASE);
        Ghost clydeFar = new Ghost(GhostType.CLYDE, new Position(1, 1));
        clydeFar.setMode(GhostMode.CHASE);

        assertThat(ai.resolveTarget(blinky, player, blinkyPos, GhostMode.CHASE)).isEqualTo(player.getPosition());
        assertThat(ai.resolveTarget(pinky, player, blinkyPos, GhostMode.CHASE)).isNotEqualTo(player.getPosition());
        assertThat(ai.resolveTarget(inky, player, blinkyPos, GhostMode.CHASE)).isNotEqualTo(player.getPosition());
        assertThat(ai.resolveTarget(clydeNear, player, blinkyPos, GhostMode.CHASE))
                .isEqualTo(GhostType.CLYDE.getScatterTarget());
        assertThat(ai.resolveTarget(clydeFar, player, blinkyPos, GhostMode.CHASE))
                .isEqualTo(player.getPosition());

        Direction dir = ai.chooseNextDirection(blinky, maze, player, blinkyPos, GhostMode.CHASE);
        assertThat(maze.isWalkableForGhost(blinky.getPosition().move(dir))).isTrue();
    }

    @Test
    void shouldEatFrightenedGhostAndLoseLifeOnNormalGhostCollision() {
        PacManEngine engine = new PacManEngine(new Random(7));
        engine.startPlaying();
        engine.activatePowerMode();

        Ghost blinky = engine.getGhosts().getFirst();
        blinky.setPosition(engine.getPlayer().getPosition().move(Direction.LEFT));
        engine.step();

        assertThat(engine.getGhostsEaten()).isGreaterThanOrEqualTo(1);
        assertThat(engine.getScore()).isGreaterThanOrEqualTo(PacManConfig.BASE_GHOST_POINTS);

        // Reset and test life loss
        engine.reset();
        engine.startPlaying();
        int startLives = engine.getPlayer().getLives();
        Ghost dangerous = engine.getGhosts().getFirst();
        dangerous.setMode(GhostMode.CHASE);
        dangerous.setPosition(engine.getPlayer().getPosition().move(Direction.LEFT));
        engine.step();

        assertThat(engine.getState()).isEqualTo(PacManState.DYING);
        assertThat(engine.getPlayer().getLives()).isEqualTo(startLives - 1);
    }

    @Test
    void shouldSupportPauseResumeAndRestart() {
        PacManEngine engine = new PacManEngine(new Random(9));
        engine.startPlaying();
        engine.step();
        assertThat(engine.getState()).isEqualTo(PacManState.PLAYING);

        engine.pause();
        assertThat(engine.getState()).isEqualTo(PacManState.PAUSED);

        engine.resume();
        assertThat(engine.getState()).isEqualTo(PacManState.PLAYING);

        engine.reset();
        assertThat(engine.getState()).isEqualTo(PacManState.READY);
        assertThat(engine.getScore()).isZero();
        assertThat(engine.getLevel()).isEqualTo(1);
    }
}
