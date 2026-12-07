
package validation;

import model.Room;
import model.RoomStatus;

public class RemainingRoomTimeRule implements PasswordRule {

    private final Room room;

    public RemainingRoomTimeRule() {
        this.room = null;
    }

    private RemainingRoomTimeRule(Room room) {
        this.room = room;
    }

    @Override
    public PasswordRule forRoom(Room room) {
        return new RemainingRoomTimeRule(room);
    }

    @Override
    public boolean isValid(String password) {
        if (password == null || room == null) {
            return false;
        }

        double remainingSeconds;

        if (room.getStatus() == RoomStatus.SECURE) {
            remainingSeconds = room.getProtectionTime();
        } else if (room.getStatus() == RoomStatus.CRITICAL) {
            remainingSeconds = room.getCriticalTime();
        } else {
            remainingSeconds = 0;
        }

        int remainingMinutes = (int) (Math.max(0, remainingSeconds) / 60);

        int requiredMinuteDigit = remainingMinutes % 10;

        return password.contains(String.valueOf(requiredMinuteDigit));
    }

    @Override
    public String getDescription() {
        return "Password must contain the last digit of the remaining minutes in this room.";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}
