package com.pixel.ui;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.pixel.engine.GameInput;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Translates Lanterna KeyStroke events into terminal-agnostic GameInput objects.
 */
@Component
public class LanternaInputTranslator {

    public Optional<GameInput> translate(KeyStroke keyStroke) {
        if (keyStroke == null) {
            return Optional.empty();
        }

        if (keyStroke.isCtrlDown()
                && keyStroke.getKeyType() == KeyType.Character
                && Character.toLowerCase(keyStroke.getCharacter()) == 'c') {
            return Optional.of(new GameInput(GameInput.Key.ESCAPE, 'c', true, keyStroke.isShiftDown()));
        }

        return switch (keyStroke.getKeyType()) {
            case ArrowUp -> Optional.of(new GameInput(GameInput.Key.UP, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case ArrowDown -> Optional.of(new GameInput(GameInput.Key.DOWN, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case ArrowLeft -> Optional.of(new GameInput(GameInput.Key.LEFT, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case ArrowRight -> Optional.of(new GameInput(GameInput.Key.RIGHT, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case Enter -> Optional.of(new GameInput(GameInput.Key.ENTER, '\n', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case Escape -> Optional.of(new GameInput(GameInput.Key.ESCAPE, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case Backspace -> Optional.of(new GameInput(GameInput.Key.BACKSPACE, '\b', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
            case EOF -> Optional.of(new GameInput(GameInput.Key.ESCAPE, '\0', false, false));
            case Character -> translateCharacter(keyStroke);
            default -> Optional.of(new GameInput(GameInput.Key.UNKNOWN, '\0', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
        };
    }

    private Optional<GameInput> translateCharacter(KeyStroke keyStroke) {
        Character ch = keyStroke.getCharacter();
        if (ch == null) {
            return Optional.empty();
        }
        if (ch == ' ') {
            return Optional.of(new GameInput(GameInput.Key.SPACE, ' ', keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
        }
        GameInput.Key mapped = switch (Character.toLowerCase(ch)) {
            case 'w' -> GameInput.Key.W;
            case 'a' -> GameInput.Key.A;
            case 's' -> GameInput.Key.S;
            case 'd' -> GameInput.Key.D;
            case 'p' -> GameInput.Key.P;
            case 'r' -> GameInput.Key.R;
            case 'q' -> GameInput.Key.Q;
            default -> GameInput.Key.CHARACTER;
        };
        return Optional.of(new GameInput(mapped, ch, keyStroke.isCtrlDown(), keyStroke.isShiftDown()));
    }
}
