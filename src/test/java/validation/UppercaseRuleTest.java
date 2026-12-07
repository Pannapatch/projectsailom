package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UppercaseRuleTest {

    private final UppercaseRule rule = new UppercaseRule();

    @Test
    void shouldAcceptPasswordWithUppercaseLetter() {
        assertTrue(rule.isValid("Hello"));
        assertTrue(rule.isValid("123A456"));
    }

    @Test
    void shouldRejectPasswordWithoutUppercaseLetter() {
        assertFalse(rule.isValid("hello"));
        assertFalse(rule.isValid("123456"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain at least one uppercase letter.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.EASY, rule.getDifficulty());
    }
}
