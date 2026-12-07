package validation;

public class OddMonthRule implements PasswordRule {

    private static final String[] ODD_MONTHS = {
            "January",
            "March",
            "May",
            "July",
            "September",
            "November"
    };

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        String lowerCasePassword = password.toLowerCase();

        for (String month : ODD_MONTHS) {
            if (lowerCasePassword.contains(month.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Password must contain the full name of at least one odd-numbered month in English.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}
