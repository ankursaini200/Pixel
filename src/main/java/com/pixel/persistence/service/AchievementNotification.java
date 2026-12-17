package com.pixel.persistence.service;

/**
 * Notification emitted when a player unlocks an achievement.
 */
public record AchievementNotification(
        String code,
        String gameId,
        String title,
        String description
) {
}
