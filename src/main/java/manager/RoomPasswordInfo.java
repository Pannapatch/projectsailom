package manager;

import model.Room;
import validation.PasswordRule;
import validation.RuleDifficulty;

import java.util.List;

public class RoomPasswordInfo {

    private final GameManager gameManager;
    private final Room room;
    private final String roomName;

    public RoomPasswordInfo(GameManager gameManager, Room room) {
        if (gameManager == null) throw new IllegalArgumentException("GameManager cannot be null.");
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");

        this.gameManager = gameManager;
        this.room = room;
        this.roomName = room.getName();
    }

    public String getRoomName() {return roomName;}

    public List<PasswordRule> getRules() {return List.copyOf(gameManager.getActiveRules(room));}

    public List<PasswordRule> getRulesByDifficulty(RuleDifficulty difficulty) {
        if (difficulty == null) throw new IllegalArgumentException("Difficulty cannot be null.");
        return getRules().stream().filter(rule -> rule.getDifficulty() == difficulty).toList();
    }

    public int getRuleCount() {
        return getRules().size();
    }

    public int getRuleCount(RuleDifficulty difficulty) {
        return getRulesByDifficulty(difficulty).size();
    }
}
