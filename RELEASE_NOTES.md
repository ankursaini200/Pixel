# PIXEL v0.1.0-beta Release Notes

> *Games live beyond the GUI.*

Welcome to the first public beta release of **PIXEL**, an offline-first terminal gaming platform built with Java 21, Spring Boot (non-web), Lanterna, and SQLite.

## Highlights

- **Six Built-In Neon ASCII Arcade Games**:
  - **Snake** — Real-time survival with speed progression and high-score tracking.
  - **Tic-Tac-Toe** — Human vs Human and Human vs Computer (Easy, Medium, Hard Minimax + Alpha-Beta Pruning).
  - **Space Invaders** — Wave shooter with 3 enemy types, formation patterns, and a Boss encounter.
  - **PAC-MAN** — Maze chase with 4 distinct ghost AIs (Blinky, Pinky, Inky, Clyde), power pellets, bonus fruits, and 3 solvable mazes.
  - **Connect Four** — 7×6 gravity board with Human vs Human and Minimax Alpha-Beta AI.
  - **Tetris** — 10×20 board with 7-bag randomizer, wall kicks, ghost piece, hold slot, and level progression.
- **Profiles, Stats, Achievements & Leaderboards**: Local multi-profile support persisted in SQLite (`~/.pixel/pixel.db` or `/data/pixel.db` in Docker) with Flyway migrations.
- **Docker Support**: Multi-stage JRE 21 image running as non-root `pixel` (`UID 10001`) with interactive PTY and volume persistence.

## Known Limitations

See [KNOWN_ISSUES.md](KNOWN_ISSUES.md) for current beta limitations (external JAR plugins deferred, TTY required, sound toggle placeholder).
