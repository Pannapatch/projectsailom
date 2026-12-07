package manager;

import model.Room;
import validation.PasswordRule;
import validation.RuleDifficulty;

import java.util.List;

/** มุมมองอ่านอย่างเดียวของกฎรหัสผ่านปัจจุบันของห้องหนึ่ง ใช้สรุปจำนวนกฎตามระดับความยาก */
public class RoomPasswordInfo {

    /** ตัวจัดการเกมที่ใช้อ่านกฎ */
    private final GameManager gameManager;
    /** ห้องที่ต้องการดูข้อมูล */
    private final Room room;
    /** ชื่อห้อง ณ เวลาที่สร้างอ็อบเจกต์ */
    private final String roomName;

    /**
     * สร้างอ็อบเจกต์ {@code RoomPasswordInfo} ตามค่าที่กำหนด
     *
     * @param gameManager ตัวจัดการเกม
     * @param room ห้องที่ต้องการดูข้อมูล
     * @throws IllegalArgumentException ถ้าพารามิเตอร์ใดเป็น {@code null}
     */
    public RoomPasswordInfo(GameManager gameManager, Room room) {
        if (gameManager == null) throw new IllegalArgumentException("GameManager cannot be null.");
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");

        this.gameManager = gameManager;
        this.room = room;
        this.roomName = room.getName();
    }

    /**
     * คืนชื่อห้อง
     *
     * @return ชื่อห้อง
     */
    public String getRoomName() {return roomName;}

    /**
     * คืนสำเนากฎของรอบปัจจุบัน
     *
     * @return สำเนากฎของรอบปัจจุบัน
     */
    public List<PasswordRule> getRules() {return List.copyOf(gameManager.getActiveRules(room));}

    /**
     * คืนกฎของรอบปัจจุบันที่อยู่ในระดับนั้น
     *
     * @param difficulty ระดับความยากที่ต้องการ
     * @return กฎของรอบปัจจุบันที่อยู่ในระดับนั้น
     * @throws IllegalArgumentException ถ้า {@code difficulty} เป็น {@code null}
     */
    public List<PasswordRule> getRulesByDifficulty(RuleDifficulty difficulty) {
        if (difficulty == null) throw new IllegalArgumentException("Difficulty cannot be null.");
        return getRules().stream().filter(rule -> rule.getDifficulty() == difficulty).toList();
    }

    /**
     * คืนจำนวนกฎทั้งหมดของรอบปัจจุบัน
     *
     * @return จำนวนกฎทั้งหมดของรอบปัจจุบัน
     */
    public int getRuleCount() {
        return getRules().size();
    }

    /**
     * คืนจำนวนกฎในระดับนั้น
     *
     * @param difficulty ระดับความยากที่ต้องการ
     * @return จำนวนกฎในระดับนั้น
     * @throws IllegalArgumentException ถ้า {@code difficulty} เป็น {@code null}
     */
    public int getRuleCount(RuleDifficulty difficulty) {
        return getRulesByDifficulty(difficulty).size();
    }
}
