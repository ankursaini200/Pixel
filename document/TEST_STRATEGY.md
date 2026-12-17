# PIXEL — Test Strategy

**Application:** PIXEL Terminal Gaming Platform (`com.pixel:pixel:0.1.0`)  
**Java / Build:** Java 21, Spring Boot 3.5.6 (non-web), Maven Wrapper (`./mvnw`), JUnit 5, AssertJ, Mockito, JaCoCo 0.8.12  

---

## 1. Objectives & Scope

1. Verify the shared core game engine (`ArcadeGame`, `GameManager`, `GameRegistry`, `GameLoop`, `GameSession`, `GameState`, `GameInput`) independently of Lanterna and physical terminals.
2. Verify all six active games (**Snake**, **Tic-Tac-Toe**, **Space Invaders**, **PAC-MAN**, **Connect Four**, **Tetris**) across gameplay rules, edge cases, AI algorithms, and deterministic randomized playthroughs.
3. Verify offline-first SQLite persistence, Flyway migrations (`V1`, `V2`), player profile isolation, statistics, achievements, leaderboards, settings, and game saves without modifying `~/.pixel/pixel.db`.
4. Verify ASCII rendering invariants (printable ASCII only, per-character color support, virtual terminal resizing) and bounded engine step latency / thread cleanup.
5. Verify Maven packaging, Docker containerization (`Dockerfile`, `docker-compose.yml`), non-root execution (`pixel` UID `10001`), and GitHub Actions CI gating.

**Out of Scope:** External JAR plugin loading (Phase 7 is not implemented). Legacy `roguelikearena` classes are not registered in `GameRegistry` and are not part of the active 6-game catalog.

---

## 2. Test Pyramid & Environments

| Layer | Mechanism | Isolation |
|---|---|---|
| Unit & Property Tests | JUnit 5 + deterministic `java.util.Random` seeds | Pure JVM, zero terminal/DB I/O |
| UI & Terminal Tests | Lanterna `DefaultVirtualTerminal` + `TerminalScreen` + Mockito `GameRenderer` | Headless virtual terminal |
| Persistence Integration | `@SpringBootTest` + `@ActiveProfiles("test")` (`application-test.properties` + `@TempDir`) | Isolated SQLite DB per test context |
| Container & Packaging | `docker compose config -q`, `docker build -t pixel:test .`, Python `pty` interactive check | Ephemeral container + temporary volume |

---

## 3. Determinism & Safety Rules

- Every randomized game test uses a fixed `Random(seed)` so failures are 100% reproducible.
- Persistence tests never write to `~/.pixel/pixel.db`.
- No existing tests or assertions were weakened or skipped.
