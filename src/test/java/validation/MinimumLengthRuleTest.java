package validation;

import org.junit.jupiter.api.Test;

import model.GameConfig;

import static org.junit.jupiter.api.Assertions.*;

class MinimumLengthRuleTest {

    private final MinimumLengthRule rule = new MinimumLengthRule();

    @Test
    void shouldAcceptPasswordAtOrAboveMinimumLength() {
        int minimum = GameConfig.PASSWORD_MINIMUM_LENGTH;

        assertTrue(rule.isValid("a".repeat(minimum)));
        assertTrue(rule.isValid("a".repeat(minimum + 1)));
    }

    @Test
    void shouldRejectPasswordBelowMinimumLengthOrNull() {
        int minimum = GameConfig.PASSWORD_MINIMUM_LENGTH;

        assertFalse(rule.isValid("a".repeat(minimum - 1)));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain at least "
                        + GameConfig.PASSWORD_MINIMUM_LENGTH
                        + " characters.",
                rule.getDescription()
        );

        assertEquals(RuleDifficulty.EASY, rule.getDifficulty());
    }
}
