package manager;

import model.Room;
import validation.PasswordRule;
import validation.PasswordValidator;
import validation.RuleDifficulty;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Random;

public class RoomPasswordManager {

    private final Map<RuleDifficulty, List<PasswordRule>> rulePools;
    private final Map<Room, PasswordValidator> activeValidators;

    private final Random random;

    public RoomPasswordManager(List<PasswordRule> availableRules) {this(availableRules, new Random());}

    public RoomPasswordManager(List<PasswordRule> availableRules, Random random) {
        if (availableRules == null || availableRules.isEmpty()) throw new IllegalArgumentException("Available rules cannot be empty.");
        if (availableRules.stream().anyMatch(rule -> rule == null)) throw new IllegalArgumentException("Available rules cannot contain null.");
        if (random == null) throw new IllegalArgumentException("Random cannot be null.");

        this.random = random;
        this.rulePools = new EnumMap<>(RuleDifficulty.class);
        this.activeValidators = new HashMap<>();

        for (RuleDifficulty difficulty : RuleDifficulty.values()) rulePools.put(difficulty, new ArrayList<>());
        for (PasswordRule rule : availableRules) rulePools.get(rule.getDifficulty()).add(rule);
    }

    public PasswordValidator startNewLockCycle(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");

        RoomRuleConfig config = RoomRuleConfig.getConfig(room);

        for (RuleDifficulty difficulty : RuleDifficulty.values()) {
            int requiredCount = config.getCount(difficulty);
            int availableCount = rulePools.get(difficulty).size();

            if (requiredCount > availableCount) throw new IllegalStateException("Not enough " + difficulty + " rules for " + room.getClass().getSimpleName() + ". Required: " + requiredCount + ", Available: " + availableCount);
        }

        PasswordValidator validator = new PasswordValidator();

        for (RuleDifficulty difficulty : RuleDifficulty.values()) {
            List<PasswordRule> selectedRules = new ArrayList<>(rulePools.get(difficulty));
            Collections.shuffle(selectedRules, random);

            int requiredCount = config.getCount(difficulty);
            for (int i = 0; i < requiredCount; i++) {
                PasswordRule roomRule = selectedRules.get(i).forRoom(room);
                validator.addRule(roomRule);
            }
        }
        activeValidators.put(room, validator);
        return validator;
    }

    public PasswordValidator getValidator(Room room) {
        PasswordValidator validator = activeValidators.get(room);
        if (validator == null) throw new IllegalStateException("No active lock cycle for this room.");
        return validator;
    }

    public List<PasswordRule> getActiveRules(Room room) {return getValidator(room).getRules();}

    public boolean isPasswordValid(Room room, String password) {return getValidator(room).isValid(password);}

    public boolean hasActiveLockCycle(Room room) {return activeValidators.containsKey(room);}
}
