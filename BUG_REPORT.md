# PIXEL — Bug & Observation Report

No critical or blocking production defects were exposed during the Phase 8 QA test engineering pass.

---

## Observations Recorded During Testing

| ID | Severity | Area | Observation | Status |
|---|---|---|---|---|
| OBS-01 | Low | `com.pixel.engine.GameManager.shutdownSession` | When `ArcadeGame.shutdown()` throws a `RuntimeException`, the `finally` block transitions `GameSession` to `GameState.SHUTDOWN` as designed, and the exception propagates to the caller. Verified in `CoreEngineReliabilityTest.shouldStillShutdownSessionIfGameShutdownThrows`. | Verified / Documented |
| OBS-02 | Info | `com.pixel.games.roguelikearena` | Legacy `roguelikearena` package remains in source tree without `@Component` registration (excluded from `GameRegistry`, replaced by `PacManGame`). Pulls aggregate JaCoCo percentage down (`41.2%` lines). | Intentional (migration / historical compatibility) |
| OBS-03 | Info | `com.pixel.ui.TerminalManager` | Interactive physical-TTY initialization/shutdown branches require a real PTY and are verified via Docker PTY smoke testing rather than Surefire unit tests. | Verified via Docker PTY |
