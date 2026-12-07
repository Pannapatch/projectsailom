package validation;

/**
 * กฎรหัสผ่านระดับ EASY: รหัสผ่านต้องมีอักขระพิเศษ (ไม่ใช่ตัวอักษร ตัวเลข หรือช่องว่าง) อย่างน้อย 1 ตัว
 */
public class SpecialCharacterRule implements PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านต้องมีอักขระพิเศษ (ไม่ใช่ตัวอักษร ตัวเลข หรือช่องว่าง) อย่างน้อย 1 ตัว
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (!Character.isLetterOrDigit(character) && !Character.isWhitespace(character)) {
                return true;
            }
        }

        return false;
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain at least one special character.";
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
