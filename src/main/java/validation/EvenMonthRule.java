package validation;

public class EvenMonthRule implements PasswordRule {

    private static final String[] EVEN_MONTHS = {
            "February",
            "April",
            "June",
            "August",
            "October",
            "December"
    };

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        String lowerCasePassword = password.toLowerCase();

        for (String month : EVEN_MONTHS) {
            if (lowerCasePassword.contains(month.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Password must contain the full name of at least one even-numbered month in English.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}
