package com.pixel.persistence.repository;

import com.pixel.persistence.entity.GameScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameScoreRepository extends JpaRepository<GameScore, Integer> {
    boolean existsBySessionId(String sessionId);
    List<GameScore> findTop20ByOrderByScoreDescPlayedAtAsc();
    List<GameScore> findTop20ByGameIdOrderByScoreDescPlayedAtAsc(String gameId);
    List<GameScore> findByPlayerIdAndGameIdOrderByScoreDesc(Integer playerId, String gameId);
    List<GameScore> findByPlayerIdOrderByPlayedAtDesc(Integer playerId);
}
