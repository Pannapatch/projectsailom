
package validation;

import model.Room;
import model.RoomStatus;

/**
 * กฎรหัสผ่านระดับ MEDIUM: รหัสผ่านต้องมีหลักหน่วยของจำนวน "นาที" ที่ห้องเหลืออยู่
 * คำนวณจากเวลาป้องกัน (SECURE) หรือเวลาวิกฤต (CRITICAL) ณ ขณะตรวจ จึงเปลี่ยนไปตามเวลาจริง
 */
public class RemainingRoomTimeRule implements PasswordRule {

    /**
     * ห้องที่กฎผูกอยู่ ({@code null} สำหรับกฎต้นแบบ)
     */
    private final Room room;

    /** สร้างกฎต้นแบบที่ยังไม่ผูกกับห้อง */
    public RemainingRoomTimeRule() {
        this.room = null;
    }

    /**
     * สร้างอ็อบเจกต์ {@code RemainingRoomTimeRule} ตามค่าที่กำหนด
     *
     * @param room ห้องที่กฎผูกอยู่
     */
    private RemainingRoomTimeRule(Room room) {
        this.room = room;
    }

    /**
     * คืนกฎใหม่ที่อ่านเวลาคงเหลือจากห้องนั้น
     *
     * @param room ห้องที่กฎจะใช้
     * @return กฎใหม่ที่อ่านเวลาคงเหลือจากห้องนั้น
     */
    @Override
    public PasswordRule forRoom(Room room) {
        return new RemainingRoomTimeRule(room);
    }

    /**
     * คืนค่า {@code true} ถ้ารหัสผ่านมีหลักหน่วยของนาทีคงเหลือ หรือ {@code false} ถ้ายังไม่ผูกกับห้อง
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้ารหัสผ่านมีหลักหน่วยของนาทีคงเหลือ หรือ {@code false} ถ้ายังไม่ผูกกับห้อง
     */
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

    /**
     * คืนคำอธิบายกฎสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain the last digit of the remaining minutes in this room.";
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
