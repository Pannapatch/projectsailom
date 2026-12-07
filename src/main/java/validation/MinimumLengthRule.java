package validation;

import model.GameConfig;

public class MinimumLengthRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        return password != null
                && password.length() >= GameConfig.PASSWORD_MINIMUM_LENGTH;
    }

    @Override
    public String getDescription() {
        return "Password must contain at least "
                + GameConfig.PASSWORD_MINIMUM_LENGTH
                + " characters.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.EASY;
    }
}