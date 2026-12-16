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
        SpringApplication.run(PixelApplication.class, args);
    }

    @Bean
    @Profile("!test")
    public CommandLineRunner launcherRunner(Launcher launcher) {
        return args -> launcher.start();
    }
}
