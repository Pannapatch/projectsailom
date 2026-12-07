package validation;

/**
 * กฎรหัสผ่านระดับ MEDIUM: รหัสผ่านต้องมีชื่อเต็มภาษาอังกฤษของเดือนลำดับคู่ (February, April, June, August, October, December) โดยไม่สนตัวพิมพ์
 */
public class EvenMonthRule implements PasswordRule {

    /** ชื่อเดือนลำดับคู่ที่ยอมรับ */
    private static final String[] EVEN_MONTHS = {
            "February",
            "April",
            "June",
            "August",
            "October",
            "December"
    };

    /**
     * ตรวจว่ารหัสผ่านต้องมีชื่อเต็มภาษาอังกฤษของเดือนลำดับคู่ (February, April, June, August, October, December) โดยไม่สนตัวพิมพ์
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        String lowerCasePassword = password.toLowerCase();

        for (String month : EVEN_MONTHS) {
            if (lowerCasePassword.contains(month.toLowerCase())) {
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
        return "Password must contain the full name of at least one even-numbered month in English.";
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
