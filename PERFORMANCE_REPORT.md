# PIXEL — Performance Report

## Findings & Verified Optimizations

- **Initial Frame Render (`GameLoop.java`)**: Fixed `REAL_TIME` startup delay so the initial frame renders immediately on the first tick instead of waiting up to `tickIntervalMs` (e.g., `650ms` in Tetris).
- **Controlled Threading**: Each active game session uses a single daemon `ScheduledExecutorService` (`pixel-game-loop-<sessionId>`), shut down cleanly in `finally` (`shutdownNow()` + `awaitTermination(500ms)`). No uncontrolled background threads are spawned.
- **Redraw Discipline**:
  - Launcher event loop (`Launcher.java`) uses a `dirty` flag and `50ms` poll sleep, refreshing Lanterna only on input, resize, or animation ticks.
  - `TURN_BASED` games (`TicTacToeGame`, `ConnectFourGame`) only update and render when input occurs.
- **Data Structures**:
  - `Snake` uses `ArrayDeque<Position>` + `HashSet<Position>` for `O(1)` movement and collision checks.
  - `SpaceInvadersEngine` cleans up inactive projectiles, destroyed enemies, and expired explosions each tick.
- **Database Connection Pool**: HikariCP configured with `maximum-pool-size=1` for SQLite to eliminate `SQLITE_BUSY` lock contention.
