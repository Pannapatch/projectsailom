package validation;

import model.Room;

public interface PasswordRule {

    boolean isValid(String password);

    String getDescription();

    default RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }

    default PasswordRule forRoom(Room room) {
        return this;
    }
}