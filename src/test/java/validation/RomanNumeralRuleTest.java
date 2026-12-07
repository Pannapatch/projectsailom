package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RomanNumeralRuleTest {

    private final RomanNumeralRule rule = new RomanNumeralRule();

    @Test
    void shouldAcceptRomanNumeralsWithProductOf35() {
        assertTrue(rule.isValid("VxVII"));   // 5 * 7 = 35
        assertTrue(rule.isValid("V-VII"));   // 5 * 7 = 35
    }

    @Test
    void shouldRejectIncorrectProduct() {
        assertFalse(rule.isValid("VxV"));    // 5 * 5 = 25
        assertFalse(rule.isValid("XxV"));    // 10 * 5 = 50
    }

    @Test
    void shouldRequireAtLeastTwoRomanNumeralGroups() {
        assertFalse(rule.isValid("XXXV"));   // ค่า 35 แต่มีเพียงหนึ่งกลุ่ม
        assertFalse(rule.isValid("ABC"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Roman numerals in the password must multiply to 35.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.HARD, rule.getDifficulty());
    }
}
