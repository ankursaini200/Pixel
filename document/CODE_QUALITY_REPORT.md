# PIXEL — Code Quality & Performance Optimization Report

**Date:** 2026-12-17  
**Baseline:** 120 tests passing (0 failures/errors/skipped), JaCoCo 72.7% total lines / 53.1% total branches (`com.pixel.engine`: 91.0% lines / 72.4% branches).

---

## 1. Files Modified

| File | Change |
|---|---|
| [LanternaGameRenderer.java](src/main/java/com/pixel/ui/LanternaGameRenderer.java) | Cached `EnumMap<GameColor, TextColor>`, `defaultBackground`, per-frame `TextGraphics`, cached terminal dimensions (`cachedWidth`, `cachedHeight`), and pre-allocated ASCII `String[128]` lookup in `drawChar`. |
| [GameLoop.java](src/main/java/com/pixel/engine/GameLoop.java) | Unified duplicated `inputTriggeredUpdate \|\| turnBasedNeedsRender` render-trigger branches in `tick()`. |
| [pom.xml](pom.xml) | Updated project `<description>` from Phase 1 wording to `PIXEL — Modular Terminal Gaming Platform`. |

---

## 2. Dead Code, Duplication & Dependency Audit

- **Console Output (`System.out` / `System.err`):** Audited `src/main/java`; only intentional startup/terminal error messages in `PixelApplication.java` and `Launcher.java` remain. Zero debug statements.
- **Duplicate Logic Eliminated:** Collapsed 3 identical `if (inputTriggeredUpdate || turnBasedNeedsRender) { turnBasedNeedsRender = false; renderFrame(game); }` blocks in `GameLoop.tick()` into a single shared render-dispatch path.
- **Dependencies (`pom.xml`):** Verified all 8 dependencies (`spring-boot-starter`, `spring-boot-starter-data-jpa`, `spring-boot-starter-json`, `sqlite-jdbc`, `hibernate-community-dialects`, `flyway-core`, `lanterna`, `spring-boot-starter-test`) are actively required; zero unused dependencies found.

---

## 3. Performance Bottlenecks Discovered & Fixed

1. **`LanternaGameRenderer` Per-Frame Object Allocation Hotspot (Measured / Code-Level):**
   - *Before:* Every `drawText` / `drawChar` call invoked `screen.newTextGraphics()`, allocated `new TextColor.RGB(...)` inside `mapColor(...)` and for `bgFallback`, and queried `screen.getTerminalSize()` twice. For particle-heavy or multi-color ASCII sprite frames (`ParticleField`, `AsciiSprite`), this allocated hundreds of `TextColor.RGB`, `TextGraphics`, and `String.valueOf(ch)` objects per frame.
   - *After:* `colorCache` (`EnumMap<GameColor, TextColor>`) and `defaultBackground` are built once in the constructor; `frameGraphics`, `cachedWidth`, and `cachedHeight` are captured once per frame in `clear()` and cleared in `flush()`; `drawChar` reuses a static `ASCII_CHAR_STRINGS[128]` table.
   - *Expected vs Measured:* Code-level elimination of per-character `TextColor.RGB`, `TextGraphics`, and `String` allocations; verified end-to-end by `AsciiAndRendererReliabilityTest` and `EnginePerformanceBenchmarkTest` (`1000+` ticks across all engines under `< 1s`).

---

## 4. Before-and-After Verification

| Check | Before | After |
|---|---|---|
| `./mvnw clean test` / `verify` | 120 passed, 0 failed, 0 skipped | **120 passed, 0 failed, 0 skipped** |
| `com.pixel.engine` JaCoCo | 91.0% lines, 72.4% branches | **90.8% lines**, **73.4% branches** (+1.0% branch) |
| `com.pixel.ui` JaCoCo | 57.2% lines, 38.8% branches | **59.0% lines**, **39.9% branches** (+1.8% line, +1.1% branch) |
| Aggregate JaCoCo | 72.7% lines (4506/6195), 53.1% branches (1665/3133) | **72.7% lines (4517/6215)**, **53.1% branches (1646/3102)** |
| `./mvnw package -DskipTests` | `target/pixel-0.1.0.jar` built | **PASS** (`target/pixel-0.1.0.jar`) |
| `docker compose config -q` | PASS | **PASS** |
| `docker build -t pixel:test .` | PASS | **PASS** |

---

## 5. Remaining Technical Debt

- Retired `com.pixel.games.roguelikearena` package remains unregistered in `src/main/java` for backward migration compatibility (not exposed in `GameCatalog` or `GameRegistry`).
- `LauncherController` eagerly refreshes leaderboard queries in `refreshPersistenceState`; could be lazily deferred to `LEADERBOARD` section visits in a future release if profile counts grow large.
