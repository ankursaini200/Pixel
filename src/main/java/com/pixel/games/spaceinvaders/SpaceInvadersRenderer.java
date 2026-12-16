package com.pixel.games.spaceinvaders;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;

/**
 * Renders the Space Invaders HUD, playfield, entities, boss health, and overlays via GameRenderer.
 */
public class SpaceInvadersRenderer {

    public void render(GameRenderer renderer, SpaceInvadersEngine engine) {
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        int pfW = engine.getPlayfieldWidth();
        int pfH = engine.getPlayfieldHeight();

        if (screenW < SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH + 2
                || screenH < SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT + 4) {
            renderer.drawText(2, 2, "Terminal too small for Space Invaders (" + screenW + "x" + screenH + ")", GameColor.YELLOW);
            renderer.drawText(2, 3, "Resize to at least "
                    + (SpaceInvadersConfig.MIN_PLAYFIELD_WIDTH + 2) + "x"
                    + (SpaceInvadersConfig.MIN_PLAYFIELD_HEIGHT + 4), GameColor.GRAY);
            return;
        }

        int originX = Math.max(1, (screenW - pfW) / 2);
        int originY = Math.max(2, (screenH - pfH - 3) / 2 + 1);

        renderHud(renderer, originX, originY - 2, pfW, engine);
        renderer.drawBox(originX, originY, pfW, pfH, " SPACE INVADERS ", GameColor.BRIGHT_CYAN);

        // Enemies
        for (Enemy enemy : engine.getFormation().getEnemies()) {
            if (!enemy.isActive()) {
                continue;
            }
            GameColor color = (enemy.getType() == EnemyType.TANK && enemy.getHp() == 1)
                    ? GameColor.RED
                    : enemy.getType().getColor();
            renderer.drawText(originX + enemy.gridX(), originY + enemy.gridY(), enemy.getType().getGlyph(), color);
        }

        // Boss
        Boss boss = engine.getBoss();
        if (boss != null && boss.isActive()) {
            int bx = originX + boss.gridX();
            int by = originY + boss.gridY();
            renderer.drawText(bx, by, Boss.ROW_TOP, GameColor.RED);
            renderer.drawText(bx, by + 1, Boss.ROW_BOT, GameColor.YELLOW);
            renderBossHealthBar(renderer, originX + 2, originY + 1, pfW - 4, boss);
        }

        // Player Projectiles
        for (Projectile proj : engine.getPlayerProjectiles()) {
            if (proj.isActive()) {
                renderer.drawText(originX + proj.gridX(), originY + proj.gridY(), "|", GameColor.BRIGHT_CYAN);
            }
        }

        // Enemy Projectiles
        for (EnemyProjectile proj : engine.getEnemyProjectiles()) {
            if (proj.isActive()) {
                renderer.drawText(originX + proj.gridX(), originY + proj.gridY(), "!", GameColor.RED);
            }
        }

        // Explosions
        for (Explosion exp : engine.getExplosions()) {
            renderer.drawText(originX + exp.getX(), originY + exp.getY(), exp.getGlyph(), GameColor.YELLOW);
        }

        // Player
        Player player = engine.getPlayer();
        if (player.isActive()) {
            GameColor shipColor = player.isInvulnerable() ? GameColor.YELLOW : GameColor.BRIGHT_GREEN;
            renderer.drawText(originX + player.gridX(), originY + player.gridY(), "/^\\", shipColor);
        }

        // Footer Controls
        renderer.drawText(originX, originY + pfH,
                "[←→ / A D] Move   [Space] Fire   [P] Pause   [R] Restart   [Esc/Q] Exit",
                GameColor.GRAY);

        // State Overlays
        renderStateOverlay(renderer, originX, originY, pfW, pfH, engine);
    }

    private void renderHud(GameRenderer renderer, int x, int y, int width, SpaceInvadersEngine engine) {
        ScoreManager sm = engine.getScoreManager();
        String lives = "♥".repeat(Math.max(0, engine.getPlayer().getLives()));
        String waveText = engine.getState() == SpaceInvadersState.BOSS_FIGHT
                ? "BOSS"
                : engine.getWaveManager().getCurrentWave() + "/" + engine.getWaveManager().getWavesBeforeBoss();

        String hud = String.format("SCORE:%-5d  HI:%-5d  LIVES:%-3s  WAVE:%-4s",
                sm.getScore(), sm.getHighScore(), lives, waveText);
        if (hud.length() > width) {
            hud = hud.substring(0, width);
        }
        renderer.drawText(x, y, hud, GameColor.BRIGHT_GREEN);
    }

    private void renderBossHealthBar(GameRenderer renderer, int x, int y, int maxWidth, Boss boss) {
        int barSlots = Math.min(20, Math.max(8, maxWidth - 14));
        int filled = (int) Math.round((boss.getHp() / (double) boss.getMaxHp()) * barSlots);
        String bar = "█".repeat(Math.max(0, filled)) + "░".repeat(Math.max(0, barSlots - filled));
        renderer.drawText(x, y, "BOSS HP [" + bar + "] " + boss.getHp() + "/" + boss.getMaxHp(), GameColor.RED);
    }

    private void renderStateOverlay(
            GameRenderer renderer,
            int originX,
            int originY,
            int pfW,
            int pfH,
            SpaceInvadersEngine engine
    ) {
        SpaceInvadersState state = engine.getState();
        if (state == SpaceInvadersState.READY) {
            int w = Math.min(42, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 5) / 2;
            renderer.drawBox(mx, my, w, 5, " READY ", GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 2, "Press [Space] or [Enter] to Launch!", GameColor.WHITE);
        } else if (state == SpaceInvadersState.PAUSED) {
            int w = Math.min(34, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 5) / 2;
            renderer.drawBox(mx, my, w, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (state == SpaceInvadersState.WAVE_TRANSITION) {
            int w = Math.min(36, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 5) / 2;
            String nextLabel = engine.getWaveManager().shouldTriggerBossAfterCurrentWave()
                    ? "WARNING: BOSS APPROACHING!"
                    : "WAVE " + (engine.getWaveManager().getCurrentWave() + 1) + " INCOMING...";
            renderer.drawBox(mx, my, w, 5, " WAVE CLEARED ", GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 2, nextLabel, GameColor.BRIGHT_GREEN);
        } else if (state == SpaceInvadersState.VICTORY) {
            int w = Math.min(40, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 7) / 2;
            renderer.drawBox(mx, my, w, 7, " VICTORY! ", GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 2, "Final Boss Defeated!", GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 3, "Final Score: " + engine.getScoreManager().getScore(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 5, "[R] Play Again  [Enter/Esc] Exit", GameColor.WHITE);
        } else if (state == SpaceInvadersState.GAME_OVER) {
            int w = Math.min(42, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 7) / 2;
            renderer.drawBox(mx, my, w, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(mx + 2, my + 2, engine.getGameOverReason(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 3, "Final Score: " + engine.getScoreManager().getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 5, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }
}
