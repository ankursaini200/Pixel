# PIXEL v0.1.0-beta — Security Audit

**Audit Date:** 2026-12-17  
**Scope:** Java 21 source tree (`src/main`), SQLite persistence, Jackson serialization, Docker image & Compose configuration, GitHub Actions CI, and Git working tree.

---

## 1. Security Findings & Posture

| Area | Severity | Finding & Verification |
|---|---|---|
| **Web / Network Exposure** | None | `spring.main.web-application-type=none` in `application.properties`. No embedded web server, no REST endpoints, and no exposed ports in `Dockerfile` or `docker-compose.yml`. |
| **SQL Injection** | None | All persistence uses Spring Data JPA repositories and Flyway SQL migrations (`V1__init_pixel_schema.sql`, `V2__add_pacman_stats.sql`). Zero raw `Statement` or concatenated SQL queries in `src/main`. |
| **Deserialization** | Low (Controlled) | `GameSaveService` uses Jackson `ObjectMapper` with explicit target `Class<T>` deserialization. No `ObjectInputStream`, `XMLDecoder`, or polymorphic `enableDefaultTyping`. |
| **Secrets in Repository** | None | Audited `src/main` and root config files; no API keys, tokens, or credentials committed. |
| **Docker User & Filesystem Permissions** | Low (Hardened) | Runtime stage (`eclipse-temurin:21-jre-jammy`) runs as non-root user `pixel` (`UID 10001`, `GID 10001`). `/data` is owned by `pixel:pixel` (`drwxr-xr-x`). |
| **SQLite File Permissions** | Info | `~/.pixel/pixel.db` (or `/data/pixel.db` in Docker) is created with standard process umask (`-rw-r--r--`). On shared multi-user hosts, users should restrict `~/.pixel` directory permissions (`chmod 700 ~/.pixel`). |
| **External JAR Plugins** | Info | Phase 7 external JAR loading is **not implemented**. No untrusted third-party code is loaded at runtime. |
| **Dependency Vulnerabilities** | Info | Uses Spring Boot `3.5.6`, SQLite JDBC `3.49.1.0`, Lanterna `3.1.5`, Flyway, Jackson. Automated OWASP/CVE scanning was not executed offline in this audit; periodic `dependency-check` or GitHub Dependabot is recommended. |

---

## 2. Residual Risks & Limitations

- Local SQLite database is unencrypted at rest (standard for local single-user save/stats files).
- Future Phase 7 plugin loading will execute in-process inside the JVM; explicit user trust prompts will be required before enabling external JARs (see `PLUGIN_DEVELOPMENT.md`).
