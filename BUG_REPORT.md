# PIXEL — Bug Report

## Fixed Bugs (Verified)

| ID | Severity | Component | Description | Fix Applied |
| --- | --- | --- | --- | --- |
| **BUG-01** | CRITICAL | `.github/workflows/docker-publish.yml` | GitHub Actions runs `49996235285` and `49996968792` failed at workflow parse time (`0` jobs started) because `secrets.DOCKERHUB_USERNAME` / `secrets.DOCKERHUB_TOKEN` were referenced inside a step-level `if:` expression. | Replaced `secrets.*` in `if:` with `vars.DOCKERHUB_ENABLED == 'true'` and added `push: branches: [main]`. |
| **BUG-02** | HIGH | `AchievementService.java` | Seeded & displayed 3 unachievable `roguelike-arena` achievements after Roguelike Arena was replaced by PAC-MAN. | Removed `RA_*` from `registerBuiltInDefinitions()` and filtered `getPlayerAchievements()` to active definitions. |
| **BUG-03** | MEDIUM | `README.md`, `USER_GUIDE.md`, `CHANGELOG.md` | Obsolete references to Roguelike Arena instead of PAC-MAN. | Replaced with PAC-MAN documentation and controls. |
| **BUG-04** | HIGH | `TicTacToeGame.java`, `ConnectFourGame.java` | `shutdown()` did not report `Outcome.INTERRUPTED` when exiting mid-match. | Added `!resultReported` check in `shutdown()`. |
| **BUG-05** | MEDIUM | `GameLoop.java` | `REAL_TIME` games waited up to `tickIntervalMs` before rendering the first frame. | Rendered initial frame on the first tick via `turnBasedNeedsRender`; added regression test in `GameManagerTest`. |
| **BUG-06** | MEDIUM | `MazeLayouts.java` | `LEVEL_3` row 5 had boxed-in pellets failing `Maze.isSolvable()`. | Opened row 5 corridor; all 3 mazes pass BFS solvability. |

## Open / Known Issues

- **External Plugin System (Phase 7)**: Not implemented in this repository (`GameRegistry` supports internal Spring `@Component` games only).
