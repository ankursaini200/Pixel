package com.pixel.games.roguelikearena;

import java.util.Optional;
import java.util.Random;

/**
 * Generates random loot drops after enemy defeats and wave completions.
 */
public class LootGenerator {

    private final Random random;

    public LootGenerator(Random random) {
        this.random = random;
    }

    public Optional<Item> maybeDropLoot(Enemy.Type defeatedType) {
        int chance = (defeatedType == Enemy.Type.BOSS) ? 100 : 45;
        if (random.nextInt(100) >= chance) {
            return Optional.empty();
        }
        return Optional.of(rollItem(defeatedType == Enemy.Type.BOSS));
    }

    public Item rollItem(boolean highTier) {
        int roll = random.nextInt(100);
        if (highTier) {
            if (roll < 45) return Item.weaponDrop(Weapon.RUNE_GREATSWORD);
            if (roll < 75) return Item.healthPotion(45);
            return Item.armorShard(2);
        }
        if (roll < 45) return Item.healthPotion(25);
        if (roll < 70) return Item.staminaTonic(20);
        if (roll < 85) return Item.armorShard(1);
        return Item.weaponDrop(random.nextBoolean() ? Weapon.IRON_LONGSWORD : Weapon.SHADOW_DAGGER);
    }
}
