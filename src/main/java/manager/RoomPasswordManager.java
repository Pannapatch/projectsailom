package manager;

import model.Room;
import validation.PasswordRule;
import validation.PasswordValidator;
import validation.RuleDifficulty;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Random;

/**
 * จัดการชุดกฎรหัสผ่านของแต่ละห้อง
 * <p>แบ่งคลังกฎตาม {@link RuleDifficulty} และในแต่ละรอบล็อก (Lock Cycle)
 * จะสุ่มกฎตามจำนวนที่ {@link RoomRuleConfig} กำหนดให้ห้องนั้น แล้วเก็บเป็น
 * {@link PasswordValidator} ของห้อง</p>
 */
public class RoomPasswordManager {

    /** คลังกฎแยกตามระดับความยาก */
    private final Map<RuleDifficulty, List<PasswordRule>> rulePools;
    /** ตัวตรวจรหัสผ่านของรอบปัจจุบันของแต่ละห้อง */
    private final Map<Room, PasswordValidator> activeValidators;

    /** ตัวสุ่มที่ใช้สลับลำดับกฎ */
    private final Random random;

    /**
     * สร้างตัวจัดการกฎด้วยตัวสุ่มใหม่
     *
     * @param availableRules คลังกฎที่ใช้สุ่ม
     * @throws IllegalArgumentException ถ้าคลังกฎว่างหรือมี {@code null}
     */
    public RoomPasswordManager(List<PasswordRule> availableRules) {this(availableRules, new Random());}

    /**
     * สร้างตัวจัดการกฎและจัดกลุ่มกฎตามระดับความยาก
     *
     * @param availableRules คลังกฎที่ใช้สุ่ม
     * @param random ตัวสุ่มที่ใช้สลับลำดับกฎ
     * @throws IllegalArgumentException ถ้าคลังกฎว่าง มี {@code null} หรือ {@code random} เป็น {@code null}
     */
    public RoomPasswordManager(List<PasswordRule> availableRules, Random random) {
        if (availableRules == null || availableRules.isEmpty()) throw new IllegalArgumentException("Available rules cannot be empty.");
        if (availableRules.stream().anyMatch(rule -> rule == null)) throw new IllegalArgumentException("Available rules cannot contain null.");
        if (random == null) throw new IllegalArgumentException("Random cannot be null.");

        this.random = random;
        this.rulePools = new EnumMap<>(RuleDifficulty.class);
        this.activeValidators = new HashMap<>();

        for (RuleDifficulty difficulty : RuleDifficulty.values()) rulePools.put(difficulty, new ArrayList<>());
        for (PasswordRule rule : availableRules) rulePools.get(rule.getDifficulty()).add(rule);
    }

    /**
     * เริ่มรอบล็อกใหม่ของห้อง: สุ่มกฎแต่ละระดับตามจำนวนที่กำหนด เรียก
     * {@link PasswordRule#forRoom(Room)} เพื่อผูกกฎกับห้อง แล้วเก็บไว้เป็นชุดกฎปัจจุบัน
     *
     * @param room ห้องที่ต้องการเริ่มรอบล็อก
     * @return ตัวตรวจรหัสผ่านชุดใหม่ของห้อง
     * @throws IllegalArgumentException ถ้า {@code room} เป็น {@code null} หรือเป็นชนิดห้องที่ไม่รู้จัก
     * @throws IllegalStateException ถ้ากฎในคลังระดับใดมีไม่พอ
     */
    public PasswordValidator startNewLockCycle(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");

        RoomRuleConfig config = RoomRuleConfig.getConfig(room);

        for (RuleDifficulty difficulty : RuleDifficulty.values()) {
            int requiredCount = config.getCount(difficulty);
            int availableCount = rulePools.get(difficulty).size();

            if (requiredCount > availableCount) throw new IllegalStateException("Not enough " + difficulty + " rules for " + room.getClass().getSimpleName() + ". Required: " + requiredCount + ", Available: " + availableCount);
        }

        PasswordValidator validator = new PasswordValidator();

        for (RuleDifficulty difficulty : RuleDifficulty.values()) {
            List<PasswordRule> selectedRules = new ArrayList<>(rulePools.get(difficulty));
            Collections.shuffle(selectedRules, random);

            int requiredCount = config.getCount(difficulty);
            for (int i = 0; i < requiredCount; i++) {
                PasswordRule roomRule = selectedRules.get(i).forRoom(room);
                validator.addRule(roomRule);
            }
        }
        activeValidators.put(room, validator);
        return validator;
    }

    /**
     * คืนตัวตรวจรหัสผ่านของรอบปัจจุบัน
     *
     * @param room ห้องที่ต้องการ
     * @return ตัวตรวจรหัสผ่านของรอบปัจจุบัน
     * @throws IllegalStateException ถ้าห้องยังไม่มีรอบล็อก
     */
    public PasswordValidator getValidator(Room room) {
        PasswordValidator validator = activeValidators.get(room);
        if (validator == null) throw new IllegalStateException("No active lock cycle for this room.");
        return validator;
    }

    /**
     * คืนกฎของรอบปัจจุบันของห้อง
     *
     * @param room ห้องที่ต้องการ
     * @return กฎของรอบปัจจุบันของห้อง
     * @throws IllegalStateException ถ้าห้องยังไม่มีรอบล็อก
     */
    public List<PasswordRule> getActiveRules(Room room) {return getValidator(room).getRules();}

    /**
     * คืนค่า {@code true} ถ้ารหัสผ่านผ่านกฎทุกข้อของห้อง
     *
     * @param room ห้องที่ต้องการตรวจ
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้ารหัสผ่านผ่านกฎทุกข้อของห้อง
     * @throws IllegalStateException ถ้าห้องยังไม่มีรอบล็อก
     */
    public boolean isPasswordValid(Room room, String password) {return getValidator(room).isValid(password);}

    /**
     * คืนค่า {@code true} ถ้าห้องมีรอบล็อกปัจจุบันแล้ว
     *
     * @param room ห้องที่ต้องการตรวจ
     * @return {@code true} ถ้าห้องมีรอบล็อกปัจจุบันแล้ว
     */
    public boolean hasActiveLockCycle(Room room) {return activeValidators.containsKey(room);}
}
