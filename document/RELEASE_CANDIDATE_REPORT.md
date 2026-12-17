# PIXEL `v0.1.0-beta` — Release Candidate Report

**Target Release:** `v0.1.0-beta`  
**Repository:** `https://github.com/ankursaini200/Pixel`  
**Recommendation:** **READY WITH KNOWN LIMITATIONS**

---

## 1. Decision Rationale

**Status: READY WITH KNOWN LIMITATIONS**

All automated quality gates, performance benchmarks, stability stress tests, JAR packaging, Docker release-candidate builds, and open-source governance files are complete and verified. The `READY WITH KNOWN LIMITATIONS` status reflects:
1. Interactive human playtesting of all 6 games in a physical terminal requires manual sign-off (not substituted by automated tests).
2. Phase 7 external JAR plugin loading and terminal sound playback remain intentionally deferred for post-beta releases (documented in [KNOWN_ISSUES.md](KNOWN_ISSUES.md)).
3. The `v0.1.0-beta` Git tag and GHCR publication require explicit maintainer approval.

---

## 2. Build, Test & Coverage Summary

- **`./mvnw clean verify`:** **125** tests run, **0** failures, **0** errors, **0** skipped.
- **JaCoCo Coverage:**
  - `com.pixel.engine`: **91.0% lines** (`325/357`), **73.4% branches** (`139/192` / `72.4%`–`73.4%`).
  - Active codebase (excluding retired `roguelikearena`): **76.1%+ lines**, **57.1%+ branches**.
  - Aggregate (all 150 classes): **73.4% lines** (`4559/6215`), **54.3% branches** (`1685/3102`).
- **`./mvnw package -DskipTests`:** Built `target/pixel-0.1.0.jar` (`Build-Jdk-Spec: 21`, `Main-Class: org.springframework.boot.loader.launch.JarLauncher`, `Start-Class: com.pixel.PixelApplication`, `Spring-Boot-Version: 3.5.6`).

---

## 3. Manual Acceptance & Fresh Installation Status

| Check | Status | Notes |
|---|---|---|
| Headless virtual terminal & PTY launch (`pixel:test` / `pixel:release-candidate`) | **PASS** | Verified ANSI output, `PIXEL` launcher render, non-root `pixel` (`UID 10001`), and `/data/pixel.db` persistence across restarts |
| Interactive human playtesting of all 6 games (Snake, Tic-Tac-Toe, Space Invaders, PAC-MAN, Connect Four, Tetris) | **REQUIRES MANUAL VERIFICATION** | Automated engine/UI/integration suites cover all 6 games; live human playtest in a physical terminal should be signed off by maintainer |
| Profiles, Stats, Achievements, Leaderboards, Settings | **PASS (Automated)** / **REQUIRES MANUAL VERIFICATION (Interactive)** | Verified end-to-end via `Phase6PersistenceIntegrationTest`, `ScorePersistenceAllGamesTest`, `LauncherPersistenceIntegrationTest` |

---

## 4. Docker Release Validation

- `docker compose config -q`: **PASS**
- `docker build -t pixel:release-candidate .`: **PASS** (**527MB**, multi-stage `eclipse-temurin:21-jre-jammy`, non-root `pixel` UID `10001`, zero exposed ports).
- Run command:
  ```bash
  docker run --rm -it -v pixel_data:/data -e TERM="${TERM:-xterm-256color}" -e COLORTERM="${COLORTERM:-truecolor}" pixel:release-candidate
  ```

---

## 5. Governance, Documentation & CI/CD

- **Governance Added/Verified:** [LICENSE](LICENSE) (MIT), [CONTRIBUTING.md](CONTRIBUTING.md), [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), [SECURITY.md](SECURITY.md), [.github/ISSUE_TEMPLATE/bug_report.md](.github/ISSUE_TEMPLATE/bug_report.md), [.github/ISSUE_TEMPLATE/feature_request.md](.github/ISSUE_TEMPLATE/feature_request.md), [.github/PULL_REQUEST_TEMPLATE.md](.github/PULL_REQUEST_TEMPLATE.md).
- **Documentation Updated:** [README.md](README.md), [ARCHITECTURE.md](ARCHITECTURE.md), [CHANGELOG.md](CHANGELOG.md), [RELEASE_NOTES.md](RELEASE_NOTES.md), [KNOWN_ISSUES.md](KNOWN_ISSUES.md), [RELEASE_TEST_CHECKLIST.md](RELEASE_TEST_CHECKLIST.md).
- **GitHub Actions ([.github/workflows/docker-publish.yml](.github/workflows/docker-publish.yml)):** Java 21, `./mvnw clean test -B`, pushes to `ghcr.io/ankursaini200/pixel` **only** on `refs/tags/v*` (suppresses `latest` on `-beta`). Note: `ghcr.io/ankursaini200/pixel:0.1.0-beta` will be published only after the maintainer pushes tag `v0.1.0-beta`.

---

## 6. Release Candidate Checklist

- [x] Clean build (`./mvnw clean verify`)
- [x] Automated tests pass (125/125)
- [x] JaCoCo reports generated
- [x] JAR packaging succeeds (`target/pixel-0.1.0.jar`)
- [ ] All six games manually tested *(Requires human interactive terminal sign-off)*
- [x] Database persistence tested (automated + Docker restart)
- [x] Docker build succeeds (`pixel:release-candidate`, 527MB)
- [x] Docker runtime tested (non-root, PTY, ANSI, volume persistence)
- [x] README verified
- [x] License verified (MIT)
- [x] Contribution documentation verified
- [x] Security documentation reviewed (`SECURITY.md` + `SECURITY_AUDIT.md`)
- [x] GitHub Actions verified
- [x] GHCR release workflow verified (tag-gated, not yet pushed)
- [x] Known issues documented (`KNOWN_ISSUES.md`)
- [x] Release notes prepared (`RELEASE_NOTES.md`)
- [ ] Repository clean *(Modified/new release files ready to commit)*
- [ ] Final release approval received *(Awaiting maintainer approval & `v0.1.0-beta` tag)*

---

## 7. Required Manual Actions

1. Perform a brief human interactive smoke test in your terminal (`./pixel` or `docker compose run --rm pixel`) across the 6 games.
2. Review and commit the release-candidate files to `main`.
3. Create and push the tag when ready:
   ```bash
   git tag -a v0.1.0-beta -m "PIXEL v0.1.0-beta"
   git push origin v0.1.0-beta
   ```
