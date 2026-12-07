package validation;

public class SpecialCharacterRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (!Character.isLetterOrDigit(character) && !Character.isWhitespace(character)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Password must contain at least one special character.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.EASY;
    }
}
