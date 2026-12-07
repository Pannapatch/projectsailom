package validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordValidatorTest {

    private PasswordRule createRule(boolean result) {
        return new PasswordRule() {
            @Override
            public boolean isValid(String password) {
                return result;
            }

            @Override
            public String getDescription() {
                return "Test rule";
            }
        };
    }

    @Test
    void shouldValidatePasswordOnlyWhenAllRulesPass() {
        PasswordValidator validator = new PasswordValidator();

        validator.addRule(createRule(true));
        validator.addRule(createRule(true));

        assertTrue(validator.isValid("password"));

        validator.addRule(createRule(false));

        assertFalse(validator.isValid("password"));
    }

    @Test
    void shouldReturnFailedRules() {
        PasswordValidator validator = new PasswordValidator();

        PasswordRule passedRule = createRule(true);
        PasswordRule failedRule = createRule(false);

        validator.addRule(passedRule);
        validator.addRule(failedRule);

        assertEquals(
                1,
                validator.getFailedRules("password").size()
        );
        assertSame(
                failedRule,
                validator.getFailedRules("password").get(0)
        );
    }

    @Test
    void shouldReturnTrueWhenNoRulesAreAdded() {
        PasswordValidator validator = new PasswordValidator();

        assertTrue(validator.isValid("password"));
        assertTrue(validator.getFailedRules("password").isEmpty());
    }

    @Test
    void shouldRejectNullRule() {
        PasswordValidator validator = new PasswordValidator();

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.addRule(null)
        );
    }

    @Test
    void shouldReturnUnmodifiableRuleLists() {
        PasswordValidator validator = new PasswordValidator();
        validator.addRule(createRule(true));

        assertThrows(
                UnsupportedOperationException.class,
                () -> validator.getRules().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> validator.getFailedRules("password").clear()
        );
    }
}
