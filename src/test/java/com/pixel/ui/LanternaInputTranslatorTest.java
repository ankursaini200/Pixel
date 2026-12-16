package com.pixel.ui;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.pixel.engine.GameInput;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LanternaInputTranslatorTest {

    private final LanternaInputTranslator translator = new LanternaInputTranslator();

    @Test
    void shouldTranslateStandardAndGameKeys() {
        assertThat(translator.translate(new KeyStroke(KeyType.ArrowUp)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.UP);
        assertThat(translator.translate(new KeyStroke(KeyType.ArrowDown)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.DOWN);
        assertThat(translator.translate(new KeyStroke(KeyType.ArrowLeft)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.LEFT);
        assertThat(translator.translate(new KeyStroke(KeyType.ArrowRight)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.RIGHT);
        assertThat(translator.translate(new KeyStroke(KeyType.Enter)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.ENTER);
        assertThat(translator.translate(new KeyStroke(KeyType.Escape)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.ESCAPE);
        assertThat(translator.translate(new KeyStroke(KeyType.Backspace)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.BACKSPACE);
        assertThat(translator.translate(new KeyStroke(' ', false, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.SPACE);
        assertThat(translator.translate(new KeyStroke('w', false, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.W);
        assertThat(translator.translate(new KeyStroke('a', false, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.A);
        assertThat(translator.translate(new KeyStroke('s', false, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.S);
        assertThat(translator.translate(new KeyStroke('d', false, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.D);
        assertThat(translator.translate(new KeyStroke('c', true, false)))
                .get().extracting(GameInput::key).isEqualTo(GameInput.Key.ESCAPE);
        assertThat(translator.translate(null)).isEmpty();
    }
}
