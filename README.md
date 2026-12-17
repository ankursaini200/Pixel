<p align="center">
  <img src="docs/images/pixel-icon.png?v=2" alt="PIXEL Icon" width="160" />
</p>

<h1 align="center">PIXEL</h1>

<p align="center"><em>Games live beyond the GUI.</em></p>

**PIXEL** is an offline-first, modular terminal gaming platform built with **Java 21**, **Spring Boot** (non-web CLI), **Lanterna**, **SQLite**, and **Flyway**.

---

## Screenshots

### Main Launcher
![PIXEL Launcher](docs/images/launcher.png)

### Built-In Arcade Games

| Snake | Tic-Tac-Toe |
| :---: | :---: |
| ![Snake](docs/images/snake.png) | ![Tic-Tac-Toe](docs/images/tictactoe.png) |

| Space Invaders | PAC-MAN |
| :---: | :---: |
| ![Space Invaders](docs/images/space-invaders.png) | ![PAC-MAN](docs/images/pacman.png) |

| Connect Four | Tetris |
| :---: | :---: |
| ![Connect Four](docs/images/connect-four.png) | ![Tetris](docs/images/tetris.png) |

---

## Features

- **Neon ASCII Terminal UI**: Dark background with `Neon Arcade`, `Cyber Cyan`, and `Matrix Phosphor` palettes, multi-color printable ASCII sprites, particle effects, and dynamic terminal resize support.
- **Six Built-In Playable Games**:
  1. **Snake** — Real-time arcade survival with dynamic speed progression and high-score tracking.
  2. **Tic-Tac-Toe** — Human vs Human and Human vs Computer (Easy, Medium, Hard Minimax + Alpha-Beta Pruning).
  3. **Space Invaders** — Real-time wave shooter with 3 enemy archetypes, formation patterns, and a multi-pattern Boss fight.
  4. **PAC-MAN** — Classic maze chase with 4 distinct ghost AIs (Blinky, Pinky, Inky, Clyde), power pellets, bonus fruits, and 3 solvable mazes.
  5. **Connect Four** — 7×6 gravity board with Human vs Human and Minimax Alpha-Beta AI.
  6. **Tetris** — 10×20 playfield with 7-bag randomizer, wall kicks, ghost piece, hold slot, and level progression.
- **Local Player Profiles**: Create, switch, rename, and delete local profiles with isolated stats, match history, and settings.
- **Statistics, Achievements & Leaderboards**: Persisted locally in `~/.pixel/pixel.db` (or `/data/pixel.db` in Docker) via SQLite + Flyway + Spring Data JPA.
- **100% Offline-First**: No web server, no REST APIs, no cloud accounts, and no external AI dependencies.

---

## Technology Stack

- **Language & Runtime**: Java 21
- **Application Framework**: Spring Boot 3.5.6 (`spring.main.web-application-type=none`)
- **Terminal UI**: Lanterna 3.1.5
- **Persistence & Migrations**: SQLite (`sqlite-jdbc` 3.49.1.0), Spring Data JPA / Hibernate, Flyway, Jackson
- **Testing & Coverage**: JUnit 5, Mockito, AssertJ, JaCoCo 0.8.12
- **Containerization**: Docker (multi-stage `eclipse-temurin:21-jre-jammy`, non-root `UID 10001`), Docker Compose

---

## Requirements

- **Docker option**: Docker + Docker Compose (no host Java installation required)
- **Native option**: **Java 21+** (e.g. Arch Linux: `sudo pacman -S jdk21-openjdk`) and a Linux terminal with UTF-8 support (recommended minimum size: `72×22`)

---

## Installation & Running

### Option 1: Install Locally via Docker (`~/.local/bin/pixel`, No Host Java Required)

```bash
./install.sh
pixel
```

To uninstall:

```bash
./install.sh --uninstall
```

### Option 2: Run Directly with Docker or Docker Compose

Run the published GHCR beta image directly:

```bash
docker pull ghcr.io/ankursaini200/pixel:0.1.0-beta
docker run --rm -it \
  -v pixel_data:/data \
  -e TERM="${TERM:-xterm-256color}" \
  -e COLORTERM="${COLORTERM:-truecolor}" \
  ghcr.io/ankursaini200/pixel:0.1.0-beta
```

Or build and run locally with Docker Compose:

```bash
docker compose run --rm pixel
```

See [DOCKER.md](DOCKER.md) for volume management, environment variables, and TTY/color troubleshooting.

### Option 3: Build & Run Natively from Source (Java 21)

```bash
./mvnw clean test
./mvnw clean package
./pixel
```

Or run directly via JAR or Maven:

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
| **In-Game** | `Space` / `Enter` | Fire / Drop / Hard Drop / Select |
| **In-Game** | `P` / `R` / `Esc` | Pause / Restart / Exit to launcher |

---

## Testing & Coverage

Run the full automated test suite and generate JaCoCo coverage reports:

```bash
./mvnw clean test
./mvnw verify
```

JaCoCo HTML reports are written to `target/site/jacoco/index.html`.

---

## Configuration & User Data

- **Database**: `~/.pixel/pixel.db` (auto-created and migrated via Flyway on first launch; `/data/pixel.db` in Docker).
- **Backup**: `cp ~/.pixel/pixel.db ~/.pixel/pixel.db.bak`

---

## Architecture Overview

PIXEL separates terminal rendering (`com.pixel.ui`), shared engine lifecycle (`com.pixel.engine`), individual games (`com.pixel.games.*`), launcher navigation (`com.pixel.launcher`), and SQLite persistence (`com.pixel.persistence`). See [ARCHITECTURE.md](ARCHITECTURE.md) for the full architectural overview.

---

## Known Limitations

- **External JAR Plugins**: Dynamic third-party JAR plugin loading is planned for a future release and is not enabled in `v0.1.0-beta`.
- **Interactive TTY**: Requires a real UTF-8 terminal (or Docker `-it` allocation); non-interactive piped shells cannot render the Lanterna UI.
- **Audio**: Sound toggle persists in settings, but terminal audio playback is not implemented.

---

## Documentation

- [User Guide](USER_GUIDE.md)
- [Architecture](ARCHITECTURE.md)
- [Docker Guide](DOCKER.md)
- [Plugin Development (Design & Roadmap)](PLUGIN_DEVELOPMENT.md)
- [Known Issues](KNOWN_ISSUES.md)

---

## Reporting Bugs & Contributing

- Open an issue on [GitHub Issues](https://github.com/ankursaini200/Pixel/issues) with your OS, Java/Docker version, terminal emulator, and reproduction steps.
- See [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before submitting pull requests.
- Report security vulnerabilities via [SECURITY.md](SECURITY.md).

---

## License

Released under the [MIT License](LICENSE).
