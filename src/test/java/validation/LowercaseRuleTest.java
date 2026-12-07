package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LowercaseRuleTest {

    private final LowercaseRule rule = new LowercaseRule();

    @Test
    void shouldAcceptPasswordContainingLowercaseLetter() {
        assertTrue(rule.isValid("ABCd"));
        assertTrue(rule.isValid("hello"));
    }

    @Test
    void shouldRejectPasswordWithoutLowercaseLetter() {
        assertFalse(rule.isValid("ABC123"));
        assertFalse(rule.isValid("12345"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain at least one lowercase letter.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.EASY, rule.getDifficulty());
    }
}
