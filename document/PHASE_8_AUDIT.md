# PIXEL — Phase 8 Project Audit

**Date:** 2026-12-17  
**Scope:** Complete codebase audit across Phases 1–6 (Core UI, Game Engine, 6 Built-in Games, SQLite Persistence, Profiles, Statistics, Achievements, Leaderboards, Settings, Save-State Infrastructure).

---

## 1. Current Implementation Status

| Area | Status | Notes |
| --- | --- | --- |
| **Phase 1: Terminal UI & Launcher** | Implemented | Lanterna 3.1.5 non-web Spring Boot CLI (`spring.main.web-application-type=none`). |
| **Phase 2: Core Game Engine** | Implemented | `ArcadeGame`, `GameManager`, `GameRegistry`, `GameSession`, `GameLoop`, `GameInput`, `GameRenderer`. |
| **Phase 3: Snake & Tic-Tac-Toe** | Implemented | Real-time Snake + Turn-based Tic-Tac-Toe (Easy/Medium/Hard Minimax Alpha-Beta). |
| **Phase 4: Space Invaders** | Implemented | Real-time waves, 3 enemy types, delta-time movement, Boss encounter. |
| **Phase 5: Roguelike Arena, Connect Four, Tetris** | Implemented | Turn-based Roguelike, Connect Four (Minimax Alpha-Beta), 7-bag SRS-kick Tetris. |
| **Phase 6: Persistence, Profiles, Stats, Achievements** | Implemented | SQLite + Flyway + Spring Data JPA + Jackson `GameSaveService`. |
| **Phase 7: Plugin System** | **Not Implemented** | No `plugin-api`, `PluginManager`, `PluginLoader`, or `PLUGINS` UI exists in this repository. |

---

## 2. Critical & High-Priority Bugs Found

1. **Initial Blank-Frame Delay in `GameLoop` (`REAL_TIME` games)**:
   - On `GameLoop.start()`, `lastUpdateAtMs` is initialized to `System.currentTimeMillis()`, so `REAL_TIME` games (e.g., Tetris with `650ms` or Snake with `160ms` tick) do not render their first frame until the first `tickIntervalMs` elapses.
   - **Remediation:** Render an initial frame on the first tick for both `REAL_TIME` and `TURN_BASED` modes.
2. **Stale Phase 1 Onboarding Text on Home Screen**:
   - `ScreenRenderer.renderHome()` still displays `"Tip: Open [2] GAMES to preview the 6 upcoming arcade titles."` even though all 6 games are now playable.
   - **Remediation:** Update Home screen onboarding copy to reflect playable games, `[3] PROFILES`, `[5] ACHIEVEMENTS`, and `[6] LEADERBOARD`.
3. **Uncaught Startup Stack Trace on Corrupted/Unwritable Database**:
   - If `~/.pixel/pixel.db` is unreadable or corrupted, `PixelApplication.main()` prints a raw Spring `BeanCreationException` stack trace.
   - **Remediation:** Catch startup database/Flyway exceptions in `PixelApplication` and print a clean, actionable recovery message to `stderr`.

---

## 3. Architectural, Security & Performance Concerns

- **Single-Module Maven Project**: The repository uses a single `pom.xml` rather than a multi-module layout. This keeps builds fast and simple, though a future Phase 7 plugin API would benefit from extracting `com.pixel.engine` into a `pixel-api` module.
- **Plugin Security Model**: Because Phase 7 is not implemented, no untrusted JARs are loaded at runtime. Future plugin loading must require explicit user trust confirmation before enabling/executing any third-party JAR, as standard Java `ClassLoader` isolation is not a security sandbox.
- **Serialization Safety**: `GameSaveService` uses Jackson `ObjectMapper` without polymorphic default typing, preventing deserialization gadget attacks, and validates `saveVersion` and `gameId`.
- **SQLite Concurrency**: Configured with `maximum-pool-size=1` and `PRAGMA foreign_keys = ON;` to prevent `SQLITE_BUSY` errors and enforce referential integrity.
- **Thread & Resource Lifecycle**: `GameLoop` uses a single daemon `ScheduledExecutorService` per active session and calls `shutdownNow()` + `awaitTermination` in `finally`. `TerminalManager` registers a JVM shutdown hook to restore terminal state on `Ctrl+C` or `SIGTERM`.

---

## 4. Testing Gaps

- Need an end-to-end user-journey integration test verifying: profile creation -> playing/completing all 6 games -> score persistence -> statistics updates -> achievement unlocking -> reloading state across a fresh query/service boundary.
- Need explicit tests for `GameLoop` initial frame rendering and corrupted/missing DB graceful failure handling.

---

## 5. Prioritized Remediation Plan

1. **P0**: Fix `GameLoop` initial frame render for `REAL_TIME` games.
2. **P0**: Add graceful database startup error handling in `PixelApplication`.
3. **P1**: Update `ScreenRenderer` Home screen onboarding copy.
4. **P1**: Add `Phase8ComprehensiveTest` covering all 6 games end-to-end + persistence + DB error handling.
5. **P1**: Create Linux `pixel` launcher script, `install.sh`, `LICENSE`, `CHANGELOG.md`, and complete documentation (`README.md`, `ARCHITECTURE.md`, `CONTRIBUTING.md`, `PLUGIN_DEVELOPMENT.md`, `USER_GUIDE.md`).
6. **P0**: Run `./mvnw clean test`, `./mvnw clean package`, and verify the `pixel` launcher from an external directory.
