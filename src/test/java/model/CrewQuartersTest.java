package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CrewQuartersTest {

    @Test
    void shouldInitializeWithCorrectValues() {
        CrewQuarters room = new CrewQuarters();

        assertAll(
                () -> assertEquals("Crew Quarters", room.getName()),
                () -> assertEquals(48, room.getCrewCount()),
                () -> assertEquals(240.0, room.getInitialProtectionTime()),
                () -> assertEquals(240.0, room.getProtectionTime()),
                () -> assertEquals(RoomStatus.SECURE, room.getStatus())
        );
    }
}
