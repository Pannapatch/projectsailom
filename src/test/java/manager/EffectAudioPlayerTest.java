package manager;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EffectAudioPlayerTest {

    @Test
    void shouldIgnoreNullOrBlankResourcePath() {
        assertDoesNotThrow(() -> EffectAudioPlayer.play(null, 1.0));
        assertDoesNotThrow(() -> EffectAudioPlayer.play("", 1.0));
        assertDoesNotThrow(() -> EffectAudioPlayer.play("   ", 1.0));
    }

    @Test
    void shouldIgnoreZeroOrNegativeGain() {
        assertDoesNotThrow(() -> EffectAudioPlayer.play("/sounds/test.wav", 0));
        assertDoesNotThrow(() -> EffectAudioPlayer.play("/sounds/test.wav", -1));
    }
}
