package com.pixel.persistence.repository;

import com.pixel.persistence.entity.PlayerSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlayerSettingsRepository extends JpaRepository<PlayerSettings, Integer> {
    Optional<PlayerSettings> findByPlayerId(Integer playerId);
}
