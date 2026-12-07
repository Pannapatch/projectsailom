package model;

/**
 * ห้อง Large Quarters ห้องทั่วไปที่ไม่มีความสามารถพิเศษ
 * จำนวนลูกเรือและเวลาป้องกันมาจาก {@link GameConfig#LARGE_QUARTERS_CREW} และ
 * {@link GameConfig#LARGE_QUARTERS_PROTECTION}
 */
public class LargeQuarters extends Room {

    /**
     * สร้างห้อง Large Quarters ด้วยค่าจาก {@link GameConfig}
     */
    public LargeQuarters() {
        super("Large Quarters", GameConfig.LARGE_QUARTERS_CREW, GameConfig.LARGE_QUARTERS_PROTECTION);
    }
}