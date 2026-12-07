package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class StorageRoomTest {

    @Test
    void shouldInitializeWithCorrectValues() {
        StorageRoom room = new StorageRoom();

        assertAll(
                () -> assertEquals("Storage Room", room.getName()),
                () -> assertEquals(18, room.getCrewCount()),
                () -> assertEquals(90.0, room.getInitialProtectionTime()),
                () -> assertEquals(90.0, room.getProtectionTime()),
                () -> assertEquals(RoomStatus.SECURE, room.getStatus())
        );
    }
}
