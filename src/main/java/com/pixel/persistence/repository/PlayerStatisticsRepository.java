package com.pixel.persistence.repository;

import com.pixel.persistence.entity.PlayerStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerStatisticsRepository extends JpaRepository<PlayerStatistics, Integer> {
    Optional<PlayerStatistics> findByPlayerId(Integer playerId);
    List<PlayerStatistics> findAllByOrderByHighestScoreDesc();
}
