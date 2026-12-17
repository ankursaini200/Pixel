# PIXEL v0.1.0-beta — Known Issues

1. **External JAR Plugin Loading Not Implemented**: Phase 7 dynamic plugin discovery/loading is deferred to a post-beta release. Only the 6 built-in games are playable.
2. **Interactive TTY Required**: Lanterna requires an interactive UTF-8 terminal (or `docker run -it`). Running in non-interactive piped shells exits or fails terminal initialization.
3. **Terminal Sound Toggle**: The sound toggle in `SETTINGS` persists to SQLite, but terminal audio playback is not implemented in `v0.1.0-beta`.
4. **Legacy `roguelikearena` Package**: Unregistered `com.pixel.games.roguelikearena` classes remain in `src/main/java` for historical migration compatibility (excluded from `GameRegistry` and `GameCatalog`).
5. **Local SQLite Permissions**: `~/.pixel/pixel.db` uses default OS umask; on shared systems, `chmod 700 ~/.pixel` is recommended.
