package model;

/**
 * ห้อง Security Control ซึ่งเล่นมินิเกม Signal Routing เพื่อเพิ่มเวลาป้องกัน
 * {@link GameConfig#SECURITY_MINIGAME_BONUS} วินาที แล้วต้องรอคูลดาวน์
 * {@link GameConfig#SECURITY_MINIGAME_COOLDOWN} วินาทีก่อนเล่นได้อีก
 */
public class SecurityControl extends Room {

    /** เวลาคูลดาวน์ของมินิเกมที่เหลือ (วินาที) */
    private double miniGameCooldownRemaining;

    /**
     * สร้างห้อง Security Control ด้วยค่าจาก {@link GameConfig} โดยมินิเกมพร้อมเล่นทันที
     */
    public SecurityControl() {
        super(
                "Security Control",
                GameConfig.SECURITY_CONTROL_CREW,
                GameConfig.SECURITY_CONTROL_PROTECTION
        );

        miniGameCooldownRemaining = 0;
    }

    /**
     * บันทึกว่าผู้เล่นเล่นมินิเกมสำเร็จ เพิ่มเวลาป้องกันและเริ่มคูลดาวน์
     *
     * @return {@code true} ถ้าได้รับรางวัล หรือ {@code false} ถ้ามินิเกมยังไม่พร้อม
     *         (ห้อง BREACHED หรืออยู่ในคูลดาวน์)
     */
    public boolean completeMiniGame() {
        if (!isMiniGameAvailable()) {
            return false;
        }

        applyProtection(GameConfig.SECURITY_MINIGAME_BONUS);
        miniGameCooldownRemaining =
                GameConfig.SECURITY_MINIGAME_COOLDOWN;

        return true;
    }

    /**
     * ลดเวลาของห้องตาม {@link Room#update(double)} และนับคูลดาวน์มินิเกมไปพร้อมกัน
     *
     * @param elapsedSeconds เวลาที่ผ่านไป (วินาที) ต้องไม่ติดลบ
     * @throws IllegalArgumentException ถ้า {@code elapsedSeconds < 0}
     */
    @Override
    public void update(double elapsedSeconds) {
        if (elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time cannot be negative"
            );
        }

        super.update(elapsedSeconds);

        if (miniGameCooldownRemaining > 0) {
            miniGameCooldownRemaining = Math.max(
                    0,
                    miniGameCooldownRemaining - elapsedSeconds
            );
        }
    }

    /** ล้างคูลดาวน์มินิเกมเมื่อเริ่มภารกิจใหม่ */
    @Override
    protected void resetAdditionalState() {
        miniGameCooldownRemaining = 0;
    }

    /**
     * คืนค่า {@code true} ถ้าห้องยังไม่ BREACHED และไม่อยู่ในคูลดาวน์
     *
     * @return {@code true} ถ้าห้องยังไม่ BREACHED และไม่อยู่ในคูลดาวน์
     */
    public boolean isMiniGameAvailable() {
        return getStatus() != RoomStatus.BREACHED
                && miniGameCooldownRemaining <= 0;
    }

    /**
     * คืนค่า {@code true} ถ้าห้องยังไม่ BREACHED และกำลังนับคูลดาวน์
     *
     * @return {@code true} ถ้าห้องยังไม่ BREACHED และกำลังนับคูลดาวน์
     */
    public boolean isMiniGameOnCooldown() {
        return getStatus() != RoomStatus.BREACHED
                && miniGameCooldownRemaining > 0;
    }

    /**
     * คืนเวลาคูลดาวน์ที่เหลือ (วินาที)
     *
     * @return เวลาคูลดาวน์ที่เหลือ (วินาที)
     */
    public double getMiniGameCooldownRemaining() {
        return miniGameCooldownRemaining;
    }

    /**
     * เมธอดเดิมที่คงไว้เพื่อความเข้ากันได้ ให้ผลเหมือน {@link #isMiniGameOnCooldown()}
     *
     * @return {@code true} ถ้ามินิเกมอยู่ในคูลดาวน์
     * @deprecated ใช้ {@link #isMiniGameOnCooldown()} แทน
     */
    @Deprecated
    public boolean isMiniGameCompleted() {
        return isMiniGameOnCooldown();
    }
}