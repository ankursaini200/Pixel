package com.pixel.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Per-player persistent terminal and game preferences.
 */
@Entity
@Table(name = "player_settings")
public class PlayerSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false, unique = true)
    private Player player;

    @Column(name = "theme_name", nullable = false)
    private String themeName = "Neon Arcade";

    @Column(name = "animations_enabled", nullable = false)
    private boolean animationsEnabled = true;

    @Column(name = "sound_enabled", nullable = false)
    private boolean soundEnabled = true;

    @Column(name = "ttt_default_difficulty", nullable = false)
    private String tttDefaultDifficulty = "MEDIUM";

    @Column(name = "c4_default_difficulty", nullable = false)
    private String c4DefaultDifficulty = "MEDIUM";

    @Column(name = "updated_at", nullable = false)
    private String updatedAt;

    protected PlayerSettings() {
    }

    public PlayerSettings(Player player) {
        this.player = player;
        this.updatedAt = Instant.now().toString();
    }

    public Integer getId() { return id; }
    public Player getPlayer() { return player; }
    public String getThemeName() { return themeName; }
    public void setThemeName(String themeName) { this.themeName = themeName; touch(); }
    public boolean isAnimationsEnabled() { return animationsEnabled; }
    public void setAnimationsEnabled(boolean animationsEnabled) { this.animationsEnabled = animationsEnabled; touch(); }
    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; touch(); }
    public String getTttDefaultDifficulty() { return tttDefaultDifficulty; }
    public void setTttDefaultDifficulty(String tttDefaultDifficulty) { this.tttDefaultDifficulty = tttDefaultDifficulty; touch(); }
    public String getC4DefaultDifficulty() { return c4DefaultDifficulty; }
    public void setC4DefaultDifficulty(String c4DefaultDifficulty) { this.c4DefaultDifficulty = c4DefaultDifficulty; touch(); }
    public String getUpdatedAt() { return updatedAt; }

    private void touch() {
        this.updatedAt = Instant.now().toString();
    }
}
