package com.pixel.games.roguelikearena;

/**
 * Weapons equippable by the player in Roguelike Arena.
 */
public record Weapon(
        String name,
        int minDamage,
        int maxDamage,
        double critBonus
) {
    public static final Weapon RUSTY_BLADE = new Weapon("Rusty Blade", 8, 12, 0.0);
    public static final Weapon IRON_LONGSWORD = new Weapon("Iron Longsword", 12, 18, 0.05);
    public static final Weapon SHADOW_DAGGER = new Weapon("Shadow Dagger", 10, 16, 0.20);
    public static final Weapon RUNE_GREATSWORD = new Weapon("Rune Greatsword", 18, 26, 0.10);
}
