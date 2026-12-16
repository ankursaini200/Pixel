# PIXEL

> *Games live beyond the GUI.*

**PIXEL** is a modular terminal gaming platform built with **Java 21**, **Spring Boot**, **Maven**, and **Lanterna**.

This repository currently implements **Phase 1 (Project Foundation & Terminal UI)** and **Phase 2 (Core Game Engine)**.

## Architecture Overview

- **Standalone Non-Web CLI**: Spring Boot (`spring.main.web-application-type=none`) provides dependency injection and lifecycle wiring without an embedded web server.
- **Core Game Engine (`com.pixel.engine`)**:
  - `ArcadeGame`: Common contract for all games (`initialize`, `update`, `render`, `handleInput`, `pause`, `resume`, `shutdown`).
  - `GameRegistry`: Spring-managed registry that auto-discovers `ArcadeGame` beans, validates metadata, and prevents duplicate IDs.
  - `GameManager`: Orchestrates session creation, lifecycle transitions, input routing, and cleanup.
  - `GameSession`: Tracks session metadata, mode, and validated `GameState` transitions.
  - `GameLoop`: Single-threaded `ScheduledExecutorService` loop supporting both `REAL_TIME` and `TURN_BASED` games.
  - `GameInput` & `GameRenderer`: Terminal-agnostic input and rendering abstractions so games never depend on Lanterna directly.
- **Lanterna Adapters (`com.pixel.ui`)**:
  - `LanternaGameRenderer` & `LanternaInputTranslator` bridge `GameRenderer` / `GameInput` to Lanterna's `Screen` and `KeyStroke`.
- **Diagnostic Testbed (`TestLifecycleGame`)**:
  - Temporary Phase 2 playable game (`engine-test` / *Engine Testbed*) to verify mode selection, real-time ticks, input handling, pause/resume, restart, and returning to the launcher.

## Game Lifecycle

```text
CREATED ──▶ INITIALIZED ──▶ RUNNING ◀──▶ PAUSED
                               │            │
                               ▼            ▼
                            FINISHED ──▶ SHUTDOWN
                               │
                               └──▶ (restart) ──▶ INITIALIZED
```

## Build & Run

Run all unit & integration tests:
```bash
./mvnw clean test
```

Package executable JAR:
```bash
./mvnw clean package
```

Run PIXEL from the project root in an interactive Linux terminal:
```bash
java -jar target/pixel-0.1.0.jar
```

Or via Maven Wrapper:
```bash
./mvnw spring-boot:run
```

## Controls

| Context | Key | Action |
| --- | --- | --- |
| Launcher | `↑` / `↓` / `←` / `→` | Navigate menu, games, or settings |
| Launcher | `Enter` / `Space` | Select item / launch game / toggle setting |
| Launcher | `Esc` / `Tab` | Return / switch focus |
| Launcher | `1` – `6` | Jump directly to a section |
| Launcher | `q` or `Ctrl+C` | Exit PIXEL safely |
| In-Game | `Arrows` / `WASD` | Game movement |
| In-Game | `P` | Pause / Resume |
| In-Game | `R` | Restart (when paused or finished) |
| In-Game | `Esc` / `Q` | Exit game and return to launcher |
