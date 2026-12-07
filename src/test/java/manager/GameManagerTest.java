package manager;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;

import org.junit.jupiter.api.Test;

import model.Room;
import model.RoomStatus;
import model.SurvivalGrade;

class GameManagerTest {

    private GameManager createGame() {
        return new GameManager(
                ManagerTestHelper.createRules(),
                new Random(1)
        );
    }

    @Test
    void shouldInitializeAllRoomsAndCrewCounts() {
        GameManager game = createGame();

        assertEquals(6, game.getRooms().size());
        assertEquals(game.getTotalCrewCount(), game.getSurvivingCrewCount());
        assertEquals(0, game.getLostCrewCount());
        assertEquals(SurvivalGrade.S, game.getSurvivalGrade());
    }

    @Test
    void shouldRejectNegativeElapsedTime() {
        GameManager game = createGame();

        assertThrows(
                IllegalArgumentException.class,
                () -> game.update(-1)
        );
    }

    @Test
    void shouldCalculatePasswordSuccessBonus() {
        GameManager game = createGame();
        Room room = game.getRooms().get(0);

        assertEquals(
                room.getInitialProtectionTime() * 0.5,
                game.getPasswordSuccessBonus(room)
        );
    }

    @Test
    void shouldRejectNullOrForeignRoom() {
        GameManager game = createGame();
        Room foreignRoom = new Room("Foreign Room", 1, 60) {};

        assertThrows(
                IllegalArgumentException.class,
                () -> game.getPasswordSuccessBonus(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> game.getPasswordSuccessBonus(foreignRoom)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> game.submitPassword(foreignRoom, "anything")
        );
    }

    @Test
    void shouldExtendProtectionAfterSuccessfulPassword() {
        GameManager game = createGame();
        Room room = game.getRooms().get(0);

        double oldProtection = room.getProtectionTime();
        double bonus = game.getPasswordSuccessBonus(room);

        assertTrue(game.submitPassword(room, "anything"));
        assertEquals(oldProtection + bonus, room.getProtectionTime());
        assertTrue(game.hasActiveLockCycle(room));
    }

    @Test
    void shouldReturnFalseWhenSubmittingPasswordToBreachedRoom() {
        GameManager game = createGame();
        Room room = game.getRooms().get(0);

        game.update(1_000_000);

        assertEquals(RoomStatus.BREACHED, room.getStatus());
        assertFalse(game.submitPassword(room, "anything"));
    }

    @Test
    void shouldResetRoomsAndStartNewLockCycles() {
        GameManager game = createGame();

        game.update(1_000_000);
        game.resetGame();

        for (Room room : game.getRooms()) {
            assertEquals(RoomStatus.SECURE, room.getStatus());
            assertTrue(game.hasActiveLockCycle(room));
        }

        assertEquals(game.getTotalCrewCount(), game.getSurvivingCrewCount());
        assertEquals(SurvivalGrade.S, game.getSurvivalGrade());
    }

    @Test
    void shouldReturnImmutableRoomList() {
        GameManager game = createGame();

        assertThrows(
                UnsupportedOperationException.class,
                () -> game.getRooms().clear()
        );
    }

    @Test
    void shouldRejectStartingLockCycleForInvalidRoom() {
        GameManager game = createGame();
        Room foreignRoom = new Room("Foreign Room", 1, 60) {};

        assertThrows(
                IllegalArgumentException.class,
                () -> game.startNewLockCycle(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> game.startNewLockCycle(foreignRoom)
        );
    }

    @Test
    void shouldRejectStartingLockCycleForBreachedRoom() {
        GameManager game = createGame();
        Room room = game.getRooms().get(0);

        game.update(1_000_000);

        assertThrows(
                IllegalStateException.class,
                () -> game.startNewLockCycle(room)
        );
    }

    @Test
    void shouldReturnFailGradeWhenAllRoomsAreBreached() {
        GameManager game = createGame();

        game.update(1_000_000);

        assertEquals(0, game.getSurvivingCrewCount());
        assertEquals(game.getTotalCrewCount(), game.getLostCrewCount());
        assertEquals(SurvivalGrade.F, game.getSurvivalGrade());
    }
}
