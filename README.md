# PIXEL

> *Games live beyond the GUI.*

**PIXEL** is an offline-first, modular terminal gaming platform built with **Java 21**, **Spring Boot** (non-web CLI), **Lanterna**, **SQLite**, and **Flyway**.

---

## Features

- **Retro Arcade Terminal UI**: Dark theme with `Neon Arcade`, `Cyber Cyan`, and `Matrix Phosphor` palettes, responsive layout, and resize handling.
- **Six Built-In Playable Games**:
  1. **Snake** — Real-time arcade survival with dynamic speed progression.
  2. **Tic-Tac-Toe** — Human vs Human and Human vs Computer (Easy, Medium, Hard Minimax + Alpha-Beta Pruning).
  3. **Space Invaders** — Real-time wave shooter with 3 enemy archetypes, formation patterns, and a multi-pattern Boss fight.
  4. **PAC-MAN** — Classic maze chase with 4 distinct ghost AIs, power pellets, bonus fruits, and solvable multi-level mazes.
  5. **Connect Four** — 7x6 gravity board with Human vs Human and Minimax Alpha-Beta AI.
  6. **Tetris** — 10x20 playfield with 7-bag randomizer, SRS-style wall kicks, ghost piece, hold slot, and level progression.
- **Local Player Profiles**: Create, switch, rename, and delete local profiles with isolated stats and settings.
- **Statistics, Achievements & Leaderboards**: Persisted in `~/.pixel/pixel.db` via SQLite + Flyway + Spring Data JPA.
- **100% Offline-First**: No web server, no REST APIs, no cloud accounts, and no external AI dependencies.

---

## Technology Stack

- **Language & Runtime**: Java 21
- **Application Framework**: Spring Boot 3.5.6 (`spring.main.web-application-type=none`)
- **Terminal UI**: Lanterna 3.1.5
- **Persistence**: SQLite (`sqlite-jdbc`), Spring Data JPA / Hibernate, Flyway, Jackson
- **Testing & Coverage**: JUnit 5, Mockito, AssertJ, JaCoCo
- **Containerization**: Docker (multi-stage `eclipse-temurin:21-jre-jammy`, non-root `UID 10001`), Docker Compose

---

## Testing

```bash
./mvnw clean test
./mvnw verify
```

JaCoCo coverage reports are generated at `target/site/jacoco/index.html`.

---

## Architecture Overview

PIXEL separates terminal rendering (`com.pixel.ui`), shared engine lifecycle (`com.pixel.engine`), individual games (`com.pixel.games.*`), launcher navigation (`com.pixel.launcher`), and SQLite persistence (`com.pixel.persistence`). See [ARCHITECTURE.md](ARCHITECTURE.md) for the full design.

---

## Requirements

- **Java 21+** (e.g. Arch Linux: `sudo pacman -S jdk21-openjdk`)
- Linux terminal with UTF-8 support (minimum recommended size: `72x22`)

---

## Installation & Running

### Build from Source

```bash
./mvnw clean test
./mvnw clean package
```

### Run Using the Linux Launcher

```bash
./pixel
```

### Install Locally via Docker (`~/.local/bin/pixel`, No Host Java Required)

```bash
./install.sh
pixel
```

To uninstall:

```bash
./install.sh --uninstall
```

### Run with Docker

```bash
docker build -t pixel:0.1.0 .
docker run --rm -it -v pixel_data:/data -e TERM="${TERM:-xterm-256color}" -e COLORTERM="${COLORTERM:-truecolor}" pixel:0.1.0
```

Or with Docker Compose:

```bash
docker compose run --rm pixel
```

See [DOCKER.md](DOCKER.md) for volume management, environment variables, and troubleshooting.

### Run Directly via JAR or Maven

```bash
java -jar target/pixel-0.1.0.jar
# or
./mvnw spring-boot:run
```

---

## Controls

| Context | Key | Action |
| --- | --- | --- |
| **Launcher** | `↑` / `↓` / `←` / `→` | Navigate menu, games, or filters |
| **Launcher** | `Enter` / `Space` | Select item, launch game, or toggle setting |
| **Launcher** | `Tab` / `Esc` | Switch focus / Return |
| **Launcher** | `1`–`8` | Jump directly to a section |
| **Launcher** | `q` or `Ctrl+C` | Exit PIXEL safely |
| **Profiles** | `N` / `R` / `D` | New / Rename / Delete profile |
| **In-Game** | `Arrows` / `WASD` | Movement / Cursor |
| **In-Game** | `P` / `R` / `Esc` | Pause / Restart / Exit to launcher |

---

## Configuration & User Data

- **Database**: `~/.pixel/pixel.db` (auto-created and migrated via Flyway on first launch).
- **Backup**: `cp ~/.pixel/pixel.db ~/.pixel/pixel.db.bak`

---

## Known Limitations

- **External JAR Plugins**: Dynamic third-party JAR plugin loading is planned for a future release and is not enabled in `v0.1.0-beta`.
- **Interactive TTY**: Requires a real UTF-8 terminal (or Docker `-it` allocation); non-interactive piped shells cannot render the Lanterna UI.
- **Audio**: Sound toggle persists in settings, but terminal audio playback is not implemented.

---

## Reporting Bugs & Contributing

- Open an issue on [GitHub Issues](https://github.com/ankursaini200/Pixel/issues) with your OS, Java/Docker version, terminal emulator, and reproduction steps.
- See [CONTRIBUTING.md](CONTRIBUTING.md) before submitting pull requests.

---

## Documentation

- [User Guide](USER_GUIDE.md)
- [Architecture](ARCHITECTURE.md)
- [Plugin Development (Design & Roadmap)](PLUGIN_DEVELOPMENT.md)
- [Contributing](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

---

## License

Released under the [MIT License](LICENSE).
