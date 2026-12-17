package com.pixel.games.roguelikearena;

/**
 * Special combat abilities consuming player stamina.
 */
public enum Ability {
    WHIRLWIND("Whirlwind Strike", ArenaConfig.ABILITY_STAMINA_COST, "Hits all adjacent enemies for heavy damage"),
    SECOND_WIND("Second Wind", 15, "Restores 25 HP in the heat of battle");

    private final String label;
    private final int staminaCost;
    private final String description;

    Ability(String label, int staminaCost, String description) {
        this.label = label;
        this.staminaCost = staminaCost;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public int getStaminaCost() {
        return staminaCost;
    }

    public String getDescription() {
        return description;
    }
}
