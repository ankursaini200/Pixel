# PIXEL Docker Guide

PIXEL can be run as an interactive terminal container without installing Java or Maven on the host.

## Prerequisites

- Docker Engine (`docker`)
- Docker Compose v2 (`docker compose`) — optional

## Quick Install (Docker-Only, No Host Java Required)

```bash
./install.sh
pixel
```

This builds `pixel:0.1.0`, creates the `pixel_data` volume, and installs `~/.local/bin/pixel`.

## Build the Image Manually

```bash
docker build -t pixel:0.1.0 -t pixel:latest .
```

## Run PIXEL Interactively

Always allocate an interactive STDIN and TTY (`-it`) and mount a persistent volume at `/data` so your profiles, scores, achievements, and settings survive container restarts:

```bash
docker run --rm -it \
  -v pixel_data:/data \
  -e TERM="${TERM:-xterm-256color}" \
  -e COLORTERM="${COLORTERM:-truecolor}" \
  pixel:0.1.0
```

Or with Docker Compose:

```bash
docker compose run --rm pixel
```

## Environment Variables

| Variable | Default | Description |
| --- | --- | --- |
| `PIXEL_DATA_DIR` | `/data` (Docker) / `~/.pixel` (native) | Directory storing `pixel.db` |
| `PIXEL_LOG_LEVEL` | `WARN` | Root Spring/Hibernate log level |
| `PIXEL_ANIMATIONS_ENABLED` | `true` | Initial UI animation toggle |
| `PIXEL_THEME` | `Neon Arcade` | `Neon Arcade`, `Cyber Cyan`, or `Matrix Phosphor` |
| `TERM` | `xterm-256color` | Terminal capability identifier |
| `COLORTERM` | `truecolor` | Enables 24-bit RGB neon colors |

## Updating the Image (Preserving Data)

```bash
docker pull ghcr.io/<owner>/pixel:latest
# or rebuild locally:
docker build -t pixel:0.1.0 -t pixel:latest .
```

Your data lives in the named volume `pixel_data` and is preserved across image updates and container removals.

## Removing Containers & Data

Remove stopped containers **without** deleting player data:

```bash
docker compose down
```

Intentionally remove containers **and** delete all player data:

```bash
docker compose down -v
# or
docker volume rm pixel_data
```

## Troubleshooting

- **Colors look dull or monochrome**: Ensure `-e COLORTERM=truecolor` and `-e TERM=xterm-256color` are passed.
- **Screen looks clipped**: Resize your terminal window to at least `72x22` (or `90x28` for Tetris/PAC-MAN sidebars).
- **TTY error on launch**: Always run with `-it` (never `-d` detached mode).
