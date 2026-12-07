package validation;

/** กฎรหัสผ่านระดับ HARD: รหัสผ่านต้องมีตัวเลขติดกัน 4 หลักที่เป็นปีอธิกสุรทิน */
public class LeapYearRule implements PasswordRule {

    /**
     * ตรวจว่ารหัสผ่านต้องมีตัวเลขติดกัน 4 หลักที่เป็นปีอธิกสุรทิน
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null || password.length() < 4) {
            return false;
        }

        for (int i = 0; i <= password.length() - 4; i++) {
            String yearText = password.substring(i, i + 4);

            if (yearText.matches("[0-9]{4}")) {
                int year = Integer.parseInt(yearText);

                if (isLeapYear(year)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * คืนค่า {@code true} ถ้าเป็นปีอธิกสุรทินตามปฏิทินเกรกอเรียน และมากกว่า 0
     *
     * @param year ปีที่ต้องการตรวจ
     * @return {@code true} ถ้าเป็นปีอธิกสุรทินตามปฏิทินเกรกอเรียน และมากกว่า 0
     */
    private boolean isLeapYear(int year) {
        return year > 0 && (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0));
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain a leap year.";
    }

    /**
     * คืนค่า {@link RuleDifficulty#HARD}
     *
     * @return {@link RuleDifficulty#HARD}
     */
    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.HARD;
    }
}
