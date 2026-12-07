package validation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * กฎรหัสผ่านระดับ HARD: รหัสผ่านต้องมีกลุ่มเลขโรมัน (I V X L C D M ตัวพิมพ์ใหญ่) อย่างน้อย 2 กลุ่ม ที่คูณกันได้ 35 พอดี
 */
public class RomanNumeralRule implements PasswordRule {

    /** รูปแบบสำหรับค้นหากลุ่มอักษรเลขโรมันที่ติดกัน */
    private static final Pattern ROMAN_PATTERN =
            Pattern.compile("[IVXLCDM]+");

    /** ผลคูณเป้าหมายของเลขโรมัน */
    private static final int TARGET_PRODUCT = 35;

    /**
     * ตรวจว่ารหัสผ่านต้องมีกลุ่มเลขโรมัน (I V X L C D M ตัวพิมพ์ใหญ่) อย่างน้อย 2 กลุ่ม ที่คูณกันได้ 35 พอดี
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        Matcher matcher = ROMAN_PATTERN.matcher(password);

        int product = 1;
        int count = 0;

        while (matcher.find()) {
            String roman = matcher.group();
            int value = convertRomanToInteger(roman);

            product *= value;
            count++;

            if (product > TARGET_PRODUCT) {
                return false;
            }
        }

        return count >= 2 && product == TARGET_PRODUCT;
    }

    /**
     * แปลงเลขโรมันเป็นจำนวนเต็ม (รองรับการลบ เช่น IV = 4)
     *
     * @param roman ข้อความเลขโรมัน
     * @return ค่าตัวเลข
     */
    private int convertRomanToInteger(String roman) {
        int total = 0;

        for (int i = 0; i < roman.length(); i++) {
            int current = getRomanValue(roman.charAt(i));

            if (i + 1 < roman.length()) {
                int next = getRomanValue(roman.charAt(i + 1));

                if (current < next) {
                    total -= current;
                } else {
                    total += current;
                }
            } else {
                total += current;
            }
        }

        return total;
    }

    /**
     * คืนค่าของอักษรนั้น หรือ 0 ถ้าไม่ใช่เลขโรมัน
     *
     * @param symbol อักษรเลขโรมันหนึ่งตัว
     * @return ค่าของอักษรนั้น หรือ 0 ถ้าไม่ใช่เลขโรมัน
     */
    private int getRomanValue(char symbol) {
        switch (symbol) {
            case 'I': return 1;
            case 'V': return 5;
            case 'X': return 10;
            case 'L': return 50;
            case 'C': return 100;
            case 'D': return 500;
            case 'M': return 1000;
            default: return 0;
        }
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Roman numerals in the password must multiply to 35.";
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
