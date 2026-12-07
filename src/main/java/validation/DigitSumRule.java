package validation;

public class DigitSumRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        int sum = 0;
        boolean hasDigit = false;

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (character >= '0' && character <= '9') {
                sum += character - '0';
                hasDigit = true;
            }
        }

        return hasDigit && sum % 5 == 0;
    }

    @Override
    public String getDescription() {
        return "The sum of all digits in the password must be divisible by 5.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}
