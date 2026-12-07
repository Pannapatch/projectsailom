package validation;

public class DigitRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (character >= '0' && character <= '9') {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Password must contain at least one digit.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.EASY;
    }
}
