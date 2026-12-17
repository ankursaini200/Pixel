package com.pixel.games.roguelikearena;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Player character state, stats, inventory, and progression for Roguelike Arena.
 */
public class Player {

    private int x;
    private int y;
    private int hp;
    private int maxHp;
    private int stamina;
    private int maxStamina;
    private int defense;
    private int level;
    private int xp;
    private int xpToNextLevel;
    private Weapon weapon;
    private final List<Item> inventory = new ArrayList<>();

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.maxHp = ArenaConfig.INITIAL_PLAYER_HP;
        this.hp = maxHp;
        this.maxStamina = ArenaConfig.INITIAL_PLAYER_STAMINA;
        this.stamina = maxStamina;
        this.defense = 3;
        this.level = 1;
        this.xp = 0;
        this.xpToNextLevel = 50;
        this.weapon = Weapon.RUSTY_BLADE;
    }

    public void moveTo(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public void takeDamage(int amount) {
        this.hp = Math.max(0, this.hp - Math.max(0, amount));
    }

    public void heal(int amount) {
        this.hp = Math.min(maxHp, this.hp + Math.max(0, amount));
    }

    public boolean spendStamina(int cost) {
        if (stamina < cost) {
            return false;
        }
        stamina -= cost;
        return true;
    }

    public void regenerateStamina(int amount) {
        this.stamina = Math.min(maxStamina, this.stamina + Math.max(0, amount));
    }

    public boolean gainXp(int amount) {
        this.xp += Math.max(0, amount);
        boolean leveledUp = false;
        while (this.xp >= this.xpToNextLevel) {
            this.xp -= this.xpToNextLevel;
            this.level++;
            this.maxHp += 15;
            this.hp = this.maxHp;
            this.maxStamina += 5;
            this.stamina = this.maxStamina;
            this.defense += 1;
            this.xpToNextLevel = (int) Math.round(this.xpToNextLevel * 1.4);
            leveledUp = true;
        }
        return leveledUp;
    }

    public void addItem(Item item) {
        if (item != null && inventory.size() < 8) {
            inventory.add(item);
        }
    }

    public String useItem(int index) {
        if (index < 0 || index >= inventory.size()) {
            return "Invalid item slot.";
        }
        Item item = inventory.remove(index);
        return switch (item.type()) {
            case HEALTH_POTION -> {
                heal(item.value());
                yield "Used " + item.name() + " -> HP: " + hp + "/" + maxHp;
            }
            case STAMINA_TONIC -> {
                regenerateStamina(item.value());
                yield "Used " + item.name() + " -> STM: " + stamina + "/" + maxStamina;
            }
            case ARMOR_SHARD -> {
                this.defense += item.value();
                yield "Equipped " + item.name() + " -> DEF: " + defense;
            }
            case WEAPON -> {
                this.weapon = item.weaponUpgrade();
                yield "Equipped " + weapon.name() + " (" + weapon.minDamage() + "-" + weapon.maxDamage() + " DMG)";
            }
        };
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getStamina() { return stamina; }
    public int getMaxStamina() { return maxStamina; }
    public int getDefense() { return defense; }
    public int getLevel() { return level; }
    public int getXp() { return xp; }
    public int getXpToNextLevel() { return xpToNextLevel; }
    public Weapon getWeapon() { return weapon; }
    public void setWeapon(Weapon weapon) { this.weapon = weapon; }
    public List<Item> getInventory() { return Collections.unmodifiableList(inventory); }
}
