# PIXEL v0.1.0-beta — Release Test Checklist

| # | Gate | Verification Method | Status |
|---|---|---|---|
| 1 | Clean build & full automated test suite | `./mvnw clean test` (**120** tests, 0 failures, 0 errors, 0 skipped) | **PASS** |
| 2 | JaCoCo coverage report generation | `./mvnw verify` (`91.0%` engine lines; `76.1%` active lines / `72.7%` total) | **PASS** |
| 3 | Executable JAR packaging | `./mvnw package -DskipTests` (`target/pixel-0.1.0.jar`) | **PASS** |
| 4 | Core engine lifecycle, loop & input isolation | `CoreEngineReliabilityTest`, `GameManagerTest`, `GameRegistryTest`, `GameStateTest` | **PASS** |
| 5 | All 6 active games verified with deterministic seeds | `Snake*`, `TicTacToe*`, `SpaceInvaders*`, `PacMan*`, `ConnectFour*`, `Tetris*` (58 tests) | **PASS** |
| 6 | ASCII-only rendering & virtual terminal resize | `AsciiSpriteTest`, `AsciiAndRendererReliabilityTest` | **PASS** |
| 7 | Offline SQLite persistence & profile isolation | `Phase6PersistenceIntegrationTest`, `ScorePersistenceAllGamesTest`, `LauncherPersistenceIntegrationTest` | **PASS** |
| 8 | Engine step latency & thread leak check | `EnginePerformanceBenchmarkTest` | **PASS** |
| 9 | Docker Compose validation | `docker compose config -q` | **PASS** |
| 10 | Multi-stage Docker build & internal tests | `docker build -t pixel:test .` (**527MB**) | **PASS** |
| 11 | Docker non-root (`pixel` UID `10001`) & DB persistence | Verified `/data/pixel.db` (`110592` B) preserved across 2 container runs | **PASS** |
| 12 | Docker interactive PTY & ANSI rendering | Python `pty` run of `pixel:test` (`HAS_ANSI: True`, `HAS_PIXEL: True`) | **PASS** |
| 13 | CI workflow tag-only release publishing | `.github/workflows/docker-publish.yml` (`refs/tags/v*`, no `latest` on `-beta`) | **PASS** |
