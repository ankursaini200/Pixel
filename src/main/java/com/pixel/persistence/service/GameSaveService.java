package com.pixel.persistence.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pixel.persistence.entity.GameSave;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.repository.GameSaveRepository;
import com.pixel.persistence.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Reusable Jackson-based save/resume persistence service with version validation and corruption handling.
 */
@Service
public class GameSaveService {

    private final GameSaveRepository saveRepository;
    private final PlayerRepository playerRepository;
    private final ObjectMapper objectMapper;

    public GameSaveService(
            GameSaveRepository saveRepository,
            PlayerRepository playerRepository,
            ObjectMapper objectMapper
    ) {
        this.saveRepository = saveRepository;
        this.playerRepository = playerRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void saveGame(Integer playerId, String gameId, int saveVersion, Object statePayload) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ProfileException("Player not found: " + playerId));
        try {
            JsonNode payloadNode = objectMapper.valueToTree(statePayload);
            GameSaveData envelope = new GameSaveData(
                    gameId, saveVersion, playerId, Instant.now().toString(), payloadNode);
            String json = objectMapper.writeValueAsString(envelope);

            GameSave entity = saveRepository.findByPlayerIdAndGameId(playerId, gameId)
                    .orElseGet(() -> new GameSave(player, gameId, saveVersion, json));
            entity.updateState(saveVersion, json);
            saveRepository.save(entity);
        } catch (JsonProcessingException e) {
            throw new GameSaveException("Failed to serialize save state for " + gameId, e);
        }
    }

    @Transactional(readOnly = true)
    public <T> Optional<T> loadGame(Integer playerId, String gameId, int expectedVersion, Class<T> payloadType) {
        Optional<GameSave> existing = saveRepository.findByPlayerIdAndGameId(playerId, gameId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        GameSave save = existing.get();
        if (save.getSaveVersion() != expectedVersion) {
            throw new GameSaveException("Incompatible save version for " + gameId
                    + ": expected " + expectedVersion + " but found " + save.getSaveVersion());
        }
        try {
            GameSaveData envelope = objectMapper.readValue(save.getStateJson(), GameSaveData.class);
            if (envelope == null || !gameId.equals(envelope.gameId()) || envelope.state() == null) {
                throw new GameSaveException("Corrupted save metadata for " + gameId);
            }
            return Optional.of(objectMapper.treeToValue(envelope.state(), payloadType));
        } catch (JsonProcessingException e) {
            throw new GameSaveException("Corrupted save data for " + gameId, e);
        }
    }

    @Transactional
    public void deleteSave(Integer playerId, String gameId) {
        saveRepository.deleteByPlayerIdAndGameId(playerId, gameId);
    }
}
