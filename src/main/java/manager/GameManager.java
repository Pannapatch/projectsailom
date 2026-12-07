package manager;

import model.*;
import validation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameManager {

    private final List<Room> rooms;
    private final RoomPasswordManager roomPasswordManager;

    public GameManager() {
        this(createAvailableRules(), new Random());
    }

    GameManager(List<PasswordRule> availableRules, Random random) {
        rooms = new ArrayList<>();

        rooms.add(new CrewQuarters());
        rooms.add(new VeteranQuarters());
        rooms.add(new SecurityControl());
        rooms.add(new LargeQuarters());
        rooms.add(new SmallQuarters());
        rooms.add(new StorageRoom());
        roomPasswordManager = new RoomPasswordManager(availableRules, random);

        for (Room room : rooms) {roomPasswordManager.startNewLockCycle(room);}
    }

    private static List<PasswordRule> createAvailableRules() {
        return List.of(
                new MinimumLengthRule(),
                new UppercaseRule(),
                new LowercaseRule(),
                new DigitRule(),
                new SpecialCharacterRule(),

                new EvenOddDigitRule(),
                new DigitSumRule(),
                new OddMonthRule(),
                new EvenMonthRule(),
                new CrewCountRule(),
                new RemainingRoomTimeRule(),

                new LeapYearRule(),
                new CountryRule(),
                new ElementSymbolRule(),
                new RomanNumeralRule()
        );
    }

    public void update(double elapsedSeconds) {
        if (elapsedSeconds < 0) throw new IllegalArgumentException("Elapsed time cannot be negative.");
        for (Room room : rooms) room.update(elapsedSeconds);
    }

    public double getPasswordSuccessBonus(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        return room.getInitialProtectionTime() * 0.5;
    }

    public boolean submitPassword(Room room, String password) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        if (room.getStatus() == RoomStatus.BREACHED) return false;
        if (!roomPasswordManager.isPasswordValid(room, password)) return false;

        room.applyProtection(getPasswordSuccessBonus(room));
        roomPasswordManager.startNewLockCycle(room);

        return true;
    }

    public List<PasswordRule> getActiveRules(Room room) {return roomPasswordManager.getActiveRules(room);}

    public boolean isPasswordValid(Room room, String password) {return roomPasswordManager.isPasswordValid(room, password);}

    public void startNewLockCycle(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        if (room.getStatus() == RoomStatus.BREACHED) throw new IllegalStateException("Cannot start a lock cycle for a breached room.");

        roomPasswordManager.startNewLockCycle(room);
    }

    public boolean hasActiveLockCycle(Room room) {return roomPasswordManager.hasActiveLockCycle(room);}

    public int getSurvivingCrewCount() {
        int survivingCrew = 0;
        for (Room room : rooms) {
            if (room.getStatus() != RoomStatus.BREACHED) survivingCrew += room.getCrewCount();
        }
        return survivingCrew;
    }

    public int getTotalCrewCount() {
        return GameConfig.CREW_QUARTERS_CREW + GameConfig.VETERAN_QUARTERS_CREW + GameConfig.SECURITY_CONTROL_CREW + GameConfig.LARGE_QUARTERS_CREW + GameConfig.SMALL_QUARTERS_CREW + GameConfig.STORAGE_ROOM_CREW;
    }

    public int getLostCrewCount() {return getTotalCrewCount() - getSurvivingCrewCount();}

    public List<Room> getRooms() {return List.copyOf(rooms);}

    public SurvivalGrade getSurvivalGrade() {
        boolean everyRoomSurvived = rooms.stream().allMatch(room -> room.getStatus() != RoomStatus.BREACHED);
        boolean everyoneSurvived = getSurvivingCrewCount() == getTotalCrewCount();

        if (everyRoomSurvived && everyoneSurvived) return SurvivalGrade.S;

        int survivors = getSurvivingCrewCount();

        if (survivors >= getTotalCrewCount() * 0.80) return SurvivalGrade.A;
        else if (survivors >= getTotalCrewCount() * 0.50) return SurvivalGrade.B;
        else if (survivors > 0) return SurvivalGrade.C;
        else return SurvivalGrade.F;
    }

    public String getEvaluationMessage() {
        SurvivalGrade grade = getSurvivalGrade();
        return switch (grade) {
            case S -> "PERFECT SURVIVAL : ALL CREW MEMBERS SURVIVED.";
            case A -> "Outstanding performance. Every life saved matters.";
            case B -> "An unacceptable loss of life. You were expected to save more.";
            case C -> "You have disappointed us.";
            case F -> "Only silence remains.";
        };
    }

    public void resetGame() {
        for (Room room : rooms) {
            room.reset();
            roomPasswordManager.startNewLockCycle(room);
        }
    }
}
