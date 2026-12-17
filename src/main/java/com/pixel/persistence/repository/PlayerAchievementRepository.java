package com.pixel.persistence.repository;

import com.pixel.persistence.entity.PlayerAchievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerAchievementRepository extends JpaRepository<PlayerAchievement, Integer> {
    Optional<PlayerAchievement> findByPlayerIdAndAchievementId(Integer playerId, Integer achievementId);
    List<PlayerAchievement> findByPlayerIdOrderByAchievementIdAsc(Integer playerId);
    long countByPlayerIdAndUnlockedTrue(Integer playerId);
}
