package com.pixel.persistence.service;

import com.pixel.persistence.entity.GameScore;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.repository.GameScoreRepository;
import com.pixel.persistence.repository.PlayerStatisticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Provides local overall, per-game, and player-ranked leaderboards.
 */
@Service
public class LeaderboardService {

    public record ScoreRankEntry(
            int rank,
            String playerName,
            String gameId,
            int score,
            String outcome,
            String playedAt
    ) {
    }

    public record PlayerRankEntry(
            int rank,
            String playerName,
            int highestScore,
            int totalWins,
            int totalGamesPlayed
    ) {
    }

    private final GameScoreRepository scoreRepository;
    private final PlayerStatisticsRepository statisticsRepository;

    public LeaderboardService(
            GameScoreRepository scoreRepository,
            PlayerStatisticsRepository statisticsRepository
    ) {
        this.scoreRepository = scoreRepository;
        this.statisticsRepository = statisticsRepository;
    }

    @Transactional(readOnly = true)
    public List<ScoreRankEntry> getOverallTopScores() {
        return toRankedScores(scoreRepository.findTop20ByOrderByScoreDescPlayedAtAsc());
    }

    @Transactional(readOnly = true)
    public List<ScoreRankEntry> getGameLeaderboard(String gameId) {
        return toRankedScores(scoreRepository.findTop20ByGameIdOrderByScoreDescPlayedAtAsc(gameId));
    }

    @Transactional(readOnly = true)
    public List<PlayerRankEntry> getTopPlayers() {
        List<PlayerStatistics> all = new ArrayList<>(statisticsRepository.findAllByOrderByHighestScoreDesc());
        all.sort(Comparator.comparingInt(PlayerStatistics::getHighestScore).reversed()
                .thenComparing(Comparator.comparingInt(PlayerStatistics::getTotalWins).reversed())
                .thenComparing(Comparator.comparingLong(PlayerStatistics::getTotalScore).reversed())
                .thenComparing(ps -> ps.getPlayer().getName()));

        List<PlayerRankEntry> ranked = new ArrayList<>(all.size());
        int currentRank = 1;
        for (int i = 0; i < all.size(); i++) {
            PlayerStatistics ps = all.get(i);
            if (i > 0 && ps.getHighestScore() < all.get(i - 1).getHighestScore()) {
                currentRank = i + 1;
            }
            ranked.add(new PlayerRankEntry(
                    currentRank,
                    ps.getPlayer().getName(),
                    ps.getHighestScore(),
                    ps.getTotalWins(),
                    ps.getTotalGamesPlayed()
            ));
        }
        return ranked;
    }

    @Transactional(readOnly = true)
    public int getPlayerBestForGame(Integer playerId, String gameId) {
        List<GameScore> scores = scoreRepository.findByPlayerIdAndGameIdOrderByScoreDesc(playerId, gameId);
        return scores.isEmpty() ? 0 : scores.getFirst().getScore();
    }

    private List<ScoreRankEntry> toRankedScores(List<GameScore> scores) {
        List<ScoreRankEntry> result = new ArrayList<>(scores.size());
        int currentRank = 1;
        for (int i = 0; i < scores.size(); i++) {
            GameScore gs = scores.get(i);
            if (i > 0 && gs.getScore() < scores.get(i - 1).getScore()) {
                currentRank = i + 1;
            }
            result.add(new ScoreRankEntry(
                    currentRank,
                    gs.getPlayer().getName(),
                    gs.getGameId(),
                    gs.getScore(),
                    gs.getOutcome(),
                    gs.getPlayedAt()
            ));
        }
        return result;
    }
}
