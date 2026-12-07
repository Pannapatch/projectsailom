package validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EvenOddDigitRuleTest {

    private final EvenOddDigitRule rule = new EvenOddDigitRule();

    @Test
    void shouldAcceptPasswordContainingBothEvenAndOddDigits() {
        assertTrue(rule.isValid("a2b3"));
        assertTrue(rule.isValid("024681"));
    }

    @Test
    void shouldRejectPasswordContainingOnlyEvenOrOddDigits() {
        assertFalse(rule.isValid("24680"));
        assertFalse(rule.isValid("13579"));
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
                "Password must contain at least one even digit and one odd digit.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.MEDIUM, rule.getDifficulty());
    }
}
