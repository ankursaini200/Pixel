package com.pixel.games.spaceinvaders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class SpaceInvadersEngineTest {

    private SpaceInvadersEngine engine;

    @BeforeEach
    void setUp() {
        engine = new SpaceInvadersEngine(50, 22, 1, new Random(123));
        engine.startPlaying();
    }

    @Test
    void shouldMovePlayerWithinBoundaries() {
        Player player = engine.getPlayer();
        double startX = player.getX();

        engine.movePlayerLeft();
        assertThat(player.getX()).isLessThan(startX);

        for (int i = 0; i < 60; i++) {
            engine.movePlayerLeft();
        }
        assertThat(player.getX()).isGreaterThanOrEqualTo(1.0);

        for (int i = 0; i < 80; i++) {
            engine.movePlayerRight();
        }
        assertThat(player.getX() + player.getWidth()).isLessThanOrEqualTo(engine.getPlayfieldWidth() - 1.0);
    }

    @Test
    void shouldEnforceProjectileCooldownAndMoveUpward() {
        assertThat(engine.firePlayerProjectile()).isTrue();
        assertThat(engine.firePlayerProjectile()).isFalse(); // Cooldown active

        Projectile proj = engine.getPlayerProjectiles().getFirst();
        double initialY = proj.getY();
        engine.update(0.1);
        assertThat(proj.getY()).isLessThan(initialY);

        // Wait out cooldown
        engine.update(SpaceInvadersConfig.PLAYER_SHOOT_COOLDOWN_SEC);
        assertThat(engine.firePlayerProjectile()).isTrue();
    }

    @Test
    void shouldMoveFormationAndReverseAtBoundaryWithDrop() {
        EnemyFormation formation = new EnemyFormation(10.0, 99.0);
        Enemy edgeEnemy = new Enemy(46, 3, EnemyType.RAIDER);
        formation.addEnemy(edgeEnemy);

        int initialDir = formation.getDirection();
        double initialY = edgeEnemy.getY();

        // Step until boundary is hit
        formation.update(0.3, 50, 25, new Random(1), new ArrayList<>());
        assertThat(formation.getDirection()).isEqualTo(-initialDir);
        assertThat(edgeEnemy.getY()).isEqualTo(initialY + 1.0);
    }

    @Test
    void shouldDetectCollisionsDestroyEnemyAndScore() {
        CollisionDetector detector = new CollisionDetector();
        ScoreManager scoreManager = new ScoreManager();
        List<Explosion> explosions = new ArrayList<>();

        Enemy scout = new Enemy(10, 5, EnemyType.SCOUT);
        Projectile proj = new Projectile(10, 5);

        int hits = detector.resolvePlayerProjectilesVsEnemies(
                List.of(proj), List.of(scout), scoreManager, explosions);

        assertThat(hits).isEqualTo(1);
        assertThat(proj.isActive()).isFalse();
        assertThat(scout.isActive()).isFalse();
        assertThat(scoreManager.getScore()).isEqualTo(EnemyType.SCOUT.getScoreValue());
        assertThat(explosions).hasSize(1);
    }

    @Test
    void shouldHandlePlayerDamageInvulnerabilityLivesAndGameOver() {
        Player player = engine.getPlayer();
        int initialLives = player.getLives();
        assertThat(initialLives).isEqualTo(SpaceInvadersConfig.INITIAL_LIVES);

        assertThat(player.takeDamage()).isTrue();
        assertThat(player.getLives()).isEqualTo(initialLives - 1);
        assertThat(player.isInvulnerable()).isTrue();

        // Invulnerable prevents immediate second hit
        assertThat(player.takeDamage()).isFalse();

        // Expire invulnerability and drain remaining lives
        for (int i = 0; i < initialLives - 1; i++) {
            player.updateTimers(SpaceInvadersConfig.PLAYER_INVULNERABILITY_SEC + 0.1);
            assertThat(player.takeDamage()).isTrue();
        }
        assertThat(player.getLives()).isZero();
        assertThat(player.isActive()).isFalse();

        engine.update(0.05);
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.GAME_OVER);
    }

    @Test
    void shouldProgressDifficultyAcrossWaves() {
        LevelManager levelManager = new LevelManager();
        LevelManager.WaveConfig w1 = levelManager.getConfigForWave(1, 56);
        LevelManager.WaveConfig w3 = levelManager.getConfigForWave(3, 56);

        assertThat(w3.enemySpeed()).isGreaterThan(w1.enemySpeed());
        assertThat(w3.attackIntervalSec()).isLessThan(w1.attackIntervalSec());
    }

    @Test
    void shouldCompleteWaveTransitionToBossAndAchieveVictory() {
        // Clear all enemies in wave 1
        for (Enemy e : engine.getFormation().getEnemies()) {
            e.hit();
            e.hit();
        }
        engine.update(0.05);
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.WAVE_TRANSITION);

        // Advance past wave transition to boss fight
        engine.update(SpaceInvadersConfig.WAVE_TRANSITION_DURATION_SEC + 0.1);
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.BOSS_FIGHT);
        assertThat(engine.getBoss()).isNotNull();

        Boss boss = engine.getBoss();
        int maxHp = boss.getMaxHp();
        assertThat(boss.getHp()).isEqualTo(maxHp);

        // Defeat boss via CollisionDetector
        CollisionDetector detector = new CollisionDetector();
        List<Projectile> shots = new ArrayList<>();
        for (int i = 0; i < maxHp; i++) {
            shots.add(new Projectile(boss.gridX() + 1, boss.gridY()));
        }
        boolean defeated = detector.resolvePlayerProjectilesVsBoss(
                shots, boss, engine.getScoreManager(), new ArrayList<>());
        assertThat(defeated).isTrue();
        assertThat(boss.isActive()).isFalse();
        assertThat(engine.getScoreManager().getScore()).isGreaterThanOrEqualTo(SpaceInvadersConfig.BOSS_SCORE_REWARD);
    }

    @Test
    void shouldSupportPauseResumeAndRestart() {
        engine.pause();
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.PAUSED);

        engine.resume();
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.PLAYING);

        engine.getScoreManager().addPoints(200);
        engine.reset();
        assertThat(engine.getState()).isEqualTo(SpaceInvadersState.READY);
        assertThat(engine.getScoreManager().getScore()).isZero();
        assertThat(engine.getPlayer().getLives()).isEqualTo(SpaceInvadersConfig.INITIAL_LIVES);
    }
}
