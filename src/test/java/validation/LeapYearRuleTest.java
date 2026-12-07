package validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LeapYearRuleTest {

    private final LeapYearRule rule = new LeapYearRule();

    @Test
    void shouldAcceptLeapYears() {
        assertTrue(rule.isValid("Year 2024"));
        assertTrue(rule.isValid("2000"));
    }

    @Test
    void shouldRejectNonLeapYears() {
        assertFalse(rule.isValid("2023"));
        assertFalse(rule.isValid("1900"));
    }

    @Test
    void shouldRejectInvalidYearFormatOrNull() {
        assertFalse(rule.isValid("abc"));
        assertFalse(rule.isValid("123"));
        assertFalse(rule.isValid("0000"));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain a leap year.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.HARD, rule.getDifficulty());
    }
}
