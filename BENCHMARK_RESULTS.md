# PIXEL Phase 10 — Benchmark Results

All benchmarks executed deterministically on OpenJDK `21.0.13.1` (`i7-13650HX`, 15 GiB RAM) via `./mvnw clean verify`.

---

## 1. Renderer Benchmarks (`LanternaGameRenderer` on `DefaultVirtualTerminal`)

| Benchmark | Workload | Measured Time | Per-Op / Rate |
|---|---|---:|---:|
| Full-frame composite (`clear` + `ParticleField` + `AsciiSprite` + `drawBox` + `drawText` + `flush`) | 500 frames (`100×32`) | **525.35 ms** | **1.051 ms/frame (951.7 fps)** |
| Dynamic resize (`100×32` → `140×42` → `60×20`) | 2 resizes + `clear`/`flush` | Verified | `getWidth()`/`getHeight()` exact |

---

## 2. Individual Game Engine & AI Benchmarks (Fixed Seeds)

| Game | Workload | Measured Time | Per-Op |
|---|---|---:|---:|
| **Snake** | 10,000 steps (`24×16`, seed `42`) | **1.78 ms** | 0.0002 ms/step |
| **Tic-Tac-Toe** | 50 full Hard AI (Minimax + Alpha-Beta) games | **135.98 ms** | 2.72 ms/game |
| **Space Invaders** | 5,000 `update(0.05)` ticks + projectiles | **13.53 ms** | 0.0027 ms/tick |
| **PAC-MAN** | 5,000 `step()` ticks (4 ghosts + BFS) | **0.87 ms** | 0.0002 ms/step |
| **Connect Four** | 20 Hard AI (depth 5, Alpha-Beta) moves | **66.58 ms** | **3.33 ms/move** |
| **Tetris** | 5,000 `softDrop()` + rotation updates | **1.14 ms** | 0.0002 ms/tick |

---

## 3. GameLoop & Database Benchmarks

| Subsystem | Workload | Measured Time | Per-Op |
|---|---|---:|---:|
| **GameLoop** | Running (`2` updates) → Paused (`150 ms`) → Exit | **0** paused updates; **24.40 ms** stop | Bounded |
| **SQLite Writes** | 50 `ScorePersistenceService.recordGameOutcome` | **897.92 ms** | **17.96 ms/insert** |
| **SQLite Reads** | 50×4 profile/leaderboard/achievement queries | **523.01 ms** | **10.46 ms/batch** |
| **Docker Cold Boot** | `docker run --rm -it pixel:test` to first `PIXEL` | **13.24 s** | **358.2 MiB** RSS |
