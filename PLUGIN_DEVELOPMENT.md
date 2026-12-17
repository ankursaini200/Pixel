# PIXEL Plugin & Game Extension Guide

> **Note:** In `v0.1.0`, PIXEL supports **internal Spring-managed `ArcadeGame` modules** via `GameRegistry`. External JAR plugin loading (Phase 7) is planned for a future release and is not yet active in this build.

## 1. Implementing a Game (`ArcadeGame`)

Every game in PIXEL implements `com.pixel.engine.ArcadeGame`:

- `getId()`, `getName()`, `getCategory()`, `getDescription()`
- `getSupportedModes()` (`SINGLE_PLAYER`, `HUMAN_VS_HUMAN`, `HUMAN_VS_COMPUTER`)
- `getLoopMode()` (`REAL_TIME` or `TURN_BASED`) and `getTickIntervalMs()`
- `initialize(GameContext)`, `update()`, `render(GameRenderer)`, `handleInput(GameInput)`
- `pause()`, `resume()`, `shutdown()`

Games must never import `com.googlecode.lanterna.*` or Spring Data repositories directly. Emit results via `context.reportResult(new GameOutcomeReport(...))`.

## 2. Registering a Built-In Game

Annotate your `ArcadeGame` implementation with `@Component`. `GameRegistry` automatically discovers all `ArcadeGame` beans at startup, validates metadata, and prevents duplicate IDs.

## 3. Planned External Plugin Security Model (Phase 7)

When external JAR plugin loading is introduced:

- **ClassLoader Isolation Is Not a Sandbox**: A plugin executing inside the PIXEL JVM can access process-level resources.
- **Explicit User Trust**: Newly discovered plugins must never execute automatically; the user must explicitly trust and enable a plugin before it is loaded.
- **Least Privilege**: Plugins will only receive `GameContext` (`GameRenderer`, `GameInput`, `reportResult`) and will never receive unrestricted access to JPA repositories or internal services.
