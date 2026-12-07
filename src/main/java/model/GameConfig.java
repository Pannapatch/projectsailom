package model;

public final class GameConfig {

    private GameConfig() {
    }

    // Crew counts
    public static final int CREW_QUARTERS_CREW = 48;
    public static final int VETERAN_QUARTERS_CREW = 24;
    public static final int SECURITY_CONTROL_CREW = 24;
    public static final int LARGE_QUARTERS_CREW = 24;
    public static final int SMALL_QUARTERS_CREW = 12;
    public static final int STORAGE_ROOM_CREW = 18;

    // Initial protection time (seconds)
    public static final double CREW_QUARTERS_PROTECTION = 240.0;
    public static final double VETERAN_QUARTERS_PROTECTION = 240.0;
    public static final double SECURITY_CONTROL_PROTECTION = 240.0;
    public static final double LARGE_QUARTERS_PROTECTION = 150.0;
    public static final double SMALL_QUARTERS_PROTECTION = 150.0;
    public static final double STORAGE_ROOM_PROTECTION = 90.0;

    // Special ability bonuses (seconds)
    public static final double VETERAN_ASSISTANCE_BONUS = 60.0;
    public static final double SECURITY_MINIGAME_BONUS = 60.0;

    // Security Control minigame cooldown (seconds)
    public static final double SECURITY_MINIGAME_COOLDOWN = 60.0;

    // Critical duration (seconds)
    public static final double CRITICAL_DURATION = 3.0;

    // Password rules
    public static final int PASSWORD_MINIMUM_LENGTH = 8;
}