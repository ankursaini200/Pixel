package com.pixel.persistence.service;

import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerSettings;
import com.pixel.persistence.repository.PlayerRepository;
import com.pixel.persistence.repository.PlayerSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists per-player terminal and game settings in SQLite.
 */
@Service
public class SettingsPersistenceService {

    private final PlayerSettingsRepository settingsRepository;
    private final PlayerRepository playerRepository;

    public SettingsPersistenceService(
            PlayerSettingsRepository settingsRepository,
            PlayerRepository playerRepository
    ) {
        this.settingsRepository = settingsRepository;
        this.playerRepository = playerRepository;
    }

    @Transactional
    public PlayerSettings getOrCreateSettings(Integer playerId) {
        return settingsRepository.findByPlayerId(playerId)
                .orElseGet(() -> {
                    Player player = playerRepository.findById(playerId)
                            .orElseThrow(() -> new ProfileException("Player not found: " + playerId));
                    return settingsRepository.save(new PlayerSettings(player));
                });
    }

    @Transactional
    public PlayerSettings updateTheme(Integer playerId, String themeName) {
        PlayerSettings settings = getOrCreateSettings(playerId);
        settings.setThemeName(themeName);
        return settingsRepository.save(settings);
    }

    @Transactional
    public PlayerSettings updateAnimations(Integer playerId, boolean enabled) {
        PlayerSettings settings = getOrCreateSettings(playerId);
        settings.setAnimationsEnabled(enabled);
        return settingsRepository.save(settings);
    }

    @Transactional
    public PlayerSettings updateSound(Integer playerId, boolean enabled) {
        PlayerSettings settings = getOrCreateSettings(playerId);
        settings.setSoundEnabled(enabled);
        return settingsRepository.save(settings);
    }
}
