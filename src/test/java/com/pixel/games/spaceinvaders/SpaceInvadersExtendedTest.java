package com.pixel.games.spaceinvaders;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class SpaceInvadersExtendedTest {

    @Test
    void shouldHandleLargeDeltaTimeWithoutNaNOrOutOfBounds() {
        SpaceInvadersEngine engine = new SpaceInvadersEngine(50, 22, 2, new Random(7));
        engine.startPlaying();
        engine.firePlayerProjectile();
        engine.update(5.0);

        Player player = engine.getPlayer();
        assertThat(Double.isNaN(player.getX())).isFalse();
        assertThat(player.getX()).isBetween(1.0, (double) engine.getPlayfieldWidth());
        // Projectile fired upward should have exited bounds and been cleaned up
        assertThat(engine.getPlayerProjectiles()).isEmpty();
    }

    @Test
    void shouldResolveMultipleCollisionsInSingleUpdate() {
        CollisionDetector detector = new CollisionDetector();
        ScoreManager sm = new ScoreManager();
        List<Explosion> explosions = new ArrayList<>();

        Enemy e1 = new Enemy(10, 5, EnemyType.SCOUT);
        Enemy e2 = new Enemy(20, 5, EnemyType.SCOUT);
        Projectile p1 = new Projectile(10, 5);
        Projectile p2 = new Projectile(20, 5);

        int hits = detector.resolvePlayerProjectilesVsEnemies(
                List.of(p1, p2), List.of(e1, e2), sm, explosions);

        assertThat(hits).isEqualTo(2);
        assertThat(e1.isActive()).isFalse();
        assertThat(e2.isActive()).isFalse();
        assertThat(explosions).hasSize(2);
        assertThat(sm.getScore()).isEqualTo(2 * EnemyType.SCOUT.getScoreValue());
    }

    @Test
    void shouldClampPlayfieldOnResize() {
        SpaceInvadersEngine engine = new SpaceInvadersEngine(60, 24, 2, new Random(1));
        engine.resizePlayfield(10, 10);
        assertThat(engine.getPlayfieldWidth()).isGreaterThanOrEqualTo(SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH);
        assertThat(engine.getPlayfieldHeight()).isGreaterThanOrEqualTo(SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT);
        assertThat(engine.getPlayer().getX() + engine.getPlayer().getWidth())
                .isLessThanOrEqualTo(engine.getPlayfieldWidth());
    }
}
