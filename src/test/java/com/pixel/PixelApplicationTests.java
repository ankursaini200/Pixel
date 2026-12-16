package com.pixel;

import com.pixel.games.GameCatalog;
import com.pixel.launcher.Launcher;
import com.pixel.launcher.LauncherController;
import com.pixel.ui.ScreenRenderer;
import com.pixel.ui.TerminalManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PixelApplicationTests {

    @Autowired
    private GameCatalog gameCatalog;

    @Autowired
    private LauncherController launcherController;

    @Autowired
    private ScreenRenderer screenRenderer;

    @Autowired
    private TerminalManager terminalManager;

    @Autowired
    private Launcher launcher;

    @Test
    void contextLoadsWithAllCoreBeans() {
        assertThat(gameCatalog).isNotNull();
        assertThat(launcherController).isNotNull();
        assertThat(screenRenderer).isNotNull();
        assertThat(terminalManager).isNotNull();
        assertThat(launcher).isNotNull();
    }
}
