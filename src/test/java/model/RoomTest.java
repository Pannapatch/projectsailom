package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RoomTest {

    private Room createRoom() {
        return new Room("Test Room", 5, 60) {};
    }

    @Test
    void shouldInitializeRoomCorrectly() {
        Room room = createRoom();

        assertEquals("Test Room", room.getName());
        assertEquals(5, room.getCrewCount());
        assertEquals(60, room.getProtectionTime());
        assertEquals(60, room.getInitialProtectionTime());
        assertEquals(GameConfig.CRITICAL_DURATION, room.getCriticalTime());
        assertEquals(RoomStatus.SECURE, room.getStatus());
    }

    @Test
    void shouldRejectInvalidConstructorValues() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Room("", 5, 60) {}
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Room("Test", 0, 60) {}
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Room("Test", 5, 0) {}
        );
    }

    @Test
    void shouldChangeFromSecureToCriticalWhenProtectionExpires() {
        Room room = createRoom();

        room.update(60);

        assertEquals(0, room.getProtectionTime());
        assertEquals(RoomStatus.CRITICAL, room.getStatus());
        assertEquals(
                GameConfig.CRITICAL_DURATION,
                room.getCriticalTime()
        );
    }

    @Test
    void shouldBecomeBreachedWhenCriticalTimeExpires() {
        Room room = createRoom();

        room.update(60 + GameConfig.CRITICAL_DURATION);

        assertEquals(RoomStatus.BREACHED, room.getStatus());
        assertEquals(0, room.getProtectionTime());
        assertEquals(0, room.getCriticalTime());
    }

    @Test
    void shouldRestoreProtectionAndSecureStatus() {
        Room room = createRoom();

        room.update(60);
        room.applyProtection(30);

        assertEquals(30, room.getProtectionTime());
        assertEquals(GameConfig.CRITICAL_DURATION, room.getCriticalTime());
        assertEquals(RoomStatus.SECURE, room.getStatus());
    }

    @Test
    void shouldResetRoomToInitialState() {
        Room room = createRoom();

        room.update(70);
        room.reset();

        assertEquals(60, room.getProtectionTime());
        assertEquals(GameConfig.CRITICAL_DURATION, room.getCriticalTime());
        assertEquals(RoomStatus.SECURE, room.getStatus());
    }

    @Test
    void shouldRejectInvalidTimeValues() {
        Room room = createRoom();

        assertThrows(
                IllegalArgumentException.class,
                () -> room.update(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> room.applyProtection(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> room.setProtectionTime(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> room.setCriticalTime(-1)
        );
    }

    @Test
    void shouldNotRestoreBreachedRoom() {
        Room room = createRoom();

        room.update(60 + GameConfig.CRITICAL_DURATION);

        assertThrows(
                IllegalStateException.class,
                () -> room.setStatus(RoomStatus.SECURE)
        );

        assertThrows(
                IllegalStateException.class,
                () -> room.setProtectionTime(10)
        );
    }
}
