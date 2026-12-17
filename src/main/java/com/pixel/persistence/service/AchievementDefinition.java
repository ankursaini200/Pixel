package com.pixel.persistence.service;

/**
 * Declarative definition of an achievement and its evaluation condition.
 */
public record AchievementDefinition(
        String code,
        String gameId,
        String title,
        String description,
        int targetValue,
        AchievementCondition condition
) {
}
