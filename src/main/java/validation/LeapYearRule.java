package validation;

public class LeapYearRule implements PasswordRule {

    @Override
    public boolean isValid(String password) {
        if (password == null || password.length() < 4) {
            return false;
        }

        for (int i = 0; i <= password.length() - 4; i++) {
            String yearText = password.substring(i, i + 4);

            if (yearText.matches("[0-9]{4}")) {
                int year = Integer.parseInt(yearText);

                if (isLeapYear(year)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isLeapYear(int year) {
        return year > 0 && (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0));
    }

    @Override
    public String getDescription() {
        return "Password must contain a leap year.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.HARD;
    }
}
