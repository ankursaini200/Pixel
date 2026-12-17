# PIXEL — Docker Audit

## Verified Checks

| Check | Status | Evidence |
| --- | --- | --- |
| `docker compose config -q` | **PASS** | Exited `0` |
| `docker build -t pixel:audit .` | **PASS** | Built cleanly; 85/85 tests passed in builder stage |
| Non-root user (`id`) | **PASS** | `uid=10001(pixel) gid=10001(pixel) groups=10001(pixel)` |
| No Maven in runtime image | **PASS** | Multi-stage `eclipse-temurin:21-jre-jammy` copies only `/app/pixel.jar` |
| No exposed ports / web server | **PASS** | No `EXPOSE` in `Dockerfile`, no `ports` in `docker-compose.yml` |
| Interactive PTY, colors & keyboard input | **PASS** | Container 1 (`pixel_audit_vol:/data`) under `90x28` PTY: `RUN1_RC: 0`, `HAS_ANSI: True`, `HAS_PIXEL: True` |
| SQLite persistence across container restarts | **PASS** | Created profile `DockerHero` via `3` -> `n` -> `DockerHero\r` -> `q`; Container 2 (`pixel_audit_vol:/data`) verified `RUN2_RC: 0`, `PERSISTED_DOCKERHERO: True` |
