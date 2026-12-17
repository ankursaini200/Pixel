package com.pixel.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Tracks a player's progress and unlock state for an Achievement.
 */
@Entity
@Table(name = "player_achievements",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "achievement_id"}))
public class PlayerAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;

    @Column(name = "progress_value", nullable = false)
    private int progressValue;

    @Column(nullable = false)
    private boolean unlocked;

    @Column(name = "unlocked_at")
    private String unlockedAt;

    protected PlayerAchievement() {
    }

    public PlayerAchievement(Player player, Achievement achievement) {
        this.player = player;
        this.achievement = achievement;
        this.progressValue = 0;
        this.unlocked = false;
    }

    public boolean updateProgress(int newValue) {
        if (unlocked) {
            return false;
        }
        this.progressValue = Math.min(achievement.getTargetValue(), Math.max(this.progressValue, newValue));
        if (this.progressValue >= achievement.getTargetValue()) {
            this.unlocked = true;
            this.unlockedAt = Instant.now().toString();
            return true;
        }
        return false;
    }

    public Integer getId() { return id; }
    public Player getPlayer() { return player; }
    public Achievement getAchievement() { return achievement; }
    public int getProgressValue() { return progressValue; }
    public boolean isUnlocked() { return unlocked; }
    public String getUnlockedAt() { return unlockedAt; }
}
