package com.pixel.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatabaseConfigTest {

    @Test
    void shouldThrowClearExceptionWhenDataDirectoryCannotBeCreated(@TempDir Path tempDir) throws IOException {
        Path blockingFile = tempDir.resolve("not-a-dir");
        Files.writeString(blockingFile, "occupied");

        MockEnvironment env = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:sqlite:" + blockingFile.resolve("pixel.db"));

        DatabaseConfig config = new DatabaseConfig();
        config.setEnvironment(env);

        assertThatThrownBy(() -> config.postProcessBeanFactory(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Failed to create PIXEL data directory");
    }
}
