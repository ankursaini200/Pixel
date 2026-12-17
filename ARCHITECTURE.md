# PIXEL Architecture

## Overview

PIXEL is a standalone, non-web Spring Boot 3.5 CLI application (`spring.main.web-application-type=none`) built on Java 21. It separates terminal rendering, game engine lifecycle, individual game logic, and SQLite persistence into clean layers.

## Package Structure

- `com.pixel.common` — Application constants (`AppConstants`).
- `com.pixel.config` — `TerminalConfig` and `DatabaseConfig` (ensures `~/.pixel` exists before DataSource init).
- `com.pixel.engine` — Core game engine (`ArcadeGame`, `GameContext`, `GameManager`, `GameRegistry`, `GameSession`, `GameLoop`, `GameState`, `GameInput`, `GameRenderer`, `GameOutcomeReport`).
- `com.pixel.games.*` — Six active self-contained games (`snake`, `tictactoe`, `spaceinvaders`, `pacman`, `connectfour`, `tetris`) plus `GameCatalog` (legacy `roguelikearena` classes remain unregistered for backward migration compatibility).
- `com.pixel.launcher` — Launcher navigation state (`LauncherMenu`, `LauncherState`, `LauncherController`, `Launcher`).
- `com.pixel.ui` — Lanterna adapters (`TerminalManager`, `ScreenRenderer`, `LanternaGameRenderer`, `LanternaInputTranslator`, `ThemePalette`, `components/*`).
- `com.pixel.persistence` — JPA entities, Spring Data repositories, and transactional services (`PlayerProfileService`, `ScorePersistenceService`, `AchievementService`, `LeaderboardService`, `SettingsPersistenceService`, `GameSaveService`).

## Game Engine & Lifecycle

```text
CREATED ──▶ INITIALIZED ──▶ RUNNING ◀──▶ PAUSED
                               │            │
                               ▼            ▼
                            FINISHED ──▶ SHUTDOWN
                               │
                               └──▶ (restart) ──▶ INITIALIZED
```

- **Single-Threaded `GameLoop`**: Uses one daemon `ScheduledExecutorService` per active session to poll non-blocking `GameInput`, execute `update()`, and flush `render(GameRenderer)`.
- **Zero Lanterna Coupling in Games**: Games interact exclusively with `GameInput`, `GameRenderer`, and `GameContext`.

## Persistence & Data Flow

1. A game finishes (or exits early) and emits a `GameOutcomeReport` via `GameContext.reportResult(...)`.
2. `Launcher` forwards the report to `ScorePersistenceService.recordGameOutcome(...)` inside a `@Transactional` boundary.
3. `ScorePersistenceService` deduplicates by `sessionId`, writes `game_scores` and `game_history`, updates `player_statistics`, and invokes `AchievementService.evaluateAfterGame(...)`.
4. Flyway (`src/main/resources/db/migration/V1__init_pixel_schema.sql`, `V2__add_pacman_stats.sql`) manages schema migrations against `~/.pixel/pixel.db` (or `PIXEL_DATA_DIR`) with `PRAGMA foreign_keys = ON;`.

## Extension & Future Plugin Architecture

`ArcadeGame` and `GameRegistry` already decouple game discovery from the launcher. External JAR plugin loading (Phase 7) is not yet implemented in this release; see [PLUGIN_DEVELOPMENT.md](PLUGIN_DEVELOPMENT.md) for the planned SPI and security model.
