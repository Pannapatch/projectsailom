
package model;

/**
 * คลาสนามธรรมของห้องบนยาน เก็บจำนวนลูกเรือ เวลาป้องกัน และสถานะของห้อง
 * <p>สถานะเปลี่ยนตามลำดับ {@link RoomStatus#SECURE} -&gt; {@link RoomStatus#CRITICAL}
 * -&gt; {@link RoomStatus#BREACHED} เมื่อเวลาป้องกันหมดและเวลาวิกฤต
 * {@link GameConfig#CRITICAL_DURATION} วินาทีหมดตามลำดับ ห้องที่ BREACHED
 * แล้วจะไม่ถูกฟื้นคืนจนกว่าจะเรียก {@link #reset()}</p>
 * <p>คลาสลูกขยายสถานะเพิ่มเติมได้โดย override {@link #resetAdditionalState()}</p>
 */
public abstract class Room {

    /** ชื่อห้องที่แสดงบนแผนที่ */
    private String name;
    /** จำนวนลูกเรือในห้อง (ต้องมากกว่า 0) */
    private int crewCount;
    /** เวลาป้องกันที่เหลือ หน่วยวินาที */
    private double protectionTime;
    /** เวลาป้องกันเริ่มต้นของห้อง หน่วยวินาที ใช้คำนวณโบนัสและการรีเซ็ต */
    private double initialProtectionTime;
    /** เวลาที่เหลือในสถานะ CRITICAL ก่อนถูกบุกรุก หน่วยวินาที */
    private double criticalTime;
    /** สถานะปัจจุบันของห้อง */
    private RoomStatus status;

    /** ระยะเวลาในสถานะ CRITICAL ก่อนห้องจะ BREACHED (วินาที) */
    private static final double CRITICAL_DURATION =
            GameConfig.CRITICAL_DURATION;

    /**
     * สร้างห้องในสถานะ {@link RoomStatus#SECURE} พร้อมเวลาป้องกันเต็ม
     *
     * @param name ชื่อห้อง ต้องไม่เป็น {@code null} หรือว่าง
     * @param crewCount จำนวนลูกเรือ ต้องมากกว่า 0
     * @param initialProtectionTime เวลาป้องกันเริ่มต้น (วินาที) ต้องมากกว่า 0
     * @throws IllegalArgumentException ถ้าค่าใดค่าหนึ่งไม่ถูกต้อง
     */
    public Room(String name, int crewCount, double initialProtectionTime) {

        setName(name);
        setCrewCount(crewCount);
        setInitialProtectionTime(initialProtectionTime);

        this.protectionTime = initialProtectionTime;
        this.criticalTime = CRITICAL_DURATION;
        this.status = RoomStatus.SECURE;
    }

    /**
     * เพิ่มเวลาป้องกันให้ห้อง รีเซ็ตเวลาวิกฤต และคืนสถานะเป็น SECURE
     * ถ้าห้องถูกบุกรุกแล้ว (BREACHED) จะไม่มีผลใด ๆ
     *
     * @param seconds จำนวนวินาทีที่เพิ่ม ต้องมากกว่า 0
     * @throws IllegalArgumentException ถ้า {@code seconds <= 0}
     */
    public void applyProtection(double seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException(
                    "Protection time must be positive");
        }

        if (status == RoomStatus.BREACHED) {
            return;
        }

        setProtectionTime(getProtectionTime() + seconds);
        setCriticalTime(CRITICAL_DURATION);
        setStatus(RoomStatus.SECURE);
    }

    /**
     * ลดเวลาของห้องตามเวลาที่ผ่านไป และเปลี่ยนสถานะเมื่อเวลาหมด
     * เวลาที่เกินจากช่วง SECURE จะถูกนำไปหักในช่วง CRITICAL ต่อในการเรียกครั้งเดียวกัน
     *
     * @param elapsedSeconds เวลาที่ผ่านไป (วินาที) ต้องไม่ติดลบ
     * @throws IllegalArgumentException ถ้า {@code elapsedSeconds < 0}
     */
    public void update(double elapsedSeconds) {
        if (elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time cannot be negative");
        }

        if (elapsedSeconds == 0 ||
                status == RoomStatus.BREACHED) {
            return;
        }

        double remainingTime = elapsedSeconds;

        if (status == RoomStatus.SECURE) {

            if (remainingTime < protectionTime) {
                protectionTime -= remainingTime;
                return;
            }

            remainingTime -= protectionTime;
            protectionTime = 0;
            status = RoomStatus.CRITICAL;
        }

        if (status == RoomStatus.CRITICAL) {

            if (remainingTime >= criticalTime) {
                criticalTime = 0;
                status = RoomStatus.BREACHED;
            } else {
                criticalTime -= remainingTime;
            }
        }
    }

    // Getters

    /**
     * คืนชื่อห้อง
     *
     * @return ชื่อห้อง
     */
    public String getName() {
        return name;
    }

    /**
     * คืนจำนวนลูกเรือในห้อง
     *
     * @return จำนวนลูกเรือในห้อง
     */
    public int getCrewCount() {
        return crewCount;
    }

    /**
     * คืนเวลาป้องกันที่เหลือ (วินาที)
     *
     * @return เวลาป้องกันที่เหลือ (วินาที)
     */
    public double getProtectionTime() {
        return protectionTime;
    }

    /**
     * คืนเวลาป้องกันเริ่มต้น (วินาที)
     *
     * @return เวลาป้องกันเริ่มต้น (วินาที)
     */
    public double getInitialProtectionTime() {
        return initialProtectionTime;
    }

    /**
     * คืนเวลาวิกฤตที่เหลือ (วินาที)
     *
     * @return เวลาวิกฤตที่เหลือ (วินาที)
     */
    public double getCriticalTime() {
        return criticalTime;
    }

    /**
     * คืนสถานะปัจจุบันของห้อง
     *
     * @return สถานะปัจจุบันของห้อง
     */
    public RoomStatus getStatus() {
        return status;
    }

    // Setters

    /**
     * กำหนดชื่อห้อง
     *
     * @param name ชื่อใหม่ ต้องไม่เป็น {@code null} หรือว่าง
     * @throws IllegalArgumentException ถ้าชื่อเป็น {@code null} หรือว่าง
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Room name cannot be null or blank");
        }

        this.name = name;
    }

    /**
     * กำหนดจำนวนลูกเรือ
     *
     * @param crewCount จำนวนลูกเรือ ต้องมากกว่า 0
     * @throws IllegalArgumentException ถ้า {@code crewCount <= 0}
     */
    public void setCrewCount(int crewCount) {
        if (crewCount <= 0) {
            throw new IllegalArgumentException(
                    "Crew count must be positive");
        }

        this.crewCount = crewCount;
    }

    /**
     * กำหนดเวลาป้องกันที่เหลือ
     *
     * @param protectionTime เวลาป้องกัน (วินาที) ต้องไม่ติดลบ
     * @throws IllegalArgumentException ถ้าค่าติดลบ
     * @throws IllegalStateException ถ้าห้อง BREACHED แล้วและค่าที่กำหนดมากกว่า 0
     */
    public void setProtectionTime(double protectionTime) {
        if (protectionTime < 0) {
            throw new IllegalArgumentException(
                    "Protection time cannot be negative");
        }

        if (status == RoomStatus.BREACHED && protectionTime > 0) {
            throw new IllegalStateException(
                    "Cannot restore a breached room");
        }

        this.protectionTime = protectionTime;
    }

    /**
     * กำหนดเวลาป้องกันเริ่มต้น
     *
     * @param initialProtectionTime เวลาเริ่มต้น (วินาที) ต้องมากกว่า 0
     * @throws IllegalArgumentException ถ้าค่าน้อยกว่าหรือเท่ากับ 0
     */
    public void setInitialProtectionTime(double initialProtectionTime) {
        if (initialProtectionTime <= 0) {
            throw new IllegalArgumentException(
                    "Initial protection time must be positive");
        }

        this.initialProtectionTime = initialProtectionTime;
    }

    /**
     * กำหนดเวลาวิกฤตที่เหลือ
     *
     * @param criticalTime เวลาวิกฤต (วินาที) ต้องไม่ติดลบ
     * @throws IllegalArgumentException ถ้าค่าติดลบ
     */
    public void setCriticalTime(double criticalTime) {
        if (criticalTime < 0) {
            throw new IllegalArgumentException(
                    "Critical time cannot be negative");
        }

        this.criticalTime = criticalTime;
    }

    /**
     * กำหนดสถานะของห้อง โดยตรวจความสอดคล้องกับเวลาที่เหลือ
     *
     * @param status สถานะใหม่ ต้องไม่เป็น {@code null}
     * @throws IllegalArgumentException ถ้า {@code status} เป็น {@code null}
     * @throws IllegalStateException ถ้าพยายามฟื้นห้องที่ BREACHED, ตั้ง SECURE
     *         ขณะเวลาป้องกันเป็น 0 หรือตั้ง CRITICAL ขณะเวลาวิกฤตเป็น 0
     */
    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Room status cannot be null");
        }

        if (this.status == RoomStatus.BREACHED &&
                status != RoomStatus.BREACHED) {
            throw new IllegalStateException(
                    "Cannot restore a breached room");
        }

        if (status == RoomStatus.SECURE && protectionTime <= 0) {
            throw new IllegalStateException(
                    "A secure room must have protection time remaining");
        }

        if (status == RoomStatus.CRITICAL && criticalTime <= 0) {
            throw new IllegalStateException(
                    "A critical room must have critical time remaining");
        }

        this.status = status;
    }
    /**
     * คืนห้องสู่สภาพเริ่มต้นของภารกิจ (เวลาเต็ม สถานะ SECURE) แล้วเรียก {@link #resetAdditionalState()}
     */
    public void reset() {
        protectionTime = initialProtectionTime;
        criticalTime = CRITICAL_DURATION;
        status = RoomStatus.SECURE;

        resetAdditionalState();
    }

    /** จุดขยายให้คลาสลูกรีเซ็ตสถานะเพิ่มเติมของตนเอง ค่าเริ่มต้นไม่ทำอะไร */
    protected void resetAdditionalState(){}
}
