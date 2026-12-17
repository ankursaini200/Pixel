package com.pixel.persistence.service;

import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerSettings;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.repository.PlayerRepository;
import com.pixel.persistence.repository.PlayerSettingsRepository;
import com.pixel.persistence.repository.PlayerStatisticsRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages local player profiles (create, switch, rename, delete) with isolated stats and settings.
 */
@Service
public class PlayerProfileService {

    public static final String DEFAULT_PLAYER_NAME = "PLAYER_1";

    private final PlayerRepository playerRepository;
    private final PlayerStatisticsRepository statisticsRepository;
    private final PlayerSettingsRepository settingsRepository;

    public PlayerProfileService(
            PlayerRepository playerRepository,
            PlayerStatisticsRepository statisticsRepository,
            PlayerSettingsRepository settingsRepository
    ) {
        this.playerRepository = playerRepository;
        this.statisticsRepository = statisticsRepository;
        this.settingsRepository = settingsRepository;
    }

    @PostConstruct
    @Transactional
    public void ensureDefaultProfile() {
        if (playerRepository.count() == 0) {
            createProfileInternal(DEFAULT_PLAYER_NAME, true);
        } else if (playerRepository.findFirstByIsDefaultTrue().isEmpty()) {
            List<Player> all = playerRepository.findAllByOrderByIdAsc();
            if (!all.isEmpty()) {
                Player first = all.getFirst();
                first.setDefault(true);
                playerRepository.save(first);
            }
        }
    }

    @Transactional
    public Player getActivePlayer() {
        ensureDefaultProfile();
        return playerRepository.findFirstByIsDefaultTrue()
                .orElseGet(() -> playerRepository.findAllByOrderByIdAsc().getFirst());
    }

    @Transactional(readOnly = true)
    public List<Player> getAllProfiles() {
        return playerRepository.findAllByOrderByIdAsc();
    }

    @Transactional
    public Player createProfile(String rawName) {
        String name = normalizeAndValidateName(rawName);
        if (playerRepository.existsByNameIgnoreCase(name)) {
            throw new ProfileException("Profile already exists: " + name);
        }
        return createProfileInternal(name, false);
    }

    @Transactional
    public Player selectProfile(Integer playerId) {
        Player target = playerRepository.findById(playerId)
                .orElseThrow(() -> new ProfileException("Profile not found: " + playerId));
        for (Player p : playerRepository.findAll()) {
            p.setDefault(p.getId().equals(playerId));
            if (p.getId().equals(playerId)) {
                p.touchLastActive();
            }
            playerRepository.save(p);
        }
        return target;
    }

    @Transactional
    public Player renameProfile(Integer playerId, String rawNewName) {
        String newName = normalizeAndValidateName(rawNewName);
        Player target = playerRepository.findById(playerId)
                .orElseThrow(() -> new ProfileException("Profile not found: " + playerId));

        playerRepository.findByNameIgnoreCase(newName).ifPresent(existing -> {
            if (!existing.getId().equals(playerId)) {
                throw new ProfileException("Profile name already in use: " + newName);
            }
        });

        target.setName(newName);
        target.touchLastActive();
        return playerRepository.save(target);
    }

    @Transactional
    public void deleteProfile(Integer playerId) {
        List<Player> all = playerRepository.findAllByOrderByIdAsc();
        if (all.size() <= 1) {
            throw new ProfileException("Cannot delete the only remaining profile.");
        }
        Player target = playerRepository.findById(playerId)
                .orElseThrow(() -> new ProfileException("Profile not found: " + playerId));
        boolean wasDefault = target.isDefault();
        playerRepository.delete(target);
        playerRepository.flush();

        if (wasDefault) {
            List<Player> remaining = playerRepository.findAllByOrderByIdAsc();
            if (!remaining.isEmpty()) {
                Player next = remaining.getFirst();
                next.setDefault(true);
                playerRepository.save(next);
            }
        }
    }

    private Player createProfileInternal(String name, boolean isDefault) {
        Player player = playerRepository.save(new Player(name, isDefault));
        statisticsRepository.save(new PlayerStatistics(player));
        settingsRepository.save(new PlayerSettings(player));
        return player;
    }

    private String normalizeAndValidateName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            throw new ProfileException("Profile name must not be empty.");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() > 20) {
            throw new ProfileException("Profile name must be 20 characters or fewer.");
        }
        return trimmed;
    }
}
