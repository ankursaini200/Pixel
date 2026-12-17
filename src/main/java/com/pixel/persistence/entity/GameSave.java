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
 * Persisted JSON save-state slot per player and game.
 */
@Entity
@Table(name = "game_saves",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "game_id"}))
public class GameSave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "save_version", nullable = false)
    private int saveVersion;

    @Column(name = "state_json", nullable = false)
    private String stateJson;

    @Column(name = "saved_at", nullable = false)
    private String savedAt;

    protected GameSave() {
    }

    public GameSave(Player player, String gameId, int saveVersion, String stateJson) {
        this.player = player;
        this.gameId = gameId;
        this.saveVersion = saveVersion;
        this.stateJson = stateJson;
        this.savedAt = Instant.now().toString();
    }

    public void updateState(int saveVersion, String stateJson) {
        this.saveVersion = saveVersion;
        this.stateJson = stateJson;
        this.savedAt = Instant.now().toString();
    }

    public Integer getId() { return id; }
    public Player getPlayer() { return player; }
    public String getGameId() { return gameId; }
    public int getSaveVersion() { return saveVersion; }
    public String getStateJson() { return stateJson; }
    public String getSavedAt() { return savedAt; }
}
