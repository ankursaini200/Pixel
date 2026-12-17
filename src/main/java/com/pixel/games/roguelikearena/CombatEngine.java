package com.pixel.games.roguelikearena;

import java.util.Random;

/**
 * Handles turn-based combat math: damage, defense mitigation, and critical hits.
 */
public class CombatEngine {

    public record AttackOutcome(int damage, boolean criticalHit, boolean targetDefeated) {
    }

    private final Random random;

    public CombatEngine(Random random) {
        this.random = random;
    }

    public AttackOutcome playerAttack(Player player, Enemy target, double damageMultiplier) {
        Weapon weapon = player.getWeapon();
        int spread = Math.max(1, weapon.maxDamage() - weapon.minDamage() + 1);
        int base = weapon.minDamage() + random.nextInt(spread) + (player.getLevel() - 1) * 2;
        double critChance = ArenaConfig.BASE_CRIT_CHANCE + weapon.critBonus();
        boolean crit = random.nextDouble() < critChance;

        double raw = base * damageMultiplier * (crit ? 1.75 : 1.0);
        int finalDamage = Math.max(1, (int) Math.round(raw) - target.getDefense());
        target.takeDamage(finalDamage);
        return new AttackOutcome(finalDamage, crit, !target.isAlive());
    }

    public AttackOutcome enemyAttack(Enemy enemy, Player player) {
        boolean crit = enemy.getType() == Enemy.Type.ASSASSIN && random.nextDouble() < 0.25;
        int raw = crit ? (int) Math.round(enemy.getAttackDamage() * 1.5) : enemy.getAttackDamage();
        int finalDamage = Math.max(1, raw - player.getDefense());
        player.takeDamage(finalDamage);
        return new AttackOutcome(finalDamage, crit, !player.isAlive());
    }
}
