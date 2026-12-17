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

/**
 * Persisted score entry for a completed or interrupted game session.
 */
@Entity
@Table(name = "game_scores")
public class GameScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "game_mode", nullable = false)
    private String gameMode;

    @Column(nullable = false)
    private int score;

    @Column(name = "duration_seconds", nullable = false)
    private long durationSeconds;

    @Column(nullable = false)
    private String outcome;

    @Column(name = "metadata_json")
    private String metadataJson;

    @Column(name = "played_at", nullable = false)
    private String playedAt;

    protected GameScore() {
    }

    public GameScore(
            String sessionId,
            Player player,
            String gameId,
            String gameMode,
            int score,
            long durationSeconds,
            String outcome,
            String metadataJson,
            String playedAt
    ) {
        this.sessionId = sessionId;
        this.player = player;
        this.gameId = gameId;
        this.gameMode = gameMode;
        this.score = score;
        this.durationSeconds = durationSeconds;
        this.outcome = outcome;
        this.metadataJson = metadataJson;
        this.playedAt = playedAt;
    }

    public Integer getId() { return id; }
    public String getSessionId() { return sessionId; }
    public Player getPlayer() { return player; }
    public String getGameId() { return gameId; }
    public String getGameMode() { return gameMode; }
    public int getScore() { return score; }
    public long getDurationSeconds() { return durationSeconds; }
    public String getOutcome() { return outcome; }
    public String getMetadataJson() { return metadataJson; }
    public String getPlayedAt() { return playedAt; }
}
