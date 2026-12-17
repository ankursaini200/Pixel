package com.pixel.games.roguelikearena;

/**
 * Loot items dropped by defeated enemies or awarded between waves.
 */
public record Item(
        String name,
        Type type,
        int value,
        Weapon weaponUpgrade
) {
    public enum Type {
        HEALTH_POTION,
        STAMINA_TONIC,
        ARMOR_SHARD,
        WEAPON
    }

    public static Item healthPotion(int healAmount) {
        return new Item("Health Potion (+" + healAmount + " HP)", Type.HEALTH_POTION, healAmount, null);
    }

    public static Item staminaTonic(int amount) {
        return new Item("Stamina Tonic (+" + amount + " STM)", Type.STAMINA_TONIC, amount, null);
    }

    public static Item armorShard(int defenseBoost) {
        return new Item("Armor Shard (+" + defenseBoost + " DEF)", Type.ARMOR_SHARD, defenseBoost, null);
    }

    public static Item weaponDrop(Weapon weapon) {
        return new Item(weapon.name(), Type.WEAPON, weapon.maxDamage(), weapon);
    }
}
