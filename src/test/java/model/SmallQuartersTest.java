package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SmallQuartersTest {

    @Test
    void shouldInitializeWithCorrectValues() {
        SmallQuarters room = new SmallQuarters();

        assertAll(
                () -> assertEquals("Small Quarters", room.getName()),
                () -> assertEquals(12, room.getCrewCount()),
                () -> assertEquals(150.0, room.getInitialProtectionTime()),
                () -> assertEquals(150.0, room.getProtectionTime()),
                () -> assertEquals(RoomStatus.SECURE, room.getStatus())
        );
    }
}
