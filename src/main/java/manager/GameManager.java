package manager;

import model.*;
import validation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * ตัวควบคุมตรรกะหลักของเกม
 * <p>สร้างห้องทั้ง 6 ห้อง สร้าง {@link RoomPasswordManager} พร้อมคลังกฎรหัสผ่าน 15 ข้อ
 * ส่งต่อเวลาของ Game Loop ไปยังทุกห้อง ตรวจรหัสผ่านที่ผู้เล่นส่ง
 * และคำนวณจำนวนผู้รอดชีวิตกับระดับผล {@link SurvivalGrade}</p>
 */
public class GameManager {

    /** ห้องทั้งหมดในภารกิจ เรียงตามตำแหน่งบนแผนที่ */
    private final List<Room> rooms;
    /** ตัวจัดการกฎรหัสผ่านของแต่ละห้อง */
    private final RoomPasswordManager roomPasswordManager;

    /** สร้างเกมด้วยคลังกฎมาตรฐาน 15 ข้อ และตัวสุ่มใหม่ แล้วเริ่มรอบล็อกแรกของทุกห้อง */
    public GameManager() {
        this(createAvailableRules(), new Random());
    }

    /**
     * สร้างเกมด้วยคลังกฎและตัวสุ่มที่กำหนด (ใช้ในชุดทดสอบเพื่อควบคุมผลการสุ่ม)
     *
     * @param availableRules คลังกฎรหัสผ่านที่ใช้สุ่ม
     * @param random ตัวสุ่มที่ใช้เลือกกฎ
     * @throws IllegalArgumentException ถ้าคลังกฎว่าง มี {@code null} หรือ {@code random} เป็น {@code null}
     * @throws IllegalStateException ถ้าคลังกฎมีไม่พอตามที่ห้องใดห้องหนึ่งต้องการ
     */
    GameManager(List<PasswordRule> availableRules, Random random) {
        rooms = new ArrayList<>();

        rooms.add(new CrewQuarters());
        rooms.add(new VeteranQuarters());
        rooms.add(new SecurityControl());
        rooms.add(new LargeQuarters());
        rooms.add(new SmallQuarters());
        rooms.add(new StorageRoom());
        roomPasswordManager = new RoomPasswordManager(availableRules, random);

        for (Room room : rooms) {roomPasswordManager.startNewLockCycle(room);}
    }

    /**
     * สร้างคลังกฎรหัสผ่านทั้ง 15 ข้อ (ง่าย 5 กลาง 6 ยาก 4)
     *
     * @return รายการกฎที่แก้ไขไม่ได้
     */
    private static List<PasswordRule> createAvailableRules() {
        return List.of(
                new MinimumLengthRule(),
                new UppercaseRule(),
                new LowercaseRule(),
                new DigitRule(),
                new SpecialCharacterRule(),

                new EvenOddDigitRule(),
                new DigitSumRule(),
                new OddMonthRule(),
                new EvenMonthRule(),
                new CrewCountRule(),
                new RemainingRoomTimeRule(),

                new LeapYearRule(),
                new CountryRule(),
                new ElementSymbolRule(),
                new RomanNumeralRule()
        );
    }

    /**
     * ส่งต่อเวลาที่ผ่านไปให้ทุกห้องอัปเดตเวลาและสถานะ
     *
     * @param elapsedSeconds เวลาที่ผ่านไปในเกม (วินาที) ต้องไม่ติดลบ
     * @throws IllegalArgumentException ถ้า {@code elapsedSeconds < 0}
     */
    public void update(double elapsedSeconds) {
        if (elapsedSeconds < 0) throw new IllegalArgumentException("Elapsed time cannot be negative.");
        for (Room room : rooms) room.update(elapsedSeconds);
    }

    /**
     * คำนวณโบนัสเวลาเมื่อส่งรหัสผ่านสำเร็จ เท่ากับ 50% ของเวลาป้องกันเริ่มต้นของห้อง
     *
     * @param room ห้องที่ต้องการทราบโบนัส
     * @return โบนัสเวลา (วินาที)
     * @throws IllegalArgumentException ถ้า {@code room} เป็น {@code null} หรือไม่อยู่ในเกมนี้
     */
    public double getPasswordSuccessBonus(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        return room.getInitialProtectionTime() * 0.5;
    }

    /**
     * ตรวจรหัสผ่านที่ผู้เล่นส่งกับกฎของรอบปัจจุบัน
     * ถ้าผ่านทุกกฎ จะเพิ่มเวลาป้องกันตาม {@link #getPasswordSuccessBonus(Room)} และสุ่มกฎชุดใหม่
     *
     * @param room ห้องที่ส่งรหัสผ่าน
     * @param password รหัสผ่านที่ผู้เล่นพิมพ์
     * @return {@code true} ถ้ารหัสผ่านถูกต้องและได้รับโบนัส หรือ {@code false} ถ้าไม่ผ่านหรือห้อง BREACHED แล้ว
     * @throws IllegalArgumentException ถ้า {@code room} เป็น {@code null} หรือไม่อยู่ในเกมนี้
     */
    public boolean submitPassword(Room room, String password) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        if (room.getStatus() == RoomStatus.BREACHED) return false;
        if (!roomPasswordManager.isPasswordValid(room, password)) return false;

        room.applyProtection(getPasswordSuccessBonus(room));
        roomPasswordManager.startNewLockCycle(room);

        return true;
    }

    /**
     * คืนกฎของรอบล็อกปัจจุบันของห้อง
     *
     * @param room ห้องที่ต้องการดูกฎ
     * @return กฎของรอบล็อกปัจจุบันของห้อง
     * @throws IllegalStateException ถ้าห้องยังไม่มีรอบล็อก
     */
    public List<PasswordRule> getActiveRules(Room room) {return roomPasswordManager.getActiveRules(room);}

    /**
     * ตรวจว่ารหัสผ่านผ่านกฎทุกข้อของห้องหรือไม่ โดยไม่ให้โบนัส
     *
     * @param room ห้องที่ต้องการตรวจ
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎทุกข้อ
     * @throws IllegalStateException ถ้าห้องยังไม่มีรอบล็อก
     */
    public boolean isPasswordValid(Room room, String password) {return roomPasswordManager.isPasswordValid(room, password);}

    /**
     * สุ่มกฎชุดใหม่ให้ห้อง
     *
     * @param room ห้องที่ต้องการเริ่มรอบล็อกใหม่
     * @throws IllegalArgumentException ถ้า {@code room} เป็น {@code null} หรือไม่อยู่ในเกมนี้
     * @throws IllegalStateException ถ้าห้อง BREACHED แล้ว
     */
    public void startNewLockCycle(Room room) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null.");
        if (!rooms.contains(room)) throw new IllegalArgumentException("Room does not belong to this game.");
        if (room.getStatus() == RoomStatus.BREACHED) throw new IllegalStateException("Cannot start a lock cycle for a breached room.");

        roomPasswordManager.startNewLockCycle(room);
    }

    /**
     * คืนค่า {@code true} ถ้าห้องมีชุดกฎของรอบปัจจุบันแล้ว
     *
     * @param room ห้องที่ต้องการตรวจ
     * @return {@code true} ถ้าห้องมีชุดกฎของรอบปัจจุบันแล้ว
     */
    public boolean hasActiveLockCycle(Room room) {return roomPasswordManager.hasActiveLockCycle(room);}

    /**
     * คืนจำนวนลูกเรือรอดชีวิต (ผลรวมลูกเรือของห้องที่ยังไม่ BREACHED)
     *
     * @return จำนวนลูกเรือรอดชีวิต (ผลรวมลูกเรือของห้องที่ยังไม่ BREACHED)
     */
    public int getSurvivingCrewCount() {
        int survivingCrew = 0;
        for (Room room : rooms) {
            if (room.getStatus() != RoomStatus.BREACHED) survivingCrew += room.getCrewCount();
        }
        return survivingCrew;
    }

    /**
     * คืนจำนวนลูกเรือทั้งหมดบนยาน (150 คน)
     *
     * @return จำนวนลูกเรือทั้งหมดบนยาน (150 คน)
     */
    public int getTotalCrewCount() {
        return GameConfig.CREW_QUARTERS_CREW + GameConfig.VETERAN_QUARTERS_CREW + GameConfig.SECURITY_CONTROL_CREW + GameConfig.LARGE_QUARTERS_CREW + GameConfig.SMALL_QUARTERS_CREW + GameConfig.STORAGE_ROOM_CREW;
    }

    /**
     * คืนจำนวนลูกเรือที่สูญหาย
     *
     * @return จำนวนลูกเรือที่สูญหาย
     */
    public int getLostCrewCount() {return getTotalCrewCount() - getSurvivingCrewCount();}

    /**
     * คืนสำเนารายการห้องที่แก้ไขไม่ได้
     *
     * @return สำเนารายการห้องที่แก้ไขไม่ได้
     */
    public List<Room> getRooms() {return List.copyOf(rooms);}

    /**
     * จัดระดับผลจากจำนวนผู้รอดชีวิต: S รอดครบ, A อย่างน้อย 80%,
     * B อย่างน้อย 50%, C มีผู้รอดอย่างน้อย 1 คน, F ไม่มีผู้รอด
     *
     * @return ระดับผลของภารกิจ
     */
    public SurvivalGrade getSurvivalGrade() {
        boolean everyRoomSurvived = rooms.stream().allMatch(room -> room.getStatus() != RoomStatus.BREACHED);
        boolean everyoneSurvived = getSurvivingCrewCount() == getTotalCrewCount();

        if (everyRoomSurvived && everyoneSurvived) return SurvivalGrade.S;

        int survivors = getSurvivingCrewCount();

        if (survivors >= getTotalCrewCount() * 0.80) return SurvivalGrade.A;
        else if (survivors >= getTotalCrewCount() * 0.50) return SurvivalGrade.B;
        else if (survivors > 0) return SurvivalGrade.C;
        else return SurvivalGrade.F;
    }

    /**
     * คืนข้อความประเมินที่สอดคล้องกับระดับผล
     *
     * @return ข้อความประเมินที่สอดคล้องกับระดับผล
     */
    public String getEvaluationMessage() {
        SurvivalGrade grade = getSurvivalGrade();
        return switch (grade) {
            case S -> "PERFECT SURVIVAL : ALL CREW MEMBERS SURVIVED.";
            case A -> "Outstanding performance. Every life saved matters.";
            case B -> "An unacceptable loss of life. You were expected to save more.";
            case C -> "You have disappointed us.";
            case F -> "Only silence remains.";
        };
    }

    /** รีเซ็ตทุกห้องสู่สภาพเริ่มต้นและสุ่มกฎชุดใหม่ เพื่อเริ่มภารกิจใหม่ */
    public void resetGame() {
        for (Room room : rooms) {
            room.reset();
            roomPasswordManager.startNewLockCycle(room);
        }
    }
}
