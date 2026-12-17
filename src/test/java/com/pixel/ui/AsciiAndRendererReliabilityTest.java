package com.pixel.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.pixel.engine.GameColor;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;
import com.pixel.games.connectfour.ConnectFourEngine;
import com.pixel.games.connectfour.ConnectFourRenderer;
import com.pixel.games.pacman.PacManEngine;
import com.pixel.games.pacman.PacManRenderer;
import com.pixel.games.snake.SnakeEngine;
import com.pixel.games.snake.SnakeRenderer;
import com.pixel.games.spaceinvaders.SpaceInvadersEngine;
import com.pixel.games.spaceinvaders.SpaceInvadersRenderer;
import com.pixel.games.tetris.TetrisEngine;
import com.pixel.games.tetris.TetrisRenderer;
import com.pixel.games.tictactoe.TicTacToeEngine;
import com.pixel.games.tictactoe.TicTacToeRenderer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class AsciiAndRendererReliabilityTest {

    @Test
    void shouldRenderAllSixGamesSafelyAcrossSmallAndResizedTerminals() throws IOException {
        DefaultVirtualTerminal terminal = new DefaultVirtualTerminal(new TerminalSize(60, 20));
        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LanternaGameRenderer renderer = new LanternaGameRenderer(screen, "Neon Arcade");

            renderAllSix(renderer);

            terminal.setTerminalSize(new TerminalSize(120, 40));
            screen.doResizeIfNecessary();
            renderAllSix(renderer);
        }
    }

    @Test
    void shouldParticleFieldEmitOnlyPrintableAsciiCharactersWithinBounds() {
        List<Character> drawnChars = new ArrayList<>();

        GameRenderer recordingRenderer = org.mockito.Mockito.mock(GameRenderer.class);
        org.mockito.Mockito.doAnswer(inv -> {
            int x = inv.getArgument(0);
            int y = inv.getArgument(1);
            char ch = inv.getArgument(2);
            assertThat(x).isBetween(0, 39);
            assertThat(y).isBetween(0, 19);
            drawnChars.add(ch);
            return null;
        }).when(recordingRenderer).drawChar(
                org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyChar(),
                org.mockito.ArgumentMatchers.any());

        for (long tick = 0; tick < 10; tick++) {
            ParticleField.render(recordingRenderer, 0, 0, 40, 20, tick);
        }

        assertThat(drawnChars).isNotEmpty();
        assertThat(drawnChars).allSatisfy(ch -> assertThat((int) ch).isBetween(32, 126));
    }

    private void renderAllSix(LanternaGameRenderer renderer) {
        renderer.clear();
        new SnakeRenderer().render(renderer, new SnakeEngine(20, 12, new Random(1)));
        renderer.clear();
        new TicTacToeRenderer().render(renderer, new TicTacToeEngine());
        renderer.clear();
        new SpaceInvadersRenderer().render(renderer, new SpaceInvadersEngine(50, 22, 2, new Random(1)));
        renderer.clear();
        new PacManRenderer().render(renderer, new PacManEngine(new Random(1)));
        renderer.clear();
        new ConnectFourRenderer().render(renderer, new ConnectFourEngine());
        renderer.clear();
        new TetrisRenderer().render(renderer, new TetrisEngine(new Random(1)));
        renderer.flush();
    }
}
