package com.pixel.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.pixel.games.GameCatalog;
import com.pixel.launcher.LauncherMenu;
import com.pixel.launcher.LauncherState;
import com.pixel.ui.components.Footer;
import com.pixel.ui.components.GameCard;
import com.pixel.ui.components.Header;
import com.pixel.ui.components.MenuComponent;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class ScreenRendererTest {

    private final GameCatalog catalog = new GameCatalog();
    private final ScreenRenderer renderer = new ScreenRenderer(
            new Header(),
            new Footer(),
            new MenuComponent(),
            new GameCard(),
            catalog
    );

    @Test
    void shouldRenderAllSectionsOnVirtualScreenWithoutErrors() throws IOException {
        var terminal = new DefaultVirtualTerminal(new TerminalSize(100, 32));
        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LauncherState state = new LauncherState();

            for (LauncherMenu section : LauncherMenu.values()) {
                state.setActiveSection(section);
                state.setSelectedMenuIndex(section.ordinal());
                renderer.render(screen, state);
                screen.refresh();
            }

            // Also verify Coming Soon modal rendering
            state.setActiveSection(LauncherMenu.GAMES);
            state.setUnavailableGameNotice(catalog.getAllGames().getFirst());
            renderer.render(screen, state);
            screen.refresh();

            assertThat(screen.getFrontCharacter(0, 0).getCharacterString()).isEqualTo("╭");
        }
    }

    @Test
    void shouldRenderUpdatedHomeOnboardingCopyWithoutStalePlaceholders() throws IOException {
        var terminal = new DefaultVirtualTerminal(new TerminalSize(100, 32));
        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LauncherState state = new LauncherState();
            state.setActiveSection(LauncherMenu.HOME);
            renderer.render(screen, state);
            screen.refresh();

            StringBuilder allText = new StringBuilder();
            for (int r = 0; r < 32; r++) {
                for (int c = 0; c < 100; c++) {
                    allText.append(screen.getFrontCharacter(c, r).getCharacterString());
                }
            }
            assertThat(allText.toString()).contains("GAMES to play");
            assertThat(allText.toString()).doesNotContain("upcoming arcade titles");
        }
    }

    @Test
    void shouldRenderSmallTerminalWarningGracefully() throws IOException {
        var terminal = new DefaultVirtualTerminal(new TerminalSize(40, 10));
        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LauncherState state = new LauncherState();
            renderer.render(screen, state);
            screen.refresh();

            StringBuilder rowText = new StringBuilder();
            for (int col = 0; col < 40; col++) {
                rowText.append(screen.getFrontCharacter(col, 4).getCharacterString());
            }
            assertThat(rowText.toString()).contains("Terminal too small");
        }
    }
}
