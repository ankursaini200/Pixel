package com.pixel.games.roguelikearena;

import com.pixel.engine.GameColor;

/**
 * Enemy entity and archetype definitions for Roguelike Arena.
 */
public class Enemy {

    public enum Type {
        GOBLIN("Goblin", "g", 22, 7, 1, 15, 2, GameColor.BRIGHT_GREEN),
        SKELETON("Skeleton", "s", 34, 10, 3, 25, 1, GameColor.WHITE),
        ORC("Orc", "O", 56, 15, 5, 40, 1, GameColor.YELLOW),
        ASSASSIN("Assassin", "a", 28, 16, 2, 35, 2, GameColor.BRIGHT_CYAN),
        BOSS("Arena Warlord", "B", 130, 20, 6, 150, 1, GameColor.RED);

        private final String name;
        private final String symbol;
        private final int baseHp;
        private final int baseDamage;
        private final int defense;
        private final int xpReward;
        private final int movesPerTurn;
        private final GameColor color;

        Type(String name, String symbol, int baseHp, int baseDamage, int defense,
             int xpReward, int movesPerTurn, GameColor color) {
            this.name = name;
            this.symbol = symbol;
            this.baseHp = baseHp;
            this.baseDamage = baseDamage;
            this.defense = defense;
            this.xpReward = xpReward;
            this.movesPerTurn = movesPerTurn;
            this.color = color;
        }

        public String getName() { return name; }
        public String getSymbol() { return symbol; }
        public int getBaseHp() { return baseHp; }
        public int getBaseDamage() { return baseDamage; }
        public int getDefense() { return defense; }
        public int getXpReward() { return xpReward; }
        public int getMovesPerTurn() { return movesPerTurn; }
        public GameColor getColor() { return color; }
    }

    private final Type type;
    private int x;
    private int y;
    private int hp;
    private final int maxHp;
    private final int attackDamage;
    private final int defense;

    public Enemy(Type type, int x, int y, int waveNumber) {
        this.type = type;
        this.x = x;
        this.y = y;
        double scale = 1.0 + Math.max(0, waveNumber - 1) * 0.15;
        this.maxHp = (int) Math.round(type.getBaseHp() * scale);
        this.hp = this.maxHp;
        this.attackDamage = (int) Math.round(type.getBaseDamage() * scale);
        this.defense = type.getDefense();
    }

    public void moveTo(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void takeDamage(int amount) {
        this.hp = Math.max(0, this.hp - Math.max(0, amount));
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int distanceTo(int tx, int ty) {
        return Math.abs(this.x - tx) + Math.abs(this.y - ty);
    }

    public Type getType() { return type; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttackDamage() { return attackDamage; }
    public int getDefense() { return defense; }
}
