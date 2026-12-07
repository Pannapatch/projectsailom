package validation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RomanNumeralRule implements PasswordRule {

    private static final Pattern ROMAN_PATTERN =
            Pattern.compile("[IVXLCDM]+");

    private static final int TARGET_PRODUCT = 35;

    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        Matcher matcher = ROMAN_PATTERN.matcher(password);

        int product = 1;
        int count = 0;

        while (matcher.find()) {
            String roman = matcher.group();
            int value = convertRomanToInteger(roman);

            product *= value;
            count++;

            if (product > TARGET_PRODUCT) {
                return false;
            }
        }

        return count >= 2 && product == TARGET_PRODUCT;
    }

    private int convertRomanToInteger(String roman) {
        int total = 0;

        for (int i = 0; i < roman.length(); i++) {
            int current = getRomanValue(roman.charAt(i));

            if (i + 1 < roman.length()) {
                int next = getRomanValue(roman.charAt(i + 1));

                if (current < next) {
                    total -= current;
                } else {
                    total += current;
                }
            } else {
                total += current;
            }
        }

        return total;
    }

    private int getRomanValue(char symbol) {
        switch (symbol) {
            case 'I': return 1;
            case 'V': return 5;
            case 'X': return 10;
            case 'L': return 50;
            case 'C': return 100;
            case 'D': return 500;
            case 'M': return 1000;
            default: return 0;
        }
    }

    @Override
    public String getDescription() {
        return "Roman numerals in the password must multiply to 35.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.HARD;
    }
}
