# PIXEL — Release Test Checklist

| # | Gate | Verification Method | Status |
|---|---|---|---|
| 1 | Clean build & full automated test suite | `./mvnw clean test` (118 tests, 0 failures, 0 errors, 0 skipped) | **PASS** |
| 2 | JaCoCo coverage report generation | `./mvnw verify` (`target/site/jacoco/jacoco.csv`, 71.9% lines / 51.9% branches) | **PASS** |
| 3 | Executable JAR packaging | `./mvnw package -DskipTests` (`target/pixel-0.1.0.jar`) | **PASS** |
| 4 | Core engine lifecycle, loop & input isolation | `CoreEngineReliabilityTest`, `GameManagerTest`, `GameRegistryTest`, `GameStateTest` | **PASS** |
| 5 | All 6 active games verified with deterministic seeds | `Snake*`, `TicTacToe*`, `SpaceInvaders*`, `PacMan*`, `ConnectFour*`, `Tetris*` (58 tests) | **PASS** |
| 6 | ASCII-only rendering & virtual terminal resize | `AsciiSpriteTest`, `AsciiAndRendererReliabilityTest` | **PASS** |
| 7 | Offline SQLite persistence & profile isolation | `Phase6PersistenceIntegrationTest`, `DatabaseConfigTest` (`@ActiveProfiles("test")`) | **PASS** |
| 8 | Engine step latency & thread leak check | `EnginePerformanceBenchmarkTest` | **PASS** |
| 9 | Docker Compose validation | `docker compose config -q` | **PASS** |
| 10 | Multi-stage Docker build & internal tests | `docker build -t pixel:test .` | **PASS** |
| 11 | Docker non-root execution (`pixel` UID `10001`) & `/data` perms | `docker run --rm --entrypoint sh pixel:test -c "id -u && id -un && ls -ld /data"` | **PASS** |
| 12 | Docker interactive PTY & ANSI rendering | Python `pty` run of `pixel:test` (`HAS_ANSI: True`, `HAS_PIXEL: True`) | **PASS** |
| 13 | CI workflow tag-only release publishing | `.github/workflows/docker-publish.yml` | **PASS** |
