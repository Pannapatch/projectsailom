package validation;

import model.GameConfig;

/**
 * กฎรหัสผ่านระดับ EASY: รหัสผ่านต้องยาวอย่างน้อย {@link GameConfig#PASSWORD_MINIMUM_LENGTH} ตัวอักษร
 */
public class MinimumLengthRule implements PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านต้องยาวอย่างน้อย {@link GameConfig#PASSWORD_MINIMUM_LENGTH} ตัวอักษร
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        return password != null
                && password.length() >= GameConfig.PASSWORD_MINIMUM_LENGTH;
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain at least "
                + GameConfig.PASSWORD_MINIMUM_LENGTH
                + " characters.";
    }

    /**
     * คืนค่า {@link RuleDifficulty#EASY}
     *
     * @return {@link RuleDifficulty#EASY}
     */
    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.EASY;
    }
}