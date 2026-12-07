package model;

/**
 * รวมค่าคงที่ของเกม ได้แก่ จำนวนลูกเรือ เวลาป้องกันเริ่มต้น โบนัส คูลดาวน์ และความยาวรหัสผ่านขั้นต่ำ
 */
public final class GameConfig {

    /** ป้องกันการสร้างอ็อบเจกต์ของคลาสค่าคงที่ */
    private GameConfig() {
    }

    // Crew counts
    /** จำนวนลูกเรือของ Crew Quarters */
    public static final int CREW_QUARTERS_CREW = 48;
    /** จำนวนลูกเรือของ Veteran Quarters */
    public static final int VETERAN_QUARTERS_CREW = 24;
    /** จำนวนลูกเรือของ Security Control */
    public static final int SECURITY_CONTROL_CREW = 24;
    /** จำนวนลูกเรือของ Large Quarters */
    public static final int LARGE_QUARTERS_CREW = 24;
    /** จำนวนลูกเรือของ Small Quarters */
    public static final int SMALL_QUARTERS_CREW = 12;
    /** จำนวนลูกเรือของ Storage Room */
    public static final int STORAGE_ROOM_CREW = 18;

    // Initial protection time (seconds)
    /** เวลาป้องกันเริ่มต้นของ Crew Quarters (วินาที) */
    public static final double CREW_QUARTERS_PROTECTION = 240.0;
    /** เวลาป้องกันเริ่มต้นของ Veteran Quarters (วินาที) */
    public static final double VETERAN_QUARTERS_PROTECTION = 240.0;
    /** เวลาป้องกันเริ่มต้นของ Security Control (วินาที) */
    public static final double SECURITY_CONTROL_PROTECTION = 240.0;
    /** เวลาป้องกันเริ่มต้นของ Large Quarters (วินาที) */
    public static final double LARGE_QUARTERS_PROTECTION = 150.0;
    /** เวลาป้องกันเริ่มต้นของ Small Quarters (วินาที) */
    public static final double SMALL_QUARTERS_PROTECTION = 150.0;
    /** เวลาป้องกันเริ่มต้นของ Storage Room (วินาที) */
    public static final double STORAGE_ROOM_PROTECTION = 90.0;

    // Special ability bonuses (seconds)
    /** เวลาที่ได้จาก Crew Assistance ของ Veteran Quarters (วินาที) */
    public static final double VETERAN_ASSISTANCE_BONUS = 60.0;
    /** เวลาที่ได้จากมินิเกมของ Security Control (วินาที) */
    public static final double SECURITY_MINIGAME_BONUS = 60.0;

    // Security Control minigame cooldown (seconds)
    /** คูลดาวน์ของมินิเกม Security Control (วินาที) */
    public static final double SECURITY_MINIGAME_COOLDOWN = 60.0;

    // Critical duration (seconds)
    /** ระยะเวลาในสถานะ CRITICAL ก่อนห้องถูกบุกรุก (วินาที) */
    public static final double CRITICAL_DURATION = 3.0;

    // Password rules
    /**
     * ความยาวรหัสผ่านขั้นต่ำของกฎ {@code MinimumLengthRule}
     */
    public static final int PASSWORD_MINIMUM_LENGTH = 8;
}