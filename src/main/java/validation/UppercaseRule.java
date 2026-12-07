package validation;

/** กฎรหัสผ่านระดับ EASY: รหัสผ่านต้องมีตัวพิมพ์ใหญ่อย่างน้อย 1 ตัว */
public class UppercaseRule implements PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านต้องมีตัวพิมพ์ใหญ่อย่างน้อย 1 ตัว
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
            if (Character.isUpperCase(password.charAt(i))) {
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
        return "Password must contain at least one uppercase letter.";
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
