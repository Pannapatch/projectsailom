package manager;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import model.Room;
import model.SmallQuarters;
import validation.PasswordRule;
import validation.PasswordValidator;

class RoomPasswordManagerTest {

    private List<PasswordRule> createRules() {
        return ManagerTestHelper.createRules();
    }

    @Test
    void shouldRejectInvalidConstructorArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordManager(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordManager(List.of())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordManager(
                        java.util.Arrays.asList((PasswordRule) null)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordManager(createRules(), null)
        );
    }

    @Test
    void shouldCreateLockCycleForRoom() {
        RoomPasswordManager manager =
                new RoomPasswordManager(createRules(), new Random(1));

        Room room = ManagerTestHelper.createGame().getRooms().get(0);

        PasswordValidator validator = manager.startNewLockCycle(room);

        assertNotNull(validator);
        assertTrue(manager.hasActiveLockCycle(room));

        assertEquals(
                RoomRuleConfig.getConfig(room).getEasyCount()
                        + RoomRuleConfig.getConfig(room).getMediumCount()
                        + RoomRuleConfig.getConfig(room).getHardCount(),
                manager.getActiveRules(room).size()
        );
    }

    @Test
    void shouldRejectRoomWithoutEnoughAvailableRules() {
        // ใช้กฎที่มีเฉพาะ EASY ซึ่งไม่เพียงพอสำหรับ SmallQuarters
        RoomPasswordManager manager = new RoomPasswordManager(
                createRules().stream()
                        .filter(rule -> rule.getDifficulty()
                                == validation.RuleDifficulty.EASY)
                        .limit(1)
                        .toList(),
                new Random(1)
        );

        Room smallRoom = ManagerTestHelper.createGame().getRooms().stream()
                .filter(room -> room instanceof SmallQuarters)
                .findFirst()
                .orElseThrow();

        assertThrows(
                IllegalStateException.class,
                () -> manager.startNewLockCycle(smallRoom)
        );
    }

    @Test
    void shouldRejectNullRoomAndMissingLockCycle() {
        RoomPasswordManager manager =
                new RoomPasswordManager(createRules(), new Random(1));

        Room room = ManagerTestHelper.createGame().getRooms().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.startNewLockCycle(null)
        );

        assertThrows(
                IllegalStateException.class,
                () -> manager.getValidator(room)
        );

        assertFalse(manager.hasActiveLockCycle(room));
    }

    @Test
    void shouldValidatePasswordUsingActiveRules() {
        RoomPasswordManager manager =
                new RoomPasswordManager(createRules(), new Random(1));

        Room room = ManagerTestHelper.createGame().getRooms().get(0);
        manager.startNewLockCycle(room);

        assertTrue(manager.isPasswordValid(room, "anything"));
    }
}
