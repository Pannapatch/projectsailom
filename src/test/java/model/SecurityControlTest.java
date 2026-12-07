package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SecurityControlTest {

    @Test
    void shouldInitializeWithCorrectValues() {
        SecurityControl room = new SecurityControl();

        assertEquals("Security Control", room.getName());
        assertEquals(24, room.getCrewCount());
        assertEquals(240.0, room.getProtectionTime());
        assertEquals(0.0, room.getMiniGameCooldownRemaining());
        assertTrue(room.isMiniGameAvailable());
        assertFalse(room.isMiniGameOnCooldown());
    }

    @Test
    void shouldApplyBonusAndStartCooldownAfterCompletingMiniGame() {
        SecurityControl room = new SecurityControl();

        assertTrue(room.completeMiniGame());

        assertEquals(300.0, room.getProtectionTime());
        assertEquals(60.0, room.getMiniGameCooldownRemaining());
        assertTrue(room.isMiniGameOnCooldown());
        assertFalse(room.isMiniGameAvailable());
    }

    @Test
    void shouldNotAllowMiniGameDuringCooldown() {
        SecurityControl room = new SecurityControl();

        room.completeMiniGame();

        assertFalse(room.completeMiniGame());
        assertEquals(300.0, room.getProtectionTime());
        assertEquals(60.0, room.getMiniGameCooldownRemaining());
    }

    @Test
    void shouldReduceCooldownWhenUpdated() {
        SecurityControl room = new SecurityControl();

        room.completeMiniGame();
        room.update(30.0);

        assertEquals(30.0, room.getMiniGameCooldownRemaining());
        assertTrue(room.isMiniGameOnCooldown());

        room.update(30.0);

        assertEquals(0.0, room.getMiniGameCooldownRemaining());
        assertTrue(room.isMiniGameAvailable());
    }

    @Test
    void shouldNotAllowMiniGameWhenRoomIsBreached() {
        SecurityControl room = new SecurityControl();

        room.update(243.0);

        assertEquals(RoomStatus.BREACHED, room.getStatus());
        assertFalse(room.isMiniGameAvailable());
        assertFalse(room.completeMiniGame());
    }

    @Test
    void shouldResetCooldownAndAllowMiniGameAgain() {
        SecurityControl room = new SecurityControl();

        room.completeMiniGame();
        room.reset();

        assertEquals(0.0, room.getMiniGameCooldownRemaining());
        assertTrue(room.isMiniGameAvailable());
        assertFalse(room.isMiniGameOnCooldown());
        assertEquals(RoomStatus.SECURE, room.getStatus());
        assertEquals(240.0, room.getProtectionTime());
    }

    @Test
    void shouldRejectNegativeElapsedTime() {
        SecurityControl room = new SecurityControl();

        assertThrows(
                IllegalArgumentException.class,
                () -> room.update(-1.0)
        );
    }
}
