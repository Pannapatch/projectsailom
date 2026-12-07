package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameConfigTest {

    @Test
    void shouldHaveCorrectCrewCounts() {
        assertAll(
                () -> assertEquals(48, GameConfig.CREW_QUARTERS_CREW),
                () -> assertEquals(24, GameConfig.VETERAN_QUARTERS_CREW),
                () -> assertEquals(24, GameConfig.SECURITY_CONTROL_CREW),
                () -> assertEquals(24, GameConfig.LARGE_QUARTERS_CREW),
                () -> assertEquals(12, GameConfig.SMALL_QUARTERS_CREW),
                () -> assertEquals(18, GameConfig.STORAGE_ROOM_CREW)
        );
    }

    @Test
    void shouldHaveCorrectProtectionTimes() {
        assertAll(
                () -> assertEquals(240.0, GameConfig.CREW_QUARTERS_PROTECTION),
                () -> assertEquals(240.0, GameConfig.VETERAN_QUARTERS_PROTECTION),
                () -> assertEquals(240.0, GameConfig.SECURITY_CONTROL_PROTECTION),
                () -> assertEquals(150.0, GameConfig.LARGE_QUARTERS_PROTECTION),
                () -> assertEquals(150.0, GameConfig.SMALL_QUARTERS_PROTECTION),
                () -> assertEquals(90.0, GameConfig.STORAGE_ROOM_PROTECTION)
        );
    }

    @Test
    void shouldHaveCorrectBonusAndRuleValues() {
        assertAll(
                () -> assertEquals(60.0, GameConfig.VETERAN_ASSISTANCE_BONUS),
                () -> assertEquals(60.0, GameConfig.SECURITY_MINIGAME_BONUS),
                () -> assertEquals(60.0, GameConfig.SECURITY_MINIGAME_COOLDOWN),
                () -> assertEquals(3.0, GameConfig.CRITICAL_DURATION),
                () -> assertEquals(8, GameConfig.PASSWORD_MINIMUM_LENGTH)
        );
    }
}
