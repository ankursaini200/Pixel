package com.pixel.persistence.service;

import com.pixel.engine.GameOutcomeReport;
import com.pixel.persistence.entity.Achievement;
import com.pixel.persistence.entity.Player;
import com.pixel.persistence.entity.PlayerAchievement;
import com.pixel.persistence.entity.PlayerStatistics;
import com.pixel.persistence.repository.AchievementRepository;
import com.pixel.persistence.repository.PlayerAchievementRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable achievement engine seeding definitions, evaluating progress, and preventing duplicate unlocks.
 */
@Service
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final PlayerAchievementRepository playerAchievementRepository;
    private final Map<String, AchievementDefinition> definitionsByCode = new LinkedHashMap<>();

    public AchievementService(
            AchievementRepository achievementRepository,
            PlayerAchievementRepository playerAchievementRepository
    ) {
        this.achievementRepository = achievementRepository;
        this.playerAchievementRepository = playerAchievementRepository;
        registerBuiltInDefinitions();
    }

    private void registerBuiltInDefinitions() {
        List<AchievementDefinition> defs = List.of(
                // General
                new AchievementDefinition("GEN_FIRST_GAME", "general", "First Game",
                        "Complete your first game.", 1,
                        (s, r) -> s.getTotalGamesPlayed()),
                new AchievementDefinition("GEN_REGULAR_25", "general", "Regular Player",
                        "Play 25 games.", 25,
                        (s, r) -> s.getTotalGamesPlayed()),
                new AchievementDefinition("GEN_VETERAN_100", "general", "Arcade Veteran",
                        "Play 100 games.", 100,
                        (s, r) -> s.getTotalGamesPlayed()),
                new AchievementDefinition("GEN_DEDICATED_10H", "general", "Dedicated Gamer",
                        "Accumulate 10 hours of playtime.", 36_000,
                        (s, r) -> (int) Math.min(Integer.MAX_VALUE, s.getTotalPlaytimeSeconds())),

                // Snake
                new AchievementDefinition("SNAKE_FIRST_BITE", "snake", "First Bite",
                        "Eat your first food in Snake.", 1,
                        (s, r) -> s.getSnakeTotalFood()),
                new AchievementDefinition("SNAKE_LENGTH_20", "snake", "Growing Strong",
                        "Reach a snake length of 20.", 20,
                        (s, r) -> s.getSnakeLongestLength()),
                new AchievementDefinition("SNAKE_SCORE_150", "snake", "Survival Expert",
                        "Reach a Snake high score of 150.", 150,
                        (s, r) -> s.getSnakeHighScore()),

                // Tic-Tac-Toe
                new AchievementDefinition("TTT_FIRST_WIN", "tic-tac-toe", "First Victory",
                        "Win your first Tic-Tac-Toe match.", 1,
                        (s, r) -> s.getTttWins()),
                new AchievementDefinition("TTT_HARD_WIN", "tic-tac-toe", "Strategic Mind",
                        "Win against Hard difficulty in Tic-Tac-Toe.", 1,
                        (s, r) -> ("tic-tac-toe".equals(r.gameId())
                                && r.outcome() == GameOutcomeReport.Outcome.WIN
                                && r.metric("aiHardWin") > 0) ? 1 : 0),

                // Space Invaders
                new AchievementDefinition("SI_FIRST_CONTACT", "space-invaders", "First Contact",
                        "Destroy your first enemy in Space Invaders.", 1,
                        (s, r) -> s.getSiEnemiesDestroyed()),
                new AchievementDefinition("SI_HUNTER_100", "space-invaders", "Alien Hunter",
                        "Destroy 100 Space Invaders enemies.", 100,
                        (s, r) -> s.getSiEnemiesDestroyed()),
                new AchievementDefinition("SI_WAVE_3", "space-invaders", "Wave Survivor",
                        "Reach Wave 3 in Space Invaders.", 3,
                        (s, r) -> s.getSiHighestWave()),

                // Roguelike Arena
                new AchievementDefinition("RA_ROOKIE", "roguelike-arena", "Arena Rookie",
                        "Complete your first wave in Roguelike Arena.", 1,
                        (s, r) -> s.getRaHighestWave() >= 2 ? 1 : ("roguelike-arena".equals(r.gameId()) ? r.metric("wavesCleared") : 0)),
                new AchievementDefinition("RA_HUNTER_50", "roguelike-arena", "Monster Hunter",
                        "Defeat 50 enemies in Roguelike Arena.", 50,
                        (s, r) -> s.getRaEnemiesDefeated()),
                new AchievementDefinition("RA_BOSS_SLAYER", "roguelike-arena", "Boss Slayer",
                        "Defeat your first Arena Boss.", 1,
                        (s, r) -> s.getRaBossesDefeated()),

                // PAC-MAN
                new AchievementDefinition("PACMAN_GHOST_EATER", "pac-man", "Ghost Chaser",
                        "Eat your first frightened ghost in PAC-MAN.", 1,
                        (s, r) -> s.getPacmanGhostsEaten()),
                new AchievementDefinition("PACMAN_PELLETS_100", "pac-man", "Pellet Vacuum",
                        "Collect 100 pellets in PAC-MAN.", 100,
                        (s, r) -> s.getPacmanPelletsCollected()),
                new AchievementDefinition("PACMAN_MAZE_CHAMP", "pac-man", "Maze Champion",
                        "Win a full PAC-MAN run.", 1,
                        (s, r) -> s.getPacmanGamesWon()),

                // Connect Four
                new AchievementDefinition("C4_FIRST_WIN", "connect-four", "Four in a Row",
                        "Win your first Connect Four match.", 1,
                        (s, r) -> s.getC4Wins()),
                new AchievementDefinition("C4_HARD_WIN", "connect-four", "Tactical Mind",
                        "Win against Hard difficulty in Connect Four.", 1,
                        (s, r) -> ("connect-four".equals(r.gameId())
                                && r.outcome() == GameOutcomeReport.Outcome.WIN
                                && r.metric("aiHardWin") > 0) ? 1 : 0),
                new AchievementDefinition("C4_WINS_20", "connect-four", "Competitive Player",
                        "Win 20 Connect Four matches.", 20,
                        (s, r) -> s.getC4Wins()),

                // Tetris
                new AchievementDefinition("TETRIS_FIRST_LINE", "tetris", "Line Breaker",
                        "Clear your first line in Tetris.", 1,
                        (s, r) -> s.getTetrisTotalLines()),
                new AchievementDefinition("TETRIS_QUAD", "tetris", "Tetris Master",
                        "Score at least 800 points in a Tetris run.", 800,
                        (s, r) -> s.getTetrisHighScore()),
                new AchievementDefinition("TETRIS_LEVEL_5", "tetris", "Block Expert",
                        "Reach Level 5 in Tetris.", 5,
                        (s, r) -> s.getTetrisHighestLevel())
        );

        for (AchievementDefinition def : defs) {
            definitionsByCode.put(def.code(), def);
        }
    }

    @PostConstruct
    @Transactional
    public void seedAchievements() {
        for (AchievementDefinition def : definitionsByCode.values()) {
            if (achievementRepository.findByCode(def.code()).isEmpty()) {
                achievementRepository.save(new Achievement(
                        def.code(),
                        def.gameId(),
                        def.title(),
                        def.description(),
                        def.targetValue()
                ));
            }
        }
    }

    @Transactional
    public List<AchievementNotification> evaluateAfterGame(
            Player player,
            PlayerStatistics stats,
            GameOutcomeReport report
    ) {
        seedAchievements();
        List<AchievementNotification> newlyUnlocked = new ArrayList<>();
        List<Achievement> all = achievementRepository.findAllByOrderByIdAsc();

        for (Achievement achievement : all) {
            AchievementDefinition def = definitionsByCode.get(achievement.getCode());
            if (def == null) {
                continue;
            }
            PlayerAchievement pa = playerAchievementRepository
                    .findByPlayerIdAndAchievementId(player.getId(), achievement.getId())
                    .orElseGet(() -> new PlayerAchievement(player, achievement));

            if (pa.isUnlocked()) {
                continue;
            }

            int progress = def.condition().evaluateProgress(stats, report);
            boolean unlockedNow = pa.updateProgress(progress);
            playerAchievementRepository.save(pa);

            if (unlockedNow) {
                newlyUnlocked.add(new AchievementNotification(
                        achievement.getCode(),
                        achievement.getGameId(),
                        achievement.getTitle(),
                        achievement.getDescription()
                ));
            }
        }
        return newlyUnlocked;
    }

    @Transactional
    public List<PlayerAchievement> getPlayerAchievements(Player player) {
        seedAchievements();
        List<Achievement> all = achievementRepository.findAllByOrderByIdAsc();
        List<PlayerAchievement> result = new ArrayList<>(all.size());
        for (Achievement achievement : all) {
            PlayerAchievement pa = playerAchievementRepository
                    .findByPlayerIdAndAchievementId(player.getId(), achievement.getId())
                    .orElseGet(() -> playerAchievementRepository.save(new PlayerAchievement(player, achievement)));
            result.add(pa);
        }
        return result;
    }
}
