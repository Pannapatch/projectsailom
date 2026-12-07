package validation;

import model.Room;

/**
 * สัญญาของกฎรหัสผ่านทุกข้อ ใช้ร่วมกับ {@link PasswordValidator}
 * กฎที่ต้องใช้ข้อมูลของห้อง (เช่น จำนวนลูกเรือ) จะ override {@link #forRoom(Room)}
 */
public interface PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านผ่านกฎนี้หรือไม่
     *
     * @param password รหัสผ่านที่ต้องการตรวจ (อาจเป็น {@code null})
     * @return {@code true} ถ้าผ่านกฎ
     */
    boolean isValid(String password);

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงต่อผู้เล่น
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงต่อผู้เล่น
     */
    String getDescription();

    /**
     * คืนระดับความยากของกฎ ค่าเริ่มต้นคือ {@link RuleDifficulty#MEDIUM}
     *
     * @return ระดับความยากของกฎ ค่าเริ่มต้นคือ {@link RuleDifficulty#MEDIUM}
     */
    default RuleDifficulty getDifficulty() {
        return RuleDifficulty.MEDIUM;
    }

    /**
     * คืนกฎที่พร้อมใช้กับห้องที่กำหนด ค่าเริ่มต้นคืนอินสแตนซ์เดิม
     *
     * @param room ห้องที่กฎจะใช้
     * @return กฎสำหรับห้องนั้น
     */
    default PasswordRule forRoom(Room room) {
        return this;
    }
}