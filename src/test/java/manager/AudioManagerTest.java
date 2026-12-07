package manager;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AudioManagerTest {

    @Test
    void shouldReturnSameSingletonInstance() {
        assertSame(
                AudioManager.getInstance(),
                AudioManager.getInstance()
        );
    }

    @Test
    void shouldClampMusicVolumeBetweenZeroAndOne() {
        AudioManager audio = AudioManager.getInstance();

        audio.setMusicVolume(2.0);
        assertEquals(1.0, audio.getMusicVolume());

        audio.setMusicVolume(-1.0);
        assertEquals(0.0, audio.getMusicVolume());

        audio.setMusicVolume(Double.NaN);
        assertEquals(0.0, audio.getMusicVolume());

        audio.setMusicVolume(0.5);
        assertEquals(0.5, audio.getMusicVolume());
    }

    @Test
    void shouldClampSfxVolumeBetweenZeroAndOne() {
        AudioManager audio = AudioManager.getInstance();

        audio.setSfxVolume(2.0);
        assertEquals(1.0, audio.getSfxVolume());

        audio.setSfxVolume(-1.0);
        assertEquals(0.0, audio.getSfxVolume());

        audio.setSfxVolume(Double.NaN);
        assertEquals(0.0, audio.getSfxVolume());

        audio.setSfxVolume(0.5);
        assertEquals(0.5, audio.getSfxVolume());

        // คืนค่าเริ่มต้นให้ Singleton
        audio.setMusicVolume(0.28);
        audio.setSfxVolume(1.0);
    }

    @Test
    void shouldIgnoreNullOrBlankMusicPath() {
        AudioManager audio = AudioManager.getInstance();

        assertDoesNotThrow(() -> audio.playMusic(null, 1.0));
        assertDoesNotThrow(() -> audio.playMusic("   ", 1.0));
    }
}
