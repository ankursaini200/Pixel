package com.pixel.engine.ascii;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.pixel.engine.GameColor;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;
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
import com.pixel.ui.LanternaGameRenderer;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.Map;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class AsciiSpriteTest {

    @Test
    void shouldRenderPerCharacterColorsAndSkipTransparentSpaces() {
        AsciiSprite sprite = new AsciiSprite(
                new String[]{"/^\\", " * "},
                new String[]{"CWC", " Y "},
                Map.of('C', GameColor.BRIGHT_CYAN, 'W', GameColor.WHITE, 'Y', GameColor.YELLOW)
        );
        GameRenderer renderer = Mockito.mock(GameRenderer.class);

        sprite.render(renderer, 10, 5);

        verify(renderer).drawChar(10, 5, '/', GameColor.BRIGHT_CYAN);
        verify(renderer).drawChar(11, 5, '^', GameColor.WHITE);
        verify(renderer).drawChar(12, 5, '\\', GameColor.BRIGHT_CYAN);
        verify(renderer).drawChar(11, 6, '*', GameColor.YELLOW);
        verify(renderer, never()).drawChar(10, 6, ' ', GameColor.WHITE);
    }

    @Test
    void shouldRenderAllSixNeonAsciiGamesOnVirtualTerminal() throws IOException {
        var terminal = new DefaultVirtualTerminal(new TerminalSize(100, 32));
        try (Screen screen = new TerminalScreen(terminal)) {
            screen.startScreen();
            LanternaGameRenderer renderer = new LanternaGameRenderer(screen, "Neon Arcade");

            renderer.clear();
            new SnakeRenderer().render(renderer, new SnakeEngine());
            renderer.flush();

            renderer.clear();
            new SpaceInvadersRenderer().render(renderer, new SpaceInvadersEngine());
            renderer.flush();

            renderer.clear();
            new TetrisRenderer().render(renderer, new TetrisEngine());
            renderer.flush();

            renderer.clear();
            new PacManRenderer().render(renderer, new PacManEngine());
            renderer.flush();

            ConnectFourEngine c4 = new ConnectFourEngine();
            c4.startNewSession(GameMode.HUMAN_VS_HUMAN);
            renderer.clear();
            new ConnectFourRenderer().render(renderer, c4);
            renderer.flush();

            TicTacToeEngine ttt = new TicTacToeEngine();
            ttt.startNewSession(GameMode.HUMAN_VS_HUMAN);
            renderer.clear();
            new TicTacToeRenderer().render(renderer, ttt);
            renderer.flush();
        }
    }
}
