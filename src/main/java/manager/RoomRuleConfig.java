package manager;

import model.*;
import validation.RuleDifficulty;

/** กำหนดจำนวนกฎรหัสผ่านระดับง่าย กลาง และยากที่แต่ละชนิดห้องต้องใช้ในหนึ่งรอบล็อก */
public class RoomRuleConfig {

    /** จำนวนกฎระดับง่าย */
    private final int easyCount;
    /** จำนวนกฎระดับกลาง */
    private final int mediumCount;
    /** จำนวนกฎระดับยาก */
    private final int hardCount;

    /**
     * สร้างอ็อบเจกต์ {@code RoomRuleConfig} ตามค่าที่กำหนด
     *
     * @param easyCount จำนวนกฎระดับง่าย
     * @param mediumCount จำนวนกฎระดับกลาง
     * @param hardCount จำนวนกฎระดับยาก
     * @throws IllegalArgumentException ถ้าจำนวนใดติดลบ
     */
    public RoomRuleConfig(int easyCount, int mediumCount, int hardCount) {
        if (easyCount < 0 || mediumCount < 0 || hardCount < 0) {
            throw new IllegalArgumentException("Rule counts cannot be negative.");
        }
        this.easyCount = easyCount;
        this.mediumCount = mediumCount;
        this.hardCount = hardCount;
    }

    /**
     * คืนจำนวนกฎระดับง่าย
     *
     * @return จำนวนกฎระดับง่าย
     */
    public int getEasyCount() {
        return easyCount;
    }

    /**
     * คืนจำนวนกฎระดับกลาง
     *
     * @return จำนวนกฎระดับกลาง
     */
    public int getMediumCount() {
        return mediumCount;
    }

    /**
     * คืนจำนวนกฎระดับยาก
     *
     * @return จำนวนกฎระดับยาก
     */
    public int getHardCount() {
        return hardCount;
    }

    /**
     * คืนจำนวนกฎของระดับนั้น
     *
     * @param difficulty ระดับความยากที่ต้องการ
     * @return จำนวนกฎของระดับนั้น
     * @throws IllegalArgumentException ถ้าเป็นระดับที่ไม่รู้จัก
     */
    public int getCount(RuleDifficulty difficulty) {
        switch (difficulty) {
            case EASY: return easyCount;
            case MEDIUM: return mediumCount;
            case HARD: return hardCount;
            default: throw new IllegalArgumentException("Unknown rule difficulty.");
        }
    }

    /**
     * คืนค่าการตั้งค่ากฎตามชนิดห้อง เช่น Small Quarters ใช้ 2/1/0 และ Crew Quarters ใช้ 1/1/2
     *
     * @param room ห้องที่ต้องการ
     * @return จำนวนกฎแต่ละระดับของห้องนั้น
     * @throws IllegalArgumentException ถ้าเป็นชนิดห้องที่ไม่รู้จัก
     */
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
