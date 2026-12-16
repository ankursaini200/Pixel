package com.pixel.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for PIXEL terminal behavior.
 */
@Configuration
@ConfigurationProperties(prefix = "pixel.terminal")
public class TerminalConfig {

    private boolean animationsEnabled = true;
    private String defaultTheme = "Neon Arcade";

    public boolean isAnimationsEnabled() {
        return animationsEnabled;
    }

    public void setAnimationsEnabled(boolean animationsEnabled) {
        this.animationsEnabled = animationsEnabled;
    }

    public String getDefaultTheme() {
        return defaultTheme;
    }

    public void setDefaultTheme(String defaultTheme) {
        this.defaultTheme = defaultTheme;
    }
}
