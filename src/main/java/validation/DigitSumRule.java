package validation;

/** กฎรหัสผ่านระดับ MEDIUM: รหัสผ่านต้องมีตัวเลข และผลรวมของตัวเลขทุกตัวต้องหารด้วย 5 ลงตัว */
public class DigitSumRule implements PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านต้องมีตัวเลข และผลรวมของตัวเลขทุกตัวต้องหารด้วย 5 ลงตัว
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        int sum = 0;
        boolean hasDigit = false;

        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);

            if (character >= '0' && character <= '9') {
                sum += character - '0';
                hasDigit = true;
            }
        }

        return hasDigit && sum % 5 == 0;
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "The sum of all digits in the password must be divisible by 5.";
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
