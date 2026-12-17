# PIXEL — Test Report

**Environment:** Arch Linux (`7.3.8-arch1-1`), OpenJDK `21.0.13.1`, Apache Maven `3.10.2`

## Executed Commands & Results

| Command | Outcome | Tests | Failures / Errors / Skipped |
| --- | --- | --- | --- |
| `./mvnw clean test` | **PASS** | **85** | 0 / 0 / 0 |
| `docker build -t pixel:audit .` | **PASS** | **85** | All 85 tests passed inside builder stage |

## Suite Breakdown (85 Tests)

- `Phase6PersistenceIntegrationTest`: 5 passed (including PAC-MAN achievement isolation)
- `Phase8ComprehensiveTest`: 1 passed (full 6-game user journey + persistence verification)
- `Phase5IntegrationTest`, `Phase4IntegrationTest`, `Phase3IntegrationTest`: 9 passed
- `PacManTest`: 6 passed
- `SnakeEngineTest`: 8 passed
- `SpaceInvadersEngineTest`: 8 passed
- `TicTacToeTest`: 6 passed
- `TetrisEngineTest`: 5 passed
- `ConnectFourTest`: 4 passed
- `ArenaEngineTest`: 4 passed
- `LauncherControllerTest`: 7 passed
- `GameCatalogTest`: 3 passed
- `GameManagerTest`: 5 passed (including `REAL_TIME` initial-frame render regression test)
- `GameRegistryTest`: 3 passed
- `GameStateTest`: 2 passed
- `ScreenRendererTest`: 3 passed (including Home onboarding copy regression test)
- `AsciiSpriteTest`: 2 passed
- `DatabaseConfigTest`: 1 passed (unwritable data directory error-handling regression test)
- `PixelApplicationTests`: 1 passed
- `TerminalManagerTest`: 1 passed
- `LanternaInputTranslatorTest`: 1 passed
