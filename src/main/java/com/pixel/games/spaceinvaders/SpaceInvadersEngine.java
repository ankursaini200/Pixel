package com.pixel.games.spaceinvaders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure game engine for Space Invaders, decoupled from Lanterna and terminal I/O.
 */
public class SpaceInvadersEngine {

    private final Random random;
    private final CollisionDetector collisionDetector = new CollisionDetector();
    private final LevelManager levelManager = new LevelManager();
    private final WaveManager waveManager;
    private final ScoreManager scoreManager = new ScoreManager();

    private final List<Projectile> playerProjectiles = new ArrayList<>();
    private final List<EnemyProjectile> enemyProjectiles = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();

    private int playfieldWidth;
    private int playfieldHeight;
    private SpaceInvadersState state = SpaceInvadersState.READY;
    private SpaceInvadersState stateBeforePause = SpaceInvadersState.PLAYING;
    private Player player;
    private EnemyFormation formation;
    private Boss boss;
    private double waveTransitionTimer = 0.0;
    private String gameOverReason = "";

    public SpaceInvadersEngine() {
        this(SpaceInvadersConfig.DEFAULT_WIDTH, SpaceInvadersConfig.DEFAULT_HEIGHT,
                SpaceInvadersConfig.WAVES_BEFORE_BOSS, new Random());
    }

    public SpaceInvadersEngine(int width, int height, int wavesBeforeBoss, Random random) {
        this.playfieldWidth = Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH, width);
        this.playfieldHeight = Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT, height);
        this.waveManager = new WaveManager(levelManager, wavesBeforeBoss);
        this.random = random;
        reset();
    }

    public void reset() {
        scoreManager.resetForNewGame();
        waveManager.reset();
        playerProjectiles.clear();
        enemyProjectiles.clear();
        explosions.clear();
        this.player = new Player(playfieldWidth, playfieldHeight);
        this.formation = waveManager.spawnNextWave(playfieldWidth);
        this.boss = null;
        this.waveTransitionTimer = 0.0;
        this.gameOverReason = "";
        this.state = SpaceInvadersState.READY;
        this.stateBeforePause = SpaceInvadersState.PLAYING;
    }

    public void startPlaying() {
        if (state == SpaceInvadersState.READY) {
            state = SpaceInvadersState.PLAYING;
        }
    }

    public void resizePlayfield(int width, int height) {
        int clampedW = Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH,
                Math.min(SpaceInvadersConfig.DEFAULT_WIDTH + 12, width));
        int clampedH = Math.max(SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT,
                Math.min(SpaceInvadersConfig.DEFAULT_HEIGHT + 6, height));
        if (clampedW == playfieldWidth && clampedH == playfieldHeight) {
            return;
        }
        this.playfieldWidth = clampedW;
        this.playfieldHeight = clampedH;
        if (player != null) {
            player.clampToWidth(playfieldWidth, playfieldHeight);
        }
    }

    public void movePlayerLeft() {
        if (state == SpaceInvadersState.READY) {
            startPlaying();
        }
        if (state == SpaceInvadersState.PLAYING || state == SpaceInvadersState.BOSS_FIGHT) {
            player.moveLeft(SpaceInvadersConfig.PLAYER_MOVE_STEP);
        }
    }

    public void movePlayerRight() {
        if (state == SpaceInvadersState.READY) {
            startPlaying();
        }
        if (state == SpaceInvadersState.PLAYING || state == SpaceInvadersState.BOSS_FIGHT) {
            player.moveRight(SpaceInvadersConfig.PLAYER_MOVE_STEP);
        }
    }

    public boolean firePlayerProjectile() {
        if (state == SpaceInvadersState.READY) {
            startPlaying();
            return false;
        }
        if (state != SpaceInvadersState.PLAYING && state != SpaceInvadersState.BOSS_FIGHT) {
            return false;
        }
        if (!player.canShoot() || playerProjectiles.size() >= SpaceInvadersConfig.MAX_PLAYER_PROJECTILES) {
            return false;
        }
        player.triggerShootCooldown();
        playerProjectiles.add(new Projectile(player.gridX() + 1, player.gridY() - 1));
        return true;
    }

    public void pause() {
        if (state == SpaceInvadersState.PLAYING
                || state == SpaceInvadersState.BOSS_FIGHT
                || state == SpaceInvadersState.WAVE_TRANSITION) {
            stateBeforePause = state;
            state = SpaceInvadersState.PAUSED;
        }
    }

    public void resume() {
        if (state == SpaceInvadersState.PAUSED) {
            state = stateBeforePause;
        }
    }

    public void update(double dtSeconds) {
        if (state == SpaceInvadersState.READY
                || state == SpaceInvadersState.PAUSED
                || state == SpaceInvadersState.VICTORY
                || state == SpaceInvadersState.GAME_OVER) {
            return;
        }

        player.updateTimers(dtSeconds);
        updateProjectiles(dtSeconds);
        updateExplosions(dtSeconds);

        if (state == SpaceInvadersState.WAVE_TRANSITION) {
            waveTransitionTimer -= dtSeconds;
            if (waveTransitionTimer <= 0.0) {
                if (waveManager.shouldTriggerBossAfterCurrentWave()) {
                    this.boss = new Boss(playfieldWidth);
                    this.state = SpaceInvadersState.BOSS_FIGHT;
                } else {
                    this.formation = waveManager.spawnNextWave(playfieldWidth);
                    this.state = SpaceInvadersState.PLAYING;
                }
            }
            return;
        }

        if (state == SpaceInvadersState.PLAYING) {
            formation.update(dtSeconds, playfieldWidth, player.getX(), random, enemyProjectiles);
            collisionDetector.resolvePlayerProjectilesVsEnemies(
                    playerProjectiles, formation.getEnemies(), scoreManager, explosions);
            formation.cleanupDestroyed();

            if (collisionDetector.checkEnemiesBreachedPlayerLine(formation.getEnemies(), player)) {
                triggerGameOver("Invaders breached your defense line!");
                return;
            }

            if (formation.isEmpty()) {
                scoreManager.recordWaveCleared();
                playerProjectiles.clear();
                enemyProjectiles.clear();
                waveTransitionTimer = SpaceInvadersConfig.WAVE_TRANSITION_DURATION_SEC;
                state = SpaceInvadersState.WAVE_TRANSITION;
                return;
            }
        } else if (state == SpaceInvadersState.BOSS_FIGHT && boss != null) {
            boss.update(dtSeconds, playfieldWidth, player.getX(), enemyProjectiles);
            boolean bossDefeated = collisionDetector.resolvePlayerProjectilesVsBoss(
                    playerProjectiles, boss, scoreManager, explosions);
            if (bossDefeated) {
                explosions.add(new Explosion(boss.gridX() + 2, boss.gridY()));
                explosions.add(new Explosion(boss.gridX() + 4, boss.gridY() + 1));
                state = SpaceInvadersState.VICTORY;
                return;
            }
        }

        collisionDetector.resolveEnemyProjectilesVsPlayer(enemyProjectiles, player, explosions);
        if (player.getLives() <= 0) {
            triggerGameOver("Your starfighter was destroyed!");
        }

        cleanupInactiveProjectiles();
    }

    private void updateProjectiles(double dtSeconds) {
        for (Projectile proj : playerProjectiles) {
            proj.update(dtSeconds);
        }
        for (EnemyProjectile proj : enemyProjectiles) {
            proj.update(dtSeconds, playfieldWidth, playfieldHeight);
        }
        cleanupInactiveProjectiles();
    }

    private void cleanupInactiveProjectiles() {
        playerProjectiles.removeIf(p -> !p.isActive());
        enemyProjectiles.removeIf(p -> !p.isActive());
    }

    private void updateExplosions(double dtSeconds) {
        for (Explosion exp : explosions) {
            exp.update(dtSeconds);
        }
        explosions.removeIf(Explosion::isExpired);
    }

    private void triggerGameOver(String reason) {
        this.gameOverReason = reason;
        this.state = SpaceInvadersState.GAME_OVER;
    }

    public int getPlayfieldWidth() {
        return playfieldWidth;
    }

    public int getPlayfieldHeight() {
        return playfieldHeight;
    }

    public SpaceInvadersState getState() {
        return state;
    }

    public Player getPlayer() {
        return player;
    }

    public EnemyFormation getFormation() {
        return formation;
    }

    public Boss getBoss() {
        return boss;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public List<Projectile> getPlayerProjectiles() {
        return Collections.unmodifiableList(playerProjectiles);
    }

    public List<EnemyProjectile> getEnemyProjectiles() {
        return Collections.unmodifiableList(enemyProjectiles);
    }

    public List<Explosion> getExplosions() {
        return Collections.unmodifiableList(explosions);
    }

    public String getGameOverReason() {
        return gameOverReason;
    }

    public boolean isTerminalState() {
        return state == SpaceInvadersState.VICTORY || state == SpaceInvadersState.GAME_OVER;
    }
}
