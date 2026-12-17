package com.pixel.persistence.repository;

import com.pixel.persistence.entity.GameHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameHistoryRepository extends JpaRepository<GameHistory, Integer> {
    boolean existsBySessionId(String sessionId);
    List<GameHistory> findTop15ByPlayerIdOrderByPlayedAtDesc(Integer playerId);
    List<GameHistory> findTop15ByPlayerIdAndGameIdOrderByPlayedAtDesc(Integer playerId, String gameId);
}
