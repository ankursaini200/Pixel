# PIXEL v0.1.0-beta — Final Release Readiness Report

**Repository:** `https://github.com/ankursaini200/Pixel`  
**Target Tag:** `v0.1.0-beta`  
**Recommendation:** **READY WITH KNOWN LIMITATIONS**

---

## 1. Executive Decision

**Status: READY WITH KNOWN LIMITATIONS**

PIXEL passes all 120 automated tests with zero failures/skips, meets core engine coverage (`91.0%` lines, `72.4%` branches), packages cleanly into an offline-first non-web Spring Boot executable JAR, and runs inside a non-root (`UID 10001`) Docker container with verified interactive PTY, ANSI rendering, and SQLite persistence across restarts. The `READY WITH KNOWN LIMITATIONS` status reflects the intentionally deferred Phase 7 external JAR plugin loader, sound playback placeholder, and the retired `roguelikearena` package kept unregistered for migration compatibility.

---

## 2. Test & Coverage Summary

- **Tests Executed (`./mvnw clean test` & `./mvnw verify`):** **120** tests run across **31** test classes — **0 failures, 0 errors, 0 skipped**.
- **Core Engine (`com.pixel.engine`):** **91.0%** lines (`333/366`), **72.4%** branches (`139/192`).
- **Persistence Services (`com.pixel.persistence.service`):** **86.3%** lines (`314/364`), **66.1%** branches (`82/124`).
- **Aggregate JaCoCo (all 150 classes, including retired `roguelikearena`):** **72.7%** lines (`4506/6195`), **53.1%** branches (`1665/3133`).
- **Active Codebase (excluding retired `roguelikearena` 590 lines / 334 branches):** **76.1%** lines (`4263/5605`), **57.1%** branches (`1598/2799`).

---

## 3. Security & Architecture Audit

See [SECURITY_AUDIT.md](SECURITY_AUDIT.md):
- **0 Critical / High / Medium findings.**
- Non-web Spring Boot (`spring.main.web-application-type=none`), no REST APIs, no exposed ports.
- Parameterized JPA queries + Flyway migrations (`V1`, `V2`); safe Jackson deserialization with explicit target types.
- Non-root Docker runtime (`pixel`, `UID 10001`).

---

## 4. Docker & Distribution Audit

- `docker compose config -q`: **PASS**
- `docker build -t pixel:test .`: **PASS** — Image size **527MB** (`eclipse-temurin:21-jre-jammy`).
- **SQLite Persistence Across Restarts:** Verified `/data/pixel.db` (`110592` bytes, owned by `pixel:pixel`) created on container run 1 and preserved on container run 2.
- **Interactive PTY & ANSI:** Verified via Python `pty` (`HAS_ANSI: True`, `HAS_PIXEL: True`).

---

## 5. CI/CD & Documentation Updates

- **CI/CD ([.github/workflows/docker-publish.yml](.github/workflows/docker-publish.yml)):** Uses Java 21 (`temurin`), runs `./mvnw clean test -B`, and pushes to `ghcr.io/ankursaini200/pixel` **only** on `refs/tags/v*` (`latest` tag is suppressed for pre-release tags containing `-`, such as `v0.1.0-beta`).
- **Docs Fixed:**
  - [ARCHITECTURE.md](ARCHITECTURE.md): Replaced stale `roguelikearena` reference in active game list with `pacman` and added `V2__add_pacman_stats.sql`.
  - [README.md](README.md): Added explicit `Known Limitations` and `Reporting Bugs & Contributing` sections.
  - Added [RELEASE_NOTES.md](RELEASE_NOTES.md), [KNOWN_ISSUES.md](KNOWN_ISSUES.md), [SECURITY_AUDIT.md](SECURITY_AUDIT.md), and updated [CHANGELOG.md](CHANGELOG.md) and [RELEASE_TEST_CHECKLIST.md](RELEASE_TEST_CHECKLIST.md).

---

## 6. Manual Actions Required Before Public Release

1. Review working tree changes and commit to `main`.
2. When ready to publish the beta release, create and push the annotated tag explicitly:
   ```bash
   git tag -a v0.1.0-beta -m "PIXEL v0.1.0-beta"
   git push origin v0.1.0-beta
   ```
3. Verify the GitHub Actions `Docker Build & Publish` run succeeds and publishes `ghcr.io/ankursaini200/pixel:0.1.0-beta` (without overwriting `latest` until `v0.1.0` GA).
