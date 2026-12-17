# Changelog

All notable changes to **PIXEL** are documented in this file.

## [0.1.0-beta] - 2026-12-17

### Added
- **Phase 1**: Non-web Spring Boot CLI foundation, Lanterna 3.1.5 terminal UI, themeable neon palette, resize handling, and graceful `Ctrl+C` cleanup.
- **Phase 2**: Core game engine (`ArcadeGame`, `GameManager`, `GameRegistry`, `GameSession`, `GameLoop`, `GameInput`, `GameRenderer`).
- **Phase 3**: Playable **Snake** (dynamic speed, high score) and **Tic-Tac-Toe** (Human vs Human, Human vs Computer with Easy/Medium/Hard Minimax Alpha-Beta Pruning).
- **Phase 4**: Playable **Space Invaders** (delta-time movement, 3 enemy types, formation patterns, wave progression, Boss encounter).
- **Phase 5**: Playable **Connect Four** (Minimax Alpha-Beta AI) and **Tetris** (7-bag randomizer, SRS wall kicks, hold, ghost piece).
- **PAC-MAN & Neon ASCII Upgrade**: Replaced Roguelike Arena with **PAC-MAN** (4 distinct ghost AIs, 3 solvable mazes, power pellets, bonus fruits) and upgraded all 6 games to multi-color printable ASCII sprites with atmospheric particles.
- **Phase 6**: Local SQLite persistence with Flyway migrations, multi-profile management, general/competitive/per-game statistics, 21 achievements, local leaderboards, persisted settings, and versioned Jackson save-state infrastructure.
- **Phase 8**: Production audit (`PHASE_8_AUDIT.md`), `GameLoop` initial-frame rendering fix, graceful DB startup error handling, `pixel` Linux launcher script, `install.sh`, MIT `LICENSE`, and full documentation suite.
