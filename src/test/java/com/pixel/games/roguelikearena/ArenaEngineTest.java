package com.pixel.games.roguelikearena;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class ArenaEngineTest {

    @Test
    void shouldMovePlayerAndEnemiesInTurns() {
        ArenaEngine engine = new ArenaEngine(16, 10, new Random(42));
        int startX = engine.getPlayer().getX();
        int startY = engine.getPlayer().getY();

        assertThat(engine.movePlayer(1, 0)).isTrue();
        // Either moved right or bumped/attacked an enemy on that tile
        assertThat(engine.getPlayer().getX() >= startX).isTrue();
        assertThat(engine.getPlayer().getY()).isEqualTo(startY);
    }

    @Test
    void shouldCalculateCombatDamageDefenseCritAndXp() {
        CombatEngine combat = new CombatEngine(new Random(7));
        Player player = new Player(5, 5);
        Enemy goblin = new Enemy(Enemy.Type.GOBLIN, 5, 6, 1);
        int initialHp = goblin.getHp();

        CombatEngine.AttackOutcome outcome = combat.playerAttack(player, goblin, 1.0);
        assertThat(outcome.damage()).isGreaterThanOrEqualTo(1);
        assertThat(goblin.getHp()).isEqualTo(Math.max(0, initialHp - outcome.damage()));

        boolean leveled = player.gainXp(60);
        assertThat(leveled).isTrue();
        assertThat(player.getLevel()).isEqualTo(2);
    }

    @Test
    void shouldGenerateLootAndBossWave() {
        LootGenerator loot = new LootGenerator(new Random(1));
        assertThat(loot.maybeDropLoot(Enemy.Type.BOSS)).isPresent();

        EnemyFactory factory = new EnemyFactory(new Random(3));
        var wave3 = factory.createWave(ArenaConfig.BOSS_WAVE_INTERVAL, 20, 12, 10, 6);
        assertThat(wave3).anyMatch(e -> e.getType() == Enemy.Type.BOSS);
    }

    @Test
    void shouldTriggerGameOverWhenPlayerDies() {
        CombatEngine combat = new CombatEngine(new Random(1));
        Player player = new Player(5, 5);
        Enemy boss = new Enemy(Enemy.Type.BOSS, 5, 6, 5);

        while (player.isAlive()) {
            combat.enemyAttack(boss, player);
        }
        assertThat(player.isAlive()).isFalse();
        assertThat(player.getHp()).isZero();
    }
}
