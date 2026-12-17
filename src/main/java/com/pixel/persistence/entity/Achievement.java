package com.pixel.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Achievement definition stored in SQLite.
 */
@Entity
@Table(name = "achievements")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(name = "target_value", nullable = false)
    private int targetValue;

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    protected Achievement() {
    }

    public Achievement(String code, String gameId, String title, String description, int targetValue) {
        this.code = code;
        this.gameId = gameId;
        this.title = title;
        this.description = description;
        this.targetValue = Math.max(1, targetValue);
        this.createdAt = Instant.now().toString();
    }

    public Integer getId() { return id; }
    public String getCode() { return code; }
    public String getGameId() { return gameId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getTargetValue() { return targetValue; }
    public String getCreatedAt() { return createdAt; }
}
