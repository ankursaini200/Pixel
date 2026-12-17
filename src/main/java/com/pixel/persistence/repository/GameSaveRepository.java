package com.pixel.persistence.repository;

import com.pixel.persistence.entity.GameSave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameSaveRepository extends JpaRepository<GameSave, Integer> {
    Optional<GameSave> findByPlayerIdAndGameId(Integer playerId, String gameId);
    void deleteByPlayerIdAndGameId(Integer playerId, String gameId);
}
