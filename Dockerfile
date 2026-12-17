# syntax=docker/dockerfile:1

# ==============================================================================
# Stage 1: Build & Test with Java 21 + Maven Wrapper
# ==============================================================================
FROM eclipse-temurin:21-jdk-jammy AS builder

WORKDIR /build

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:resolve -B

COPY src src
RUN ./mvnw clean test -B && ./mvnw package -DskipTests -B

# ==============================================================================
# Stage 2: Minimal Non-Root Runtime
# ==============================================================================
FROM eclipse-temurin:21-jre-jammy AS runtime

ARG PIXEL_UID=10001
ARG PIXEL_GID=10001

RUN groupadd --gid "${PIXEL_GID}" pixel \
    && useradd --uid "${PIXEL_UID}" --gid "${PIXEL_GID}" --create-home --shell /bin/bash pixel \
    && mkdir -p /app /data \
    && chown -R pixel:pixel /app /data

WORKDIR /app

COPY --from=builder --chown=pixel:pixel /build/target/pixel-0.1.0.jar /app/pixel.jar

ENV PIXEL_DATA_DIR=/data \
    PIXEL_LOG_LEVEL=WARN \
    PIXEL_ANIMATIONS_ENABLED=true \
    PIXEL_THEME="Neon Arcade" \
    TERM=xterm-256color \
    COLORTERM=truecolor

VOLUME ["/data"]

USER pixel

ENTRYPOINT ["java", "-jar", "/app/pixel.jar"]
