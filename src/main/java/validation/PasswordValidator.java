package validation;

import java.util.ArrayList;
import java.util.List;

/** รวมกฎรหัสผ่านหลายข้อ และตรวจว่ารหัสผ่านผ่านกฎทุกข้อหรือไม่ */
public class PasswordValidator {

    /** กฎทั้งหมดของตัวตรวจนี้ */
    private final List<PasswordRule> rules;

    /** สร้างตัวตรวจที่ยังไม่มีกฎ */
    public PasswordValidator() {
        rules = new ArrayList<>();
    }

    /**
     * กำหนดกฎที่ต้องการเพิ่ม
     *
     * @param rule กฎที่ต้องการเพิ่ม
     * @throws IllegalArgumentException ถ้า {@code rule} เป็น {@code null}
     */
    public void addRule(PasswordRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null.");
        }

        rules.add(rule);
    }

    /**
     * คืนค่า {@code true} ถ้าผ่านกฎทุกข้อ
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎทุกข้อ
     */
    public boolean isValid(String password) {
        for (PasswordRule rule : rules) {
            if (!rule.isValid(password)) {
                return false;
            }
        }

        return true;
    }

    /**
     * คืนรายการกฎที่ไม่ผ่าน (แก้ไขไม่ได้)
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return รายการกฎที่ไม่ผ่าน (แก้ไขไม่ได้)
     */
    public List<PasswordRule> getFailedRules(String password) {
        List<PasswordRule> failedRules = new ArrayList<>();

        for (PasswordRule rule : rules) {
            if (!rule.isValid(password)) {
                failedRules.add(rule);
            }
        }

        return List.copyOf(failedRules);
    }

    /**
     * คืนสำเนารายการกฎทั้งหมด (แก้ไขไม่ได้)
     *
     * @return สำเนารายการกฎทั้งหมด (แก้ไขไม่ได้)
     */
    public List<PasswordRule> getRules() {
        return List.copyOf(rules);
    }
}
