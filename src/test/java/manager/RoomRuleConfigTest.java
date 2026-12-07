package manager;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import model.Room;
import validation.RuleDifficulty;

class RoomRuleConfigTest {

    @Test
    void shouldCreateConfigWithCorrectCounts() {
        RoomRuleConfig config = new RoomRuleConfig(2, 1, 2);

        assertEquals(2, config.getEasyCount());
        assertEquals(1, config.getMediumCount());
        assertEquals(2, config.getHardCount());

        assertEquals(2, config.getCount(RuleDifficulty.EASY));
        assertEquals(1, config.getCount(RuleDifficulty.MEDIUM));
        assertEquals(2, config.getCount(RuleDifficulty.HARD));
    }

    @Test
    void shouldRejectNegativeRuleCounts() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomRuleConfig(-1, 0, 0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomRuleConfig(0, -1, 0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomRuleConfig(0, 0, -1)
        );
    }

    @Test
    void shouldRejectUnknownRoomType() {
        Room unknownRoom = new Room("Unknown", 1, 60) {};

        assertThrows(
                IllegalArgumentException.class,
                () -> RoomRuleConfig.getConfig(unknownRoom)
        );
    }

    @Test
    void shouldReturnConfigForEveryGameRoomType() {
        GameManager game = ManagerTestHelper.createGame();

        assertEquals(6, game.getRooms().size());

        for (Room room : game.getRooms()) {
            assertNotNull(RoomRuleConfig.getConfig(room));
        }
    }
}
