package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import model.Room;

class CrewCountRuleTest {

    private Room createRoom(int crewCount) {
        return new Room("Test Room", crewCount, 60) {};
    }

    @Test
    void shouldValidatePasswordUsingRoomCrewCount() {
        CrewCountRule rule = new CrewCountRule();

        PasswordRule roomRule = rule.forRoom(createRoom(5));

        assertTrue(roomRule.isValid("ABC5"));
        assertFalse(roomRule.isValid("ABC3"));
        assertFalse(roomRule.isValid(null));
    }

    @Test
    void shouldRejectPasswordBeforeRoomIsAssigned() {
        CrewCountRule rule = new CrewCountRule();

        assertFalse(rule.isValid("ABC5"));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        CrewCountRule rule = new CrewCountRule();

        assertEquals(
                "Password must contain the room's crew count.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.MEDIUM, rule.getDifficulty());
    }
}
