package com.pixel.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Ensures the local SQLite database directory exists before DataSource/Flyway initialization.
 */
@Configuration
public class DatabaseConfig implements BeanFactoryPostProcessor, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (environment == null) {
            return;
        }
        String url = environment.getProperty("spring.datasource.url", "");
        if (url.startsWith("jdbc:sqlite:")) {
            String filePart = url.substring("jdbc:sqlite:".length());
            int queryIdx = filePart.indexOf('?');
            if (queryIdx >= 0) {
                filePart = filePart.substring(0, queryIdx);
            }
            if (!filePart.isBlank() && !":memory:".equals(filePart)) {
                Path dbPath = Path.of(filePart).toAbsolutePath();
                Path parent = dbPath.getParent();
                if (parent != null) {
                    try {
                        Files.createDirectories(parent);
                    } catch (IOException e) {
                        throw new IllegalStateException("Failed to create PIXEL data directory: " + parent, e);
                    }
                }
            }
        }
    }
}
