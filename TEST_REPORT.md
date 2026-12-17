# PIXEL — Test Execution Report

**Date:** 2026-12-17  
**Environment:** Arch Linux, OpenJDK 21, Maven Wrapper (`./mvnw`), Docker 29.10.2 / Docker Compose  

---

## 1. Automated Test Execution Summary

| Command | Result | Details |
|---|---|---|
| `./mvnw clean test` | **PASS** (exit 0) | **118** tests run, **0** failures, **0** errors, **0** skipped |
| `./mvnw verify` | **PASS** (exit 0) | **118** tests run, **0** failures, **0** errors, **0** skipped + JaCoCo report generated |
| `./mvnw package -DskipTests` | **PASS** (exit 0) | Built executable Spring Boot JAR `target/pixel-0.1.0.jar` |
| `docker compose config -q` | **PASS** (exit 0) | Validated `docker-compose.yml` |
| `docker build -t pixel:test .` | **PASS** (exit 0) | Multi-stage build ran `./mvnw clean test -B` + packaged JRE 21 image |

---

## 2. Docker Interactive & Security Verification

- **Non-root execution:** Verified `id -u` = `10001`, `id -un` = `pixel`, `/data` owned by `pixel:pixel` (`drwxr-xr-x`).
- **PTY & ANSI output:** Ran `docker run --rm -it -e TERM=xterm-256color -v pixel_qa_test_data:/data pixel:test` via Python `pty`; observed `HAS_ANSI: True` and `HAS_PIXEL: True`.

---

## 3. CI Workflow Verification (`.github/workflows/docker-publish.yml`)

- Runs on Java 21 (`temurin`) and executes `./mvnw clean test -B`.
- `docker/build-push-action@v6` sets `push: ${{ github.event_name == 'push' && startsWith(github.ref, 'refs/tags/v') }}` so PRs and `main` pushes never publish images, and `latest` is tagged only on stable `v*.*.*` tags without `-`.
