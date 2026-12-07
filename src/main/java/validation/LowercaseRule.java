package validation;

public class LowercaseRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        for (int i = 0; i < password.length(); i++) {
            if (Character.isLowerCase(password.charAt(i))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Password must contain at least one lowercase letter.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.EASY;
    }
}
