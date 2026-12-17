package com.pixel.games.spaceinvaders;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.AsciiSprite;
import com.pixel.engine.ascii.ParticleField;

import java.util.Map;

/**
 * Neon ASCII arcade renderer for Space Invaders with multi-color ships, aliens, boss, and starfield.
 */
public class SpaceInvadersRenderer {

    private static final Map<Character, GameColor> LEGEND = Map.ofEntries(
            Map.entry('W', GameColor.WHITE),
            Map.entry('C', GameColor.BRIGHT_CYAN),
            Map.entry('P', GameColor.PURPLE),
            Map.entry('M', GameColor.MAGENTA),
            Map.entry('Y', GameColor.YELLOW),
            Map.entry('O', GameColor.ORANGE),
            Map.entry('R', GameColor.RED),
            Map.entry('G', GameColor.BRIGHT_GREEN),
            Map.entry('B', GameColor.BRIGHT_BLUE)
    );

    private static final AsciiSprite PLAYER_SHIP_A = new AsciiSprite(
            new String[]{"/^\\", "<=>", "* *"},
            new String[]{"CWC", "PWP", "O O"},
            LEGEND
    );

    private static final AsciiSprite PLAYER_SHIP_B = new AsciiSprite(
            new String[]{"/^\\", "<=>", "+ +"},
            new String[]{"CWC", "PWP", "Y Y"},
            LEGEND
    );

    private static final AsciiSprite BOSS_SPRITE = new AsciiSprite(
            new String[]{"/__[O]__\\", "<|=#=#=|>", "\\vv---vv/"},
            new String[]{"PPRYWYRPP", "CRMYWYMRC", "POOOOOOOP"},
            LEGEND
    );

    private long frameCounter = 0;

    public void render(GameRenderer renderer, SpaceInvadersEngine engine) {
        frameCounter++;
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
        renderer.drawAsciiBox(originX, originY, pfW, pfH, "=== SPACE INVADERS ===", GameColor.BRIGHT_CYAN);

        // Deep-space animated particle backdrop
        ParticleField.render(renderer, originX + 1, originY + 1, pfW - 2, pfH - 2, frameCounter / 3);

        // Multi-color Enemies (2-frame animation)
        boolean altFrame = (frameCounter / 6) % 2 == 1;
        for (Enemy enemy : engine.getFormation().getEnemies()) {
            if (!enemy.isActive()) {
                continue;
            }
            renderEnemy(renderer, originX + enemy.gridX(), originY + enemy.gridY(), enemy, altFrame);
        }

        // Multi-color Boss
        Boss boss = engine.getBoss();
        if (boss != null && boss.isActive()) {
            BOSS_SPRITE.render(renderer, originX + boss.gridX() - 1, originY + boss.gridY());
            renderBossHealthBar(renderer, originX + 2, originY + 1, pfW - 4, boss);
        }

        // Glowing Player Projectiles
        for (Projectile proj : engine.getPlayerProjectiles()) {
            if (proj.isActive()) {
                int px = originX + proj.gridX();
                int py = originY + proj.gridY();
                renderer.drawChar(px, py, '^', GameColor.WHITE);
                if (py + 1 < originY + pfH - 1) {
                    renderer.drawChar(px, py + 1, '|', GameColor.BRIGHT_CYAN);
                }
            }
        }

        // Enemy Projectiles
        for (EnemyProjectile proj : engine.getEnemyProjectiles()) {
            if (proj.isActive()) {
                renderer.drawChar(originX + proj.gridX(), originY + proj.gridY(),
                        altFrame ? '!' : '*', GameColor.RED);
            }
        }

        // Multi-color Explosions
        for (Explosion exp : engine.getExplosions()) {
            int ex = originX + exp.getX();
            int ey = originY + exp.getY();
            renderer.drawChar(ex, ey, '*', GameColor.YELLOW);
            renderer.drawChar(ex + 1, ey, exp.getGlyph().charAt(0), GameColor.ORANGE);
        }

        // Multi-color Player Starfighter
        Player player = engine.getPlayer();
        if (player.isActive()) {
            boolean show = !player.isInvulnerable() || (frameCounter % 2 == 0);
            if (show) {
                AsciiSprite ship = altFrame ? PLAYER_SHIP_A : PLAYER_SHIP_B;
                ship.render(renderer, originX + player.gridX(), originY + player.gridY() - 1);
            }
        }

        // Footer Controls
        renderer.drawText(originX, originY + pfH,
                "[A/D or <-/->] Move  [Space] Fire  [P] Pause  [R] Restart  [Esc/Q] Exit",
                GameColor.DIM_CYAN);

        renderStateOverlay(renderer, originX, originY, pfW, pfH, engine);
    }

    private void renderEnemy(GameRenderer renderer, int x, int y, Enemy enemy, boolean altFrame) {
        switch (enemy.getType()) {
            case SCOUT -> {
                renderer.drawChar(x, y, altFrame ? '<' : '{', GameColor.BRIGHT_CYAN);
                renderer.drawChar(x + 1, y, altFrame ? '>' : '}', GameColor.YELLOW);
            }
            case RAIDER -> {
                renderer.drawChar(x, y, altFrame ? 'M' : 'W', GameColor.BRIGHT_GREEN);
                renderer.drawChar(x + 1, y, altFrame ? 'W' : 'M', GameColor.MAGENTA);
            }
            case TANK -> {
                GameColor shell = enemy.getHp() == 1 ? GameColor.RED : GameColor.ORANGE;
                renderer.drawChar(x, y, '[', shell);
                renderer.drawChar(x + 1, y, '#', GameColor.YELLOW);
                renderer.drawChar(x + 2, y, ']', shell);
            }
        }
    }

    private void renderHud(GameRenderer renderer, int x, int y, int width, SpaceInvadersEngine engine) {
        ScoreManager sm = engine.getScoreManager();
        String lives = "+".repeat(Math.max(0, engine.getPlayer().getLives()));
        String waveText = engine.getState() == SpaceInvadersState.BOSS_FIGHT
                ? "BOSS"
                : engine.getWaveManager().getCurrentWave() + "/" + engine.getWaveManager().getWavesBeforeBoss();

        String hud = String.format("SCORE:%-5d  HI:%-5d  LIVES:[%-3s]  WAVE:%-4s",
                sm.getScore(), sm.getHighScore(), lives, waveText);
        if (hud.length() > width) {
            hud = hud.substring(0, width);
        }
        renderer.drawText(x, y, hud, GameColor.BRIGHT_GREEN);
    }

    private void renderBossHealthBar(GameRenderer renderer, int x, int y, int maxWidth, Boss boss) {
        renderer.drawText(x, y, "BOSS", GameColor.RED);
        int barW = Math.min(24, Math.max(10, maxWidth - 12));
        renderer.drawProgressBar(x + 5, y, barW, boss.getHp(), boss.getMaxHp(), GameColor.RED, GameColor.DIM_GRAY);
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
            renderer.drawAsciiBox(mx, my, w, 5, " READY ", GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 2, "Press [Space] or [Enter] to Launch!", GameColor.WHITE);
        } else if (state == SpaceInvadersState.PAUSED) {
            int w = Math.min(34, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 5) / 2;
            renderer.drawAsciiBox(mx, my, w, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (state == SpaceInvadersState.WAVE_TRANSITION) {
            int w = Math.min(36, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 5) / 2;
            String nextLabel = engine.getWaveManager().shouldTriggerBossAfterCurrentWave()
                    ? "WARNING: BOSS APPROACHING!"
                    : "WAVE " + (engine.getWaveManager().getCurrentWave() + 1) + " INCOMING...";
            renderer.drawAsciiBox(mx, my, w, 5, " WAVE CLEARED ", GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 2, nextLabel, GameColor.BRIGHT_GREEN);
        } else if (state == SpaceInvadersState.VICTORY) {
            int w = Math.min(40, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 7) / 2;
            renderer.drawAsciiBox(mx, my, w, 7, " VICTORY! ", GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 2, "Final Boss Defeated!", GameColor.BRIGHT_CYAN);
            renderer.drawText(mx + 2, my + 3, "Final Score: " + engine.getScoreManager().getScore(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 5, "[R] Play Again  [Enter/Esc] Exit", GameColor.WHITE);
        } else if (state == SpaceInvadersState.GAME_OVER) {
            int w = Math.min(42, pfW - 4);
            int mx = originX + (pfW - w) / 2;
            int my = originY + (pfH - 7) / 2;
            renderer.drawAsciiBox(mx, my, w, 7, " GAME OVER ", GameColor.RED);
            renderer.drawText(mx + 2, my + 2, engine.getGameOverReason(), GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 3, "Final Score: " + engine.getScoreManager().getScore(), GameColor.BRIGHT_GREEN);
            renderer.drawText(mx + 2, my + 5, "[R] Restart   [Enter/Esc] Exit", GameColor.BRIGHT_CYAN);
        }
    }
}
