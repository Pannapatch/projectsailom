package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EvenMonthRuleTest {

    private final EvenMonthRule rule = new EvenMonthRule();

    @Test
    void shouldAcceptPasswordContainingEvenMonth() {
        assertTrue(rule.isValid("February"));
        assertTrue(rule.isValid("I like DECEMBER"));
        assertTrue(rule.isValid("My birthday is in April"));
    }

    @Test
    void shouldRejectOddMonthOrInvalidPassword() {
        assertFalse(rule.isValid("January"));
        assertFalse(rule.isValid("March"));
        assertFalse(rule.isValid("abcdef"));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain the full name of at least one even-numbered month in English.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.MEDIUM, rule.getDifficulty());
    }
}
