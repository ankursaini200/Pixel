package com.pixel.games.pacman;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class PacManExtendedTest {

    @Test
    void shouldExpirePowerModeAndRestoreNonFrightenedGhostMode() {
        PacManEngine engine = new PacManEngine(new Random(42));
        engine.startPlaying();
        engine.activatePowerMode();
        assertThat(engine.getPowerTicksRemaining()).isGreaterThan(0);

        int ticks = engine.getPowerTicksRemaining() + 2;
        for (int i = 0; i < ticks; i++) {
            // Keep ghosts away from player so no collision ends the test
            for (Ghost g : engine.getGhosts()) {
                g.setPosition(engine.getMaze().getGhostHome());
            }
            engine.step();
        }
        assertThat(engine.getPowerTicksRemaining()).isZero();
        assertThat(engine.getGhosts()).noneMatch(g -> g.getMode() == GhostMode.FRIGHTENED);
    }

    @Test
    void shouldAwardConsecutiveGhostEatingMultipliers() {
        PacManEngine engine = new PacManEngine(new Random(13));
        engine.startPlaying();
        engine.activatePowerMode();

        int prevScore = engine.getScore();
        for (int i = 0; i < engine.getGhosts().size(); i++) {
            Ghost g = engine.getGhosts().get(i);
            Position nextPos = engine.getPlayer().getPosition().move(engine.getPlayer().getDirection());
            if (!engine.getMaze().isWalkableForGhost(nextPos)) {
                nextPos = engine.getPlayer().getPosition();
            }
            g.setPosition(nextPos);
            engine.step();
            int delta = engine.getScore() - prevScore;
            assertThat(delta).isGreaterThanOrEqualTo(PacManConfig.BASE_GHOST_POINTS * (1 << i));
            prevScore = engine.getScore();
        }
        assertThat(engine.getGhostsEaten()).isEqualTo(4);
    }

    @Test
    void shouldReachGameOverWhenAllLivesLost() {
        PacManEngine engine = new PacManEngine(new Random(5));
        engine.startPlaying();

        while (engine.getPlayer().getLives() > 0) {
            Ghost g = engine.getGhosts().getFirst();
            g.setMode(GhostMode.CHASE);
            g.setPosition(engine.getPlayer().getPosition());
            engine.step();
            // Advance through DYING state if needed
            for (int i = 0; i < 15 && engine.getState() == PacManState.DYING; i++) {
                engine.step();
            }
        }
        assertThat(engine.getState()).isEqualTo(PacManState.GAME_OVER);
    }
}
