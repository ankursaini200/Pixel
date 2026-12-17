# Security Policy

## Supported Versions

| Version | Supported |
| --- | --- |
| `0.1.0-beta` | Yes |

## Architecture & Security Model

- **Offline-First CLI**: PIXEL runs as a standalone non-web Spring Boot application (`spring.main.web-application-type=none`) with no REST APIs, no embedded HTTP server, and no open network ports.
- **Local SQLite Storage**: Player profiles, scores, achievements, and settings are stored locally in `~/.pixel/pixel.db` (or `/data/pixel.db` in Docker).
- **Non-Root Container**: The official Docker image runs as non-root user `pixel` (`UID 10001`).

## Reporting a Vulnerability

Please **do not** disclose security vulnerabilities in public GitHub issues.

Report vulnerabilities privately using [GitHub Security Advisories](https://github.com/ankursaini200/Pixel/security/advisories/new) on the repository. Include:

- Affected version or commit
- Steps to reproduce
- Potential impact
