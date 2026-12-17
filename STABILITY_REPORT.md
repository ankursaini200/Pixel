# PIXEL Phase 10 — Stability & Stress Test Report

Executed via [Phase10PerformanceAndStabilityTest.java](src/test/java/com/pixel/performance/Phase10PerformanceAndStabilityTest.java) and [Phase10DatabasePerformanceTest.java](src/test/java/com/pixel/performance/Phase10DatabasePerformanceTest.java).

---

## 1. Stress Test Results

| Scenario | Scope | Measured Result | Pass Criteria |
|---|---|---|---|
| **30-Minute Continuous Gameplay Simulation** | 36,000 ticks (9,000 each: Snake, Space Invaders, PAC-MAN, Tetris) | **12.79 ms** | Zero exceptions, clean auto-reset |
| **100 Consecutive Launch / Pause / Shutdown Cycles** | 100 `GameManager.runInteractiveSession` cycles (`P`, `P`, `ESCAPE`) | **16.77 ms** (`0.17 ms/cycle`) | All 100 shut down cleanly |
| **Memory Leak Check** | Heap delta (`totalMemory - freeMemory`) before/after `System.gc()` | **0 KB** delta | `< 64 MB` growth |
| **Thread Leak Check** | `Thread.activeCount()` before/after 100 sessions | **4 → 4** threads | Zero leaked `GameLoop` threads |
| **Paused CPU Isolation** | `150 ms` paused window in active `GameLoop` | **0** `update()` calls | Zero gameplay CPU while paused |
| **Terminal Resize During Session** | `100×32` → `140×42` → `60×20` | Exact dimension refresh on `clear()` | Zero `IndexOutOfBounds` |
| **Repeated DB Reads/Writes & Profile Switching** | 50 inserts + 200 queries across 2 profiles | **897.92 ms** W / **523.01 ms** R | Zero SQLite lock errors |
| **Test Suite & JaCoCo** | `./mvnw clean verify` | **125** passed, **0** failed; Engine **91.0%** lines | 100% pass |
