# Contributing to PIXEL

Thank you for contributing to **PIXEL**!

## Development Setup

- **Java**: OpenJDK 21
- **Build Tool**: Maven Wrapper (`./mvnw`)
- **IDE**: VS Code / IntelliJ IDEA

Clone and verify the build:

```bash
./mvnw clean test
./mvnw clean package
```

## Architecture & Conventions

- Keep Spring Boot configured as a non-web CLI (`spring.main.web-application-type=none`).
- Use constructor-based dependency injection.
- Keep game logic (`com.pixel.games.*`) completely independent of Lanterna (`com.googlecode.lanterna.*`) and JPA repositories.
- Report game results exclusively through `GameContext.reportResult(GameOutcomeReport)`.
- Preserve offline-first operation (no external APIs or network calls at runtime).

## Testing Requirements

- All new features and bug fixes must include JUnit 5 tests.
- Tests must run headlessly without requiring a physical TTY (`DefaultVirtualTerminal` or mocked `GameRenderer`).
- Integration tests must use `@ActiveProfiles("test")` so they run against an isolated temporary SQLite database, never `~/.pixel/pixel.db`.

## Pull Request Checklist

1. `./mvnw clean test` passes with zero failures.
2. `./mvnw clean package` succeeds.
3. No personal data, local `.db` files, or IDE clutter are staged.
4. Documentation (`README.md`, `CHANGELOG.md`, etc.) is updated when behavior changes.
