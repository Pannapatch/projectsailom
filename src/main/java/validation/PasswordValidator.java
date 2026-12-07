package validation;

import java.util.ArrayList;
import java.util.List;

public class PasswordValidator {

    private final List<PasswordRule> rules;

    public PasswordValidator() {
        rules = new ArrayList<>();
    }

    public void addRule(PasswordRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null.");
        }

        rules.add(rule);
    }

    public boolean isValid(String password) {
        for (PasswordRule rule : rules) {
            if (!rule.isValid(password)) {
                return false;
            }
        }

        return true;
    }

    public List<PasswordRule> getFailedRules(String password) {
        List<PasswordRule> failedRules = new ArrayList<>();

        for (PasswordRule rule : rules) {
            if (!rule.isValid(password)) {
                failedRules.add(rule);
            }
        }

        return List.copyOf(failedRules);
    }

    public List<PasswordRule> getRules() {
        return List.copyOf(rules);
    }
}
