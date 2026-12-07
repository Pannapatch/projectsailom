package model;

public class SecurityControl extends Room {

    private double miniGameCooldownRemaining;

    public SecurityControl() {
        super(
                "Security Control",
                GameConfig.SECURITY_CONTROL_CREW,
                GameConfig.SECURITY_CONTROL_PROTECTION
        );

        miniGameCooldownRemaining = 0;
    }

    /**
     * เรียกเมื่อผู้เล่นเล่นมินิเกมสำเร็จ
     * คืนค่า true เมื่อได้รับรางวัลสำเร็จ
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
     * นับเวลาคูลดาวน์พร้อมกับเวลาป้องกันห้อง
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

    @Override
    protected void resetAdditionalState() {
        miniGameCooldownRemaining = 0;
    }

    public boolean isMiniGameAvailable() {
        return getStatus() != RoomStatus.BREACHED
                && miniGameCooldownRemaining <= 0;
    }

    public boolean isMiniGameOnCooldown() {
        return getStatus() != RoomStatus.BREACHED
                && miniGameCooldownRemaining > 0;
    }

    public double getMiniGameCooldownRemaining() {
        return miniGameCooldownRemaining;
    }

    @Deprecated
    public boolean isMiniGameCompleted() {
        return isMiniGameOnCooldown();
    }
}