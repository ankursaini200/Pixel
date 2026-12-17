package com.pixel.games.roguelikearena;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Turn-based survival engine for Roguelike Arena, independent of Lanterna.
 */
public class ArenaEngine {

    private final int width;
    private final int height;
    private final CombatEngine combatEngine;
    private final LootGenerator lootGenerator;
    private final WaveManager waveManager;

    private Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private final Deque<String> combatLog = new ArrayDeque<>();
    private GameResult result = GameResult.IN_PROGRESS;
    private boolean paused = false;
    private boolean inventoryOpen = false;
    private int selectedInventoryIndex = 0;
    private int score = 0;
    private int enemiesDefeated = 0;
    private String lastLootNotice = "";

    public ArenaEngine() {
        this(ArenaConfig.GRID_WIDTH, ArenaConfig.GRID_HEIGHT, new Random());
    }

    public ArenaEngine(int width, int height, Random random) {
        this.width = width;
        this.height = height;
        this.combatEngine = new CombatEngine(random);
        this.lootGenerator = new LootGenerator(random);
        this.waveManager = new WaveManager(new EnemyFactory(random));
        reset();
    }

    public void reset() {
        this.player = new Player(width / 2, height / 2);
        this.waveManager.reset();
        this.enemies.clear();
        this.combatLog.clear();
        this.result = GameResult.IN_PROGRESS;
        this.paused = false;
        this.inventoryOpen = false;
        this.selectedInventoryIndex = 0;
        this.score = 0;
        this.enemiesDefeated = 0;
        this.lastLootNotice = "";
        spawnNextWave();
    }

    private void spawnNextWave() {
        List<Enemy> spawned = waveManager.nextWave(width, height, player.getX(), player.getY());
        enemies.addAll(spawned);
        if (waveManager.isBossWave()) {
            log("WAVE " + waveManager.getCurrentWave() + ": BOSS ARENA WARLORD APPEARS!");
        } else {
            log("Wave " + waveManager.getCurrentWave() + " began (" + spawned.size() + " enemies).");
        }
    }

    public boolean movePlayer(int dx, int dy) {
        if (paused || result.isTerminal() || inventoryOpen) {
            return false;
        }
        int nx = player.getX() + dx;
        int ny = player.getY() + dy;
        if (nx < 0 || nx >= width || ny < 0 || ny >= height) {
            return false;
        }

        Optional<Enemy> occupant = findEnemyAt(nx, ny);
        if (occupant.isPresent()) {
            // Bumping into an enemy performs a melee attack
            attackEnemy(occupant.get(), 1.0);
        } else {
            player.moveTo(nx, ny);
        }

        endPlayerTurn();
        return true;
    }

    public boolean playerBasicAttack() {
        if (paused || result.isTerminal() || inventoryOpen) {
            return false;
        }
        Optional<Enemy> adjacent = findNearestAdjacentEnemy();
        if (adjacent.isEmpty()) {
            log("No adjacent enemy to strike.");
            return false;
        }
        attackEnemy(adjacent.get(), 1.0);
        endPlayerTurn();
        return true;
    }

    public boolean useSpecialAbility(Ability ability) {
        if (paused || result.isTerminal() || inventoryOpen || ability == null) {
            return false;
        }
        if (!player.spendStamina(ability.getStaminaCost())) {
            log("Not enough stamina for " + ability.getLabel() + "!");
            return false;
        }

        if (ability == Ability.SECOND_WIND) {
            player.heal(25);
            log("Used Second Wind! Restored HP to " + player.getHp() + "/" + player.getMaxHp() + ".");
        } else {
            List<Enemy> adjacent = enemies.stream()
                    .filter(e -> e.isAlive() && e.distanceTo(player.getX(), player.getY()) <= 1)
                    .toList();
            if (adjacent.isEmpty()) {
                log("Whirlwind Strike hit nothing!");
            } else {
                for (Enemy target : adjacent) {
                    attackEnemy(target, 1.45);
                }
            }
        }
        endPlayerTurn();
        return true;
    }

    private void attackEnemy(Enemy target, double multiplier) {
        CombatEngine.AttackOutcome outcome = combatEngine.playerAttack(player, target, multiplier);
        String critTag = outcome.criticalHit() ? " CRIT!" : "";
        log("Hit " + target.getType().getName() + " for " + outcome.damage() + " dmg" + critTag);

        if (outcome.targetDefeated()) {
            enemiesDefeated++;
            int xp = target.getType().getXpReward();
            score += xp * 2;
            boolean leveledUp = player.gainXp(xp);
            log(target.getType().getName() + " defeated! +" + xp + " XP");
            if (leveledUp) {
                log("LEVEL UP! Now Level " + player.getLevel() + "!");
            }
            lootGenerator.maybeDropLoot(target.getType()).ifPresent(item -> {
                player.addItem(item);
                lastLootNotice = "Loot: " + item.name();
                log("Found " + item.name() + "!");
            });
        }
    }

    private void endPlayerTurn() {
        enemies.removeIf(e -> !e.isAlive());

        if (enemies.isEmpty()) {
            score += waveManager.getCurrentWave() * 50;
            player.heal(15);
            if (waveManager.isBossWave()) {
                // Boss defeated! Offer victory or continue? Let's award bonus and spawn next wave, or mark victory on Wave 3 boss!
                if (waveManager.getCurrentWave() >= ArenaConfig.BOSS_WAVE_INTERVAL * 2) {
                    result = GameResult.VICTORY;
                    log("ALL ARENA CHALLENGES CONQUERED! VICTORY!");
                    return;
                }
                log("Boss defeated! +15 HP & bonus wave reward!");
            }
            spawnNextWave();
            return;
        }

        player.regenerateStamina(ArenaConfig.STAMINA_REGEN_PER_TURN);
        runEnemyTurns();
    }

    private void runEnemyTurns() {
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !player.isAlive()) {
                continue;
            }
            int steps = enemy.getType().getMovesPerTurn();
            for (int s = 0; s < steps; s++) {
                int dist = enemy.distanceTo(player.getX(), player.getY());
                if (dist <= 1) {
                    CombatEngine.AttackOutcome hit = combatEngine.enemyAttack(enemy, player);
                    log(enemy.getType().getName() + " hits you for " + hit.damage() + " dmg" + (hit.criticalHit() ? " (CRIT!)" : ""));
                    if (!player.isAlive()) {
                        result = GameResult.GAME_OVER;
                        log("You fell in Wave " + waveManager.getCurrentWave() + "!");
                        return;
                    }
                    break; // Attack ends this enemy's turn
                } else {
                    stepEnemyTowardPlayer(enemy);
                }
            }
        }
    }

    private void stepEnemyTowardPlayer(Enemy enemy) {
        int dx = Integer.compare(player.getX(), enemy.getX());
        int dy = Integer.compare(player.getY(), enemy.getY());

        int tryX = enemy.getX() + dx;
        int tryY = enemy.getY();
        if (dx != 0 && isCellFree(tryX, tryY)) {
            enemy.moveTo(tryX, tryY);
            return;
        }
        tryX = enemy.getX();
        tryY = enemy.getY() + dy;
        if (dy != 0 && isCellFree(tryX, tryY)) {
            enemy.moveTo(tryX, tryY);
        }
    }

    private boolean isCellFree(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        if (player.getX() == x && player.getY() == y) {
            return false;
        }
        return findEnemyAt(x, y).isEmpty();
    }

    private Optional<Enemy> findEnemyAt(int x, int y) {
        return enemies.stream().filter(e -> e.isAlive() && e.getX() == x && e.getY() == y).findFirst();
    }

    private Optional<Enemy> findNearestAdjacentEnemy() {
        return enemies.stream()
                .filter(e -> e.isAlive() && e.distanceTo(player.getX(), player.getY()) <= 1)
                .findFirst();
    }

    public void toggleInventory() {
        if (!result.isTerminal() && !paused) {
            inventoryOpen = !inventoryOpen;
            selectedInventoryIndex = 0;
        }
    }

    public void moveInventorySelection(int delta) {
        int size = player.getInventory().size();
        if (inventoryOpen && size > 0) {
            selectedInventoryIndex = (selectedInventoryIndex + delta + size) % size;
        }
    }

    public void useSelectedInventoryItem() {
        if (!inventoryOpen || player.getInventory().isEmpty()) {
            return;
        }
        String msg = player.useItem(selectedInventoryIndex);
        log(msg);
        if (selectedInventoryIndex >= player.getInventory().size()) {
            selectedInventoryIndex = Math.max(0, player.getInventory().size() - 1);
        }
        if (player.getInventory().isEmpty()) {
            inventoryOpen = false;
        }
    }

    private void log(String message) {
        combatLog.addFirst(message);
        while (combatLog.size() > 5) {
            combatLog.removeLast();
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    public List<String> getCombatLog() { return List.copyOf(combatLog); }
    public GameResult getResult() { return result; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }
    public boolean isInventoryOpen() { return inventoryOpen; }
    public int getSelectedInventoryIndex() { return selectedInventoryIndex; }
    public int getScore() { return score; }
    public int getEnemiesDefeated() { return enemiesDefeated; }
    public int getCurrentWave() { return waveManager.getCurrentWave(); }
    public String getLastLootNotice() { return lastLootNotice; }
}
