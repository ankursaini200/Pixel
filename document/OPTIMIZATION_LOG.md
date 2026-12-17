# PIXEL Phase 10 — Optimization Log

---

## 1. Verified Optimizations in Place

| ID | Subsystem / File | Problem & Root Cause | Modification | Measured Impact | Trade-Offs |
|---|---|---|---|---|---|
| OPT-01 | `LanternaGameRenderer.java` | Per-character `screen.newTextGraphics()`, `new TextColor.RGB(...)`, and `screen.getTerminalSize()` calls caused high allocation churn in `ParticleField` / `AsciiSprite` frames. | Cached `EnumMap<GameColor, TextColor>`, `defaultBackground`, per-frame `frameGraphics`, `cachedWidth`/`cachedHeight` (refreshed on `clear()`, cleared on `flush()`), and static `ASCII_CHAR_STRINGS[128]`. | **500 full frames in 525.35 ms** (**1.051 ms/frame**, **951.7 fps**); zero `TextColor.RGB` or `TextGraphics` samples in JFR top allocations. | `cachedWidth`/`cachedHeight` refresh on `clear()` (not mid-frame), which matches PIXEL's frame lifecycle. |
| OPT-02 | `GameLoop.java` | Duplicated `inputTriggeredUpdate \|\| turnBasedNeedsRender` render-trigger logic across 3 branches in `tick()`. | Unified into a single `shouldRender` dispatch block. | Cleaner control flow; `com.pixel.engine` branch coverage increased to **73.4%**; **0** updates while paused; **24.40 ms** shutdown. | None. |
| OPT-03 | `Phase10PerformanceAndStabilityTest.java` | Fixed `Thread.sleep(200)` in `measureGameLoopTimingAndPausedCpuIsolation` was sensitive to `TestLifecycleGame`'s 80 ms tick interval. | Replaced fixed running sleep with deterministic `CountDownLatch(2)` synchronization. | Zero timing flakiness across repeated runs. | None. |

---

## 2. Investigated & Intentionally Not Changed

- **`TicTacToeBoard.getAvailableMoves()` (`Move` / `ArrayList` in JFR):** 50 full Hard AI games already complete in **135.98 ms** (`2.72 ms/game`). Introducing an object pool would add complexity with negligible user-visible benefit.
- **SQLite Transactional Writes (`17.96 ms/insert`):** Driven by durable SQLite commit fsync at game-over (occurs once per completed game, not per frame). Preserving default ACID durability is safer than relaxing `synchronous` pragmas.
- **Spring Boot / Hibernate Cold Boot (`13.24 s` in Docker):** Standard for Spring Data JPA + Hibernate + Flyway on first launch; occurs once at process startup and does not affect in-game responsiveness.
