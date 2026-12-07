package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DigitSumRuleTest {

    private final DigitSumRule rule = new DigitSumRule();

    @Test
    void shouldAcceptWhenDigitSumIsDivisibleByFive() {
        assertTrue(rule.isValid("abc23")); // 2 + 3 = 5
        assertTrue(rule.isValid("a140"));  // 1 + 4 + 0 = 5
        assertTrue(rule.isValid("abc0"));  // 0 หาร 5 ลงตัว
    }

    @Test
    void shouldRejectWhenDigitSumIsNotDivisibleByFive() {
        assertFalse(rule.isValid("abc24")); // 2 + 4 = 6
        assertFalse(rule.isValid("abc123")); // 1 + 2 + 3 = 6
    }

    @Test
    void shouldRejectPasswordWithoutDigitsOrNull() {
        assertFalse(rule.isValid("abcdef"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "The sum of all digits in the password must be divisible by 5.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.MEDIUM, rule.getDifficulty());
    }
}
