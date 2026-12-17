package com.pixel.config;

import com.pixel.launcher.LauncherState;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for PIXEL terminal behavior with safe fallback validation.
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
        if (defaultTheme != null && LauncherState.AVAILABLE_THEMES.contains(defaultTheme.trim())) {
            this.defaultTheme = defaultTheme.trim();
        } else {
            this.defaultTheme = "Neon Arcade";
        }
    }
}
