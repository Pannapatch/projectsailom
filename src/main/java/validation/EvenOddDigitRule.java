package validation;

public class EvenOddDigitRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        boolean hasEvenDigit = false;
        boolean hasOddDigit = false;

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (character >= '0' && character <= '9') {
                int digit = character - '0';

                if (digit % 2 == 0) {
                    hasEvenDigit = true;
                } else {
                    hasOddDigit = true;
                }
            }
        }

        return hasEvenDigit && hasOddDigit;
    }

    @Override
    public String getDescription() {
        return "Password must contain at least one even digit and one odd digit.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}
