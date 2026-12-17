# PIXEL Docker Guide

PIXEL runs as an interactive terminal container without requiring Java or Maven on the host.

## Prerequisites

- Docker Engine (`docker`) with a running daemon and user permission to access it
- Docker Compose v2 (`docker compose`) — optional, for building/running from source

---

## Option 1: Install the `pixel` Launcher (Recommended, Published GHCR Image)

```bash
./install.sh
pixel
```

What `./install.sh` does:
1. Checks that `docker` is installed and the Docker daemon is running.
2. Pulls the published beta image `ghcr.io/ankursaini200/pixel:0.1.0-beta` (if the pull fails or you are offline, it warns you and falls back to building from the local repository).
3. Creates the persistent named Docker volume `pixel_data` (if not already present).
4. Installs `~/.local/bin/pixel` (no `sudo` required), forwarding CLI arguments, `TERM`, `COLORTERM`, `-it`, and `-v pixel_data:/data`.

### When to Use `pixel` vs `docker compose run --rm pixel`

| Command | Image Used | Best For |
| --- | --- | --- |
| `pixel` (via `./install.sh`) | `ghcr.io/ankursaini200/pixel:0.1.0-beta` | Everyday play from any directory using the published GHCR beta |
| `docker compose run --rm pixel` | `pixel:0.1.0` (built from local `Dockerfile`) | Developers testing local source changes inside the cloned repository |

---

## Option 2: Pull & Run the Published GHCR Image Directly

```bash
docker pull ghcr.io/ankursaini200/pixel:0.1.0-beta
docker run --rm -it \
  -v pixel_data:/data \
  -e TERM="${TERM:-xterm-256color}" \
  -e COLORTERM="${COLORTERM:-truecolor}" \
  ghcr.io/ankursaini200/pixel:0.1.0-beta
```

---

## Option 3: Build & Run Locally from Source

```bash
docker build -t pixel:0.1.0-beta .
docker run --rm -it \
  -v pixel_data:/data \
  -e TERM="${TERM:-xterm-256color}" \
  -e COLORTERM="${COLORTERM:-truecolor}" \
  pixel:0.1.0-beta
```

Or with Docker Compose (`docker-compose.yml` builds and tags `pixel:0.1.0` locally):

```bash
docker compose run --rm pixel
```

---

## Environment Variables

| Variable | Default | Description |
| --- | --- | --- |
| `PIXEL_DATA_DIR` | `/data` (Docker) / `~/.pixel` (native) | Directory storing `pixel.db` |
| `PIXEL_LOG_LEVEL` | `WARN` | Root Spring/Hibernate log level |
| `PIXEL_ANIMATIONS_ENABLED` | `true` | Initial UI animation toggle |
| `PIXEL_THEME` | `Neon Arcade` | `Neon Arcade`, `Cyber Cyan`, or `Matrix Phosphor` |
| `TERM` | `xterm-256color` | Terminal capability identifier |
| `COLORTERM` | `truecolor` | Enables 24-bit RGB neon colors |

---

## Updating PIXEL Without Losing Data

Your SQLite database (`/data/pixel.db`) lives in the named Docker volume `pixel_data`, separate from the container image. To update:

```bash
docker pull ghcr.io/ankursaini200/pixel:0.1.0-beta
```

If you built locally with Compose:

```bash
docker compose build
```

Existing player profiles, scores, achievements, and settings in `pixel_data` remain intact.

---

## Uninstalling & Removing Data

Uninstall the `~/.local/bin/pixel` launcher **without** deleting your saved SQLite data:

```bash
./install.sh --uninstall
```

Remove Compose containers **without** deleting player data:

```bash
docker compose down
```

Intentionally delete all saved player data and images:

```bash
docker volume rm pixel_data
docker rmi ghcr.io/ankursaini200/pixel:0.1.0-beta
```

---

## Troubleshooting

- **Colors look dull or monochrome**: Ensure `-e COLORTERM=truecolor` and `-e TERM=xterm-256color` are passed.
- **Screen looks clipped**: Resize your terminal window to at least `72x22` (or `90x28` for Tetris/PAC-MAN sidebars).
- **TTY error on launch**: Always run with `-it` (never `-d` detached mode).
