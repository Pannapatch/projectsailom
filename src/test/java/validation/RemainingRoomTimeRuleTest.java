package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import model.Room;
import model.RoomStatus;

class RemainingRoomTimeRuleTest {

    private Room createRoom() {
        return new Room("Test Room", 5, 125) {};
    }

    @Test
    void shouldCheckLastDigitOfSecureRoomMinutes() {
        Room room = createRoom();
        RemainingRoomTimeRule rule =
                (RemainingRoomTimeRule) new RemainingRoomTimeRule()
                        .forRoom(room);

        // 125 วินาที = 2 นาที เมื่อหารแบบ int
        assertTrue(rule.isValid("Password2"));
        assertFalse(rule.isValid("Password3"));
    }

    @Test
    void shouldUseCriticalTimeWhenRoomIsCritical() {
        Room room = createRoom();
        room.update(125);

        assertEquals(RoomStatus.CRITICAL, room.getStatus());

        RemainingRoomTimeRule rule =
                (RemainingRoomTimeRule) new RemainingRoomTimeRule()
                        .forRoom(room);

        int requiredDigit =
                ((int) (room.getCriticalTime() / 60)) % 10;

        assertTrue(rule.isValid("Password" + requiredDigit));
    }

    @Test
    void shouldRequireZeroWhenRoomIsBreached() {
        Room room = createRoom();

        double totalTime =
                room.getProtectionTime() + room.getCriticalTime();

        room.update(totalTime);

        assertEquals(RoomStatus.BREACHED, room.getStatus());

        RemainingRoomTimeRule rule =
                (RemainingRoomTimeRule) new RemainingRoomTimeRule()
                        .forRoom(room);

        assertTrue(rule.isValid("Password0"));
        assertFalse(rule.isValid("Password1"));
    }

    @Test
    void shouldRejectPasswordWhenRoomIsNotAssignedOrPasswordIsNull() {
        RemainingRoomTimeRule rule = new RemainingRoomTimeRule();

        assertFalse(rule.isValid("Password2"));

        RemainingRoomTimeRule assignedRule =
                (RemainingRoomTimeRule) rule.forRoom(createRoom());

        assertFalse(assignedRule.isValid(null));
    }
}
