package manager;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import model.Room;
import validation.RuleDifficulty;

class RoomPasswordInfoTest {

    @Test
    void shouldRejectNullConstructorArguments() {
        GameManager game = ManagerTestHelper.createGame();
        Room room = game.getRooms().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordInfo(null, room)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new RoomPasswordInfo(game, null)
        );
    }

    @Test
    void shouldReturnRoomNameAndActiveRules() {
        GameManager game = ManagerTestHelper.createGame();
        Room room = game.getRooms().get(0);

        RoomPasswordInfo info = new RoomPasswordInfo(game, room);

        assertEquals(room.getName(), info.getRoomName());
        assertEquals(game.getActiveRules(room), info.getRules());
        assertEquals(info.getRules().size(), info.getRuleCount());
    }

    @Test
    void shouldFilterRulesByDifficulty() {
        GameManager game = ManagerTestHelper.createGame();
        Room room = game.getRooms().get(0);

        RoomPasswordInfo info = new RoomPasswordInfo(game, room);

        for (RuleDifficulty difficulty : RuleDifficulty.values()) {
            assertTrue(
                    info.getRulesByDifficulty(difficulty).stream()
                            .allMatch(rule -> rule.getDifficulty() == difficulty)
            );

            assertEquals(
                    info.getRulesByDifficulty(difficulty).size(),
                    info.getRuleCount(difficulty)
            );
        }
    }

    @Test
    void shouldRejectNullDifficulty() {
        GameManager game = ManagerTestHelper.createGame();
        Room room = game.getRooms().get(0);
        RoomPasswordInfo info = new RoomPasswordInfo(game, room);

        assertThrows(
                IllegalArgumentException.class,
                () -> info.getRulesByDifficulty(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> info.getRuleCount(null)
        );
    }

    @Test
    void shouldReturnUnmodifiableRules() {
        GameManager game = ManagerTestHelper.createGame();
        Room room = game.getRooms().get(0);
        RoomPasswordInfo info = new RoomPasswordInfo(game, room);

        assertThrows(
                UnsupportedOperationException.class,
                () -> info.getRules().clear()
        );
    }
}
