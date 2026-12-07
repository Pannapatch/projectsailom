package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ElementSymbolRuleTest {

    private final ElementSymbolRule rule = new ElementSymbolRule();

    @Test
    void shouldAcceptPasswordContainingValidElementSymbol() {
        assertTrue(rule.isValid("Hello")); // He
        assertTrue(rule.isValid("August"));  // Au
        assertTrue(rule.isValid("Cl123")); // Cl
    }

    @Test
    void shouldRejectPasswordWithoutValidElementSymbol() {
        assertFalse(rule.isValid("xyz"));
        assertFalse(rule.isValid("A"));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid(null));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        assertEquals(
                "Password must contain a valid two-letter chemical element symbol.",
                rule.getDescription()
        );
        assertEquals(RuleDifficulty.HARD, rule.getDifficulty());
    }
}
