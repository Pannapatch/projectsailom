
package model;

/**
 * ห้อง Veteran Quarters ซึ่งขอความช่วยเหลือจากลูกเรือ (Crew Assistance)
 * เพื่อเพิ่มเวลาป้องกัน {@link GameConfig#VETERAN_ASSISTANCE_BONUS} วินาทีได้หนึ่งครั้งต่อภารกิจ
 */
public class VeteranQuarters extends Room {

    /** บอกว่าใช้ Crew Assistance ไปแล้วหรือยังในภารกิจนี้ */
    private boolean assistanceUsed;

    /**
     * สร้างห้อง Veteran Quarters ด้วยค่าจาก {@link GameConfig}
     */
    public VeteranQuarters() {
        super(
                "Veteran Quarters",
                GameConfig.VETERAN_QUARTERS_CREW,
                GameConfig.VETERAN_QUARTERS_PROTECTION
        );

        this.assistanceUsed = false;
    }

    /** คืนสิทธิ์ใช้ Crew Assistance เมื่อเริ่มภารกิจใหม่ */
    @Override
    protected void resetAdditionalState() {
        assistanceUsed = false;
    }

    /**
     * ใช้ Crew Assistance เพื่อเพิ่มเวลาป้องกัน
     * ไม่มีผลถ้าเคยใช้แล้ว หรือห้องถูกบุกรุกแล้ว
     */
    public void requestAssistance() {
        if (isAssistanceUsed() || getStatus() == RoomStatus.BREACHED) {
            return;
        }

        applyProtection(GameConfig.VETERAN_ASSISTANCE_BONUS);
        setAssistanceUsed(true);
    }

    /**
     * คืนค่า {@code true} ถ้าใช้ Crew Assistance ไปแล้ว
     *
     * @return {@code true} ถ้าใช้ Crew Assistance ไปแล้ว
     */
    public boolean isAssistanceUsed() {
        return assistanceUsed;
    }

    /**
     * กำหนดสถานะการใช้ Crew Assistance
     *
     * @param assistanceUsed {@code true} เมื่อใช้ไปแล้ว
     */
    public void setAssistanceUsed(boolean assistanceUsed) {
        this.assistanceUsed = assistanceUsed;
    }
}