package manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import model.Room;
import validation.PasswordRule;
import validation.RuleDifficulty;

class ManagerTestHelper {

    private ManagerTestHelper() {}

    static List<PasswordRule> createRules() {
        List<PasswordRule> rules = new ArrayList<>();

        rules.add(new TestPasswordRule(RuleDifficulty.EASY));
        rules.add(new TestPasswordRule(RuleDifficulty.EASY));

        rules.add(new TestPasswordRule(RuleDifficulty.MEDIUM));

        rules.add(new TestPasswordRule(RuleDifficulty.HARD));
        rules.add(new TestPasswordRule(RuleDifficulty.HARD));

        return rules;
    }

    static GameManager createGame() {
        return new GameManager(createRules(), new Random(1));
    }

    private static class TestPasswordRule implements PasswordRule {

        private final RuleDifficulty difficulty;

        TestPasswordRule(RuleDifficulty difficulty) {
            this.difficulty = difficulty;
        }

        @Override
        public PasswordRule forRoom(Room room) {
            return this;
        }

        @Override
        public boolean isValid(String password) {
            return true;
        }

        @Override
        public String getDescription() {
            return "Test password rule";
        }

        @Override
        public RuleDifficulty getDifficulty() {
            return difficulty;
        }
    }
}
