package com.pixel.persistence.service;

import com.pixel.engine.GameOutcomeReport;
import com.pixel.persistence.entity.PlayerStatistics;

/**
 * Evaluates a player's current progress value toward an achievement target.
 */
@FunctionalInterface
public interface AchievementCondition {
    int evaluateProgress(PlayerStatistics stats, GameOutcomeReport latestReport);
}
