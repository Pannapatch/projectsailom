package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LargeQuartersTest {

    @Test
    void shouldInitializeWithCorrectValues() {
        LargeQuarters room = new LargeQuarters();

        assertAll(
                () -> assertEquals("Large Quarters", room.getName()),
                () -> assertEquals(24, room.getCrewCount()),
                () -> assertEquals(150.0, room.getInitialProtectionTime()),
                () -> assertEquals(150.0, room.getProtectionTime()),
                () -> assertEquals(RoomStatus.SECURE, room.getStatus())
        );
    }
}
