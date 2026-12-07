package validation;

import model.Room;

public class CrewCountRule implements PasswordRule {

    private final int crewCount;

    public CrewCountRule() {
        this.crewCount = -1;
    }

    private CrewCountRule(int crewCount) {
        this.crewCount = crewCount;
    }

    @Override
    public PasswordRule forRoom(Room room) {
        return new CrewCountRule(room.getCrewCount());
    }

    @Override
    public boolean isValid(String password) {
        if (password == null || crewCount < 0) {
            return false;
        }

        return password.contains(String.valueOf(crewCount));
    }

    @Override
    public String getDescription() {
        return "Password must contain the room's crew count.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}