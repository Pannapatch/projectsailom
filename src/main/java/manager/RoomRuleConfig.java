package manager;

import model.*;
import validation.RuleDifficulty;

public class RoomRuleConfig {

    private final int easyCount;
    private final int mediumCount;
    private final int hardCount;

    public RoomRuleConfig(int easyCount, int mediumCount, int hardCount) {
        if (easyCount < 0 || mediumCount < 0 || hardCount < 0) {
            throw new IllegalArgumentException("Rule counts cannot be negative.");
        }
        this.easyCount = easyCount;
        this.mediumCount = mediumCount;
        this.hardCount = hardCount;
    }

    public int getEasyCount() {
        return easyCount;
    }

    public int getMediumCount() {
        return mediumCount;
    }

    public int getHardCount() {
        return hardCount;
    }

    public int getCount(RuleDifficulty difficulty) {
        switch (difficulty) {
            case EASY: return easyCount;
            case MEDIUM: return mediumCount;
            case HARD: return hardCount;
            default: throw new IllegalArgumentException("Unknown rule difficulty.");
        }
    }

    public static RoomRuleConfig getConfig(Room room) {
        if (room instanceof SmallQuarters) return new RoomRuleConfig(2, 1, 0);
        if (room instanceof StorageRoom) return new RoomRuleConfig(2, 1, 1);
        if (room instanceof LargeQuarters) return new RoomRuleConfig(2, 1, 1);
        if (room instanceof VeteranQuarters) return new RoomRuleConfig(2, 1, 2);
        if (room instanceof SecurityControl) return new RoomRuleConfig(2, 1, 2);
        if (room instanceof CrewQuarters) return new RoomRuleConfig(1, 1, 2);
        throw new IllegalArgumentException("Unknown room type.");
    }
}
