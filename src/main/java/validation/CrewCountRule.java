package validation;

import model.Room;

/**
 * กฎรหัสผ่านระดับ MEDIUM: รหัสผ่านต้องมีตัวเลขจำนวนลูกเรือของห้อง
 * อินสแตนซ์ต้นแบบในคลังกฎยังไม่ผูกกับห้อง ต้องเรียก {@link #forRoom(Room)} ก่อนใช้งาน
 */
public class CrewCountRule implements PasswordRule {

    /** จำนวนลูกเรือที่ต้องมีในรหัสผ่าน (-1 หมายถึงยังไม่ผูกกับห้อง) */
    private final int crewCount;

    /** สร้างกฎต้นแบบที่ยังไม่ผูกกับห้อง */
    public CrewCountRule() {
        this.crewCount = -1;
    }

    /**
     * สร้างอ็อบเจกต์ {@code CrewCountRule} ตามค่าที่กำหนด
     *
     * @param crewCount จำนวนลูกเรือของห้อง
     */
    private CrewCountRule(int crewCount) {
        this.crewCount = crewCount;
    }

    /**
     * คืนกฎใหม่ที่ผูกกับจำนวนลูกเรือของห้องนั้น
     *
     * @param room ห้องที่กฎจะใช้
     * @return กฎใหม่ที่ผูกกับจำนวนลูกเรือของห้องนั้น
     */
    @Override
    public PasswordRule forRoom(Room room) {
        return new CrewCountRule(room.getCrewCount());
    }

    /**
     * คืนค่า {@code true} ถ้ารหัสผ่านมีตัวเลขจำนวนลูกเรือ หรือ {@code false} ถ้ายังไม่ผูกกับห้อง
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้ารหัสผ่านมีตัวเลขจำนวนลูกเรือ หรือ {@code false} ถ้ายังไม่ผูกกับห้อง
     */
    @Override
    public boolean isValid(String password) {
        if (password == null || crewCount < 0) {
            return false;
        }

        return password.contains(String.valueOf(crewCount));
    }

    /**
     * คืนคำอธิบายกฎสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain the room's crew count.";
    }

    /**
     * คืนค่า {@link RuleDifficulty#MEDIUM}
     *
     * @return {@link RuleDifficulty#MEDIUM}
     */
    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }
}