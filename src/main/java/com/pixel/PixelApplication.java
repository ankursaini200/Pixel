package com.pixel;

import com.pixel.launcher.Launcher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

/**
 * Entry point for the PIXEL terminal gaming platform.
 */
@SpringBootApplication
public class PixelApplication {

    public static void main(String[] args) {
        try {
            SpringApplication.run(PixelApplication.class, args);
        } catch (Exception ex) {
            System.err.println("PIXEL failed to start: " + extractRootMessage(ex));
            System.err.println("If your local database (~/.pixel/pixel.db) is corrupted, back it up and remove it to reinitialize.");
            System.exit(1);
        }
    }

    private static String extractRootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.getMessage() != null ? current.getMessage() : current.getClass().getSimpleName();
    }

    @Bean
    @Profile("!test")
    public CommandLineRunner launcherRunner(Launcher launcher) {
        return args -> launcher.start();
    }
}
