# PIXEL — Test Case Catalog

Total automated tests: **118** across **29** test classes (baseline: **85** tests across **23** classes; added: **33** tests across **6** new test classes).

---

## 1. Core Engine, UI & Performance Suites

| Test Class | Tests | Focus Areas |
|---|---:|---|
| `com.pixel.engine.GameStateTest` | 2 | Standard lifecycle transitions, invalid state transition rejection |
| `com.pixel.engine.GameRegistryTest` | 3 | Registration, case-insensitive lookup, duplicate ID rejection, metadata validation |
| `com.pixel.engine.GameManagerTest` | 5 | Session lifecycle, unsupported mode/unknown game, real-time & turn-based loops, `GameOutcomeReport` |
| `com.pixel.engine.CoreEngineReliabilityTest` *(new)* | 8 | Duplicate init/repeated shutdown guards, init/shutdown exception cleanup, immediate initial-frame render on 5000ms tick, pause/finish update halt, thread-count bounds, interrupt handling, invalid/rapid/paused/finished input handling, metadata bounds |
| `com.pixel.engine.ascii.AsciiSpriteTest` | 2 | Per-character colors, transparent spaces, all 6 games rendered on `DefaultVirtualTerminal` |
| `com.pixel.ui.LanternaInputTranslatorTest` | 1 | Arrow keys, Enter, Escape, Backspace, Space, WASD, Ctrl+C, null handling |
| `com.pixel.ui.ScreenRendererTest` | 3 | Launcher screen rendering across sections |
| `com.pixel.ui.TerminalManagerTest` | 1 | Terminal manager lifecycle |
| `com.pixel.ui.AsciiAndRendererReliabilityTest` *(new)* | 2 | Small & resized `DefaultVirtualTerminal` (`60x20` -> `120x40`) across all 6 renderers; `ParticleField` printable ASCII (`32..126`) & bounds invariant |
| `com.pixel.launcher.LauncherControllerTest` | 7 | Navigation, selection, `±1` grid movement, unavailable game notice, profiles/settings |
| `com.pixel.performance.EnginePerformanceBenchmarkTest` *(new)* | 2 | 1,000+ engine ticks latency budget (`< 3000ms`); 20 sequential `GameManager` sessions without thread leaks |

---

## 2. Active Game Suites (All 6 Games)

| Test Class | Tests | Focus Areas |
|---|---:|---|
| `com.pixel.games.snake.SnakeEngineTest` | 8 | Initial center position, 4-way movement, reverse rejection, growth & scoring, wall/self collision |
| `com.pixel.games.snake.SnakeExtendedTest` *(new)* | 4 | Food never spawns inside snake (40 placements), speed progression & min tick floor, pause/resume/restart, 200-step randomized boundary invariant |
| `com.pixel.games.tictactoe.TicTacToeTest` | 6 | Move validation, horizontal/vertical/diagonal/draw, PvP turn switch, Easy/Medium/Hard AI |
| `com.pixel.games.tictactoe.TicTacToeExtendedTest` *(new)* | 3 | All 8 winning lines for X & O, post-completion move rejection & reset, Hard AI never loses across 20 randomized games |
| `com.pixel.games.spaceinvaders.SpaceInvadersEngineTest` | 8 | Player boundaries, projectile cooldown, formation bounce/drop, collisions, invulnerability/lives, wave difficulty, boss fight, pause/resume/restart |
| `com.pixel.games.spaceinvaders.SpaceInvadersExtendedTest` *(new)* | 3 | Large delta-time (`5.0s`) stability & projectile cleanup, multi-collision resolution in single update, playfield resize clamping |
| `com.pixel.games.pacman.PacManTest` | 6 | BFS solvability of all 3 mazes, buffered turning & wall collision, pellets & power mode, Blinky/Pinky/Inky/Clyde targets, frightened eating & life loss, pause/restart |
| `com.pixel.games.pacman.PacManExtendedTest` *(new)* | 3 | Power-mode expiration, consecutive ghost-eating score multipliers (`200->400->800->1600`), 0-lives game over |
| `com.pixel.games.connectfour.ConnectFourTest` | 4 | Gravity & full column rejection, horizontal/vertical/diagonal wins, PvP turn switch, Easy/Medium/Hard AI |
| `com.pixel.games.connectfour.ConnectFourExtendedTest` *(new)* | 4 | Anti-diagonal win & out-of-bounds columns, full 7x6 draw detection, Hard AI immediate win & block, engine reset |
| `com.pixel.games.tetris.TetrisEngineTest` | 5 | 10x20 board & 7-bag, movement/rotation/wall bounds, line clearing & scoring, ghost/hold/hard-drop/restart, top-out |
| `com.pixel.games.tetris.TetrisExtendedTest` *(new)* | 4 | 7-bag invariant over 100 bags (700 pieces), 4-line Tetris clear & row shift, progressive scoring, soft drop |

---

## 3. Integration, Persistence & Catalog Suites

| Test Class | Tests | Focus Areas |
|---|---:|---|
| `com.pixel.PixelApplicationTests` | 1 | Spring Boot non-web context startup |
| `com.pixel.config.DatabaseConfigTest` | 1 | SQLite datasource path configuration |
| `com.pixel.games.GameCatalogTest` | 3 | Catalog entries, availability status, 6 active games |
| `com.pixel.games.Phase3IntegrationTest` | 3 | Snake & Tic-Tac-Toe engine integration |
| `com.pixel.games.Phase4IntegrationTest` | 3 | Space Invaders engine integration |
| `com.pixel.games.Phase5IntegrationTest` | 3 | Connect Four & Tetris engine integration |
| `com.pixel.games.Phase6PersistenceIntegrationTest` | 5 | Profiles, scores/stats isolation, achievements, leaderboards, settings & `GameSaveService` |
| `com.pixel.games.Phase8ComprehensiveTest` | 1 | End-to-end persistence & launcher integration |
| `com.pixel.games.roguelikearena.ArenaEngineTest` | 4 | Legacy internal engine unit tests (not registered in `GameRegistry`) |
