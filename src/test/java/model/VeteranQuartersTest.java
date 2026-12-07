package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VeteranQuartersTest {

    @Test
    void shouldInitializeCorrectly() {
        VeteranQuarters room = new VeteranQuarters();

        assertEquals("Veteran Quarters", room.getName());
        assertEquals(24, room.getCrewCount());
        assertFalse(room.isAssistanceUsed());
        assertEquals(240.0, room.getProtectionTime());
    }

    @Test
    void shouldApplyAssistanceBonusOnlyOnce() {
        VeteranQuarters room = new VeteranQuarters();

        room.requestAssistance();

        assertTrue(room.isAssistanceUsed());
        assertEquals(300.0, room.getProtectionTime());

        room.requestAssistance();

        assertEquals(300.0, room.getProtectionTime());
    }

    @Test
    void shouldNotApplyAssistanceWhenRoomIsBreached() {
        VeteranQuarters room = new VeteranQuarters();

        room.update(243.0);
        assertEquals(RoomStatus.BREACHED, room.getStatus());

        room.requestAssistance();

        assertFalse(room.isAssistanceUsed());
        assertEquals(0.0, room.getProtectionTime());
    }

    @Test
    void shouldResetAssistanceState() {
        VeteranQuarters room = new VeteranQuarters();

        room.requestAssistance();
        room.reset();

        assertFalse(room.isAssistanceUsed());
        assertEquals(240.0, room.getProtectionTime());
        assertEquals(RoomStatus.SECURE, room.getStatus());
    }
}
