package validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OddMonthRuleTest {

    private final OddMonthRule rule = new OddMonthRule();

    @Test
    void shouldAcceptPasswordContainingOddMonth() {
        assertTrue(rule.isValid("January"));
        assertTrue(rule.isValid("I was born in MARCH"));
        assertTrue(rule.isValid("My favorite month is September"));
    }

    @Test
    void shouldRejectEvenMonthOrInvalidPassword() {
        assertFalse(rule.isValid("February"));
        assertFalse(rule.isValid("December"));
        assertFalse(rule.isValid("abcdef"));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain the full name of at least one odd-numbered month in English.",
                rule.getDescription()
        );

        assertEquals(RuleDifficulty.MEDIUM, rule.getDifficulty());
    }
}
