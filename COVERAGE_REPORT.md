# PIXEL — JaCoCo Coverage Report

**Tool:** `jacoco-maven-plugin` `0.8.12` (executed via `./mvnw verify`)  
**Analyzed Bundle:** `PIXEL` (`150` classes)  
**Baseline vs Final:**
- **Baseline (85 tests):** `4337 / 6195` lines (**70.0%**), `1518 / 3133` branches (**48.5%**)
- **Final (118 tests):** `4457 / 6195` lines (**71.9%**), `1626 / 3133` branches (**51.9%**)

---

## Package-Level Coverage (Final)

| Package | Line Coverage | Branch Coverage | Notes |
|---|---:|---:|---|
| `com.pixel.ui.components` | 148 / 161 (**91.9%**) | 54 / 86 (62.8%) | Header, Footer, MenuComponent, GameCard |
| `com.pixel.engine` | 329 / 366 (**89.9%**) | 135 / 192 (**70.3%**) | +5.2% lines, +10.9% branches from `CoreEngineReliabilityTest` |
| `com.pixel.games.tetris` | 390 / 457 (**85.3%**) | 124 / 211 (58.8%) | +3.9% lines, +5.7% branches |
| `com.pixel.config` | 26 / 31 (**83.9%**) | 8 / 16 (50.0%) | Database & Terminal configuration |
| `com.pixel.persistence.service` | 304 / 364 (**83.5%**) | 72 / 124 (58.1%) | Profiles, Scores, Achievements, Leaderboards, Saves |
| `com.pixel.games.snake` | 242 / 296 (**81.8%**) | 93 / 167 (55.7%) | +4.8% branches |
| `com.pixel.games.pacman` | 555 / 682 (**81.4%**) | 216 / 350 (**61.7%**) | +4.7% lines, +8.3% branches |
| `com.pixel.games.connectfour` | 369 / 454 (**81.3%**) | 227 / 316 (**71.8%**) | +1.9% branches |
| `com.pixel.games.tictactoe` | 356 / 450 (**79.1%**) | 182 / 269 (67.7%) | +1.5% lines, +2.3% branches |
| `com.pixel.engine.ascii` | 28 / 36 (**77.8%**) | 17 / 28 (60.7%) | `AsciiSprite`, `ParticleField` |
| `com.pixel.games.spaceinvaders` | 562 / 734 (**76.6%**) | 191 / 368 (51.9%) | +5.8% lines, +6.5% branches |
| `com.pixel.games` | 89 / 125 (71.2%) | 16 / 40 (40.0%) | `GameCatalog`, `GameEntry`, `GameStatus` |
| `com.pixel.persistence.entity` | 164 / 248 (66.1%) | 3 / 6 (50.0%) | JPA entities |
| `com.pixel.ui` | 366 / 640 (57.2%) | 139 / 358 (38.8%) | `TerminalManager` hardware-TTY branches not invoked headlessly |
| `com.pixel.launcher` | 285 / 548 (52.0%) | 82 / 262 (31.3%) | Interactive sub-menu flows |
| `com.pixel.games.roguelikearena` | 243 / 590 (41.2%) | 67 / 334 (20.1%) | Legacy unregistered package (replaced by PAC-MAN) |
| `com.pixel` | 1 / 13 (7.7%) | 0 / 6 (0.0%) | `PixelApplication.main` CLI entry point |
