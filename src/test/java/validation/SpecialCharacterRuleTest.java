package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SpecialCharacterRuleTest {

    private final SpecialCharacterRule rule = new SpecialCharacterRule();

    @Test
    void shouldAcceptPasswordWithSpecialCharacter() {
        assertTrue(rule.isValid("Hello@123"));
        assertTrue(rule.isValid("Password!"));
    }

    @Test
    void shouldRejectPasswordWithoutSpecialCharacter() {
        assertFalse(rule.isValid("Hello123"));
        assertFalse(rule.isValid("Hello World"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain at least one special character.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.EASY, rule.getDifficulty());
    }
}
