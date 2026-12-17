package com.pixel.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Local player profile entity stored in SQLite.
 */
@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    @Column(name = "last_active_at", nullable = false)
    private String lastActiveAt;

    protected Player() {
    }

    public Player(String name, boolean isDefault) {
        String now = Instant.now().toString();
        this.name = name;
        this.isDefault = isDefault;
        this.createdAt = now;
        this.lastActiveAt = now;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    public String getCreatedAt() { return createdAt; }
    public String getLastActiveAt() { return lastActiveAt; }
    public void touchLastActive() { this.lastActiveAt = Instant.now().toString(); }
}
