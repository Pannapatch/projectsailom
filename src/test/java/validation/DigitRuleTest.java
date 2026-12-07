package validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DigitRuleTest {

    private final DigitRule rule = new DigitRule();

    @Test
    void shouldAcceptPasswordContainingDigit() {
        assertTrue(rule.isValid("abc1"));
        assertTrue(rule.isValid("123"));
    }

    @Test
    void shouldRejectPasswordWithoutDigit() {
        assertFalse(rule.isValid("abcdef"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain at least one digit.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.EASY, rule.getDifficulty());
    }
}
