package model;

/**
 * ห้อง Small Quarters ห้องทั่วไปที่ไม่มีความสามารถพิเศษ
 * จำนวนลูกเรือและเวลาป้องกันมาจาก {@link GameConfig#SMALL_QUARTERS_CREW} และ
 * {@link GameConfig#SMALL_QUARTERS_PROTECTION}
 */
public class SmallQuarters extends Room {

    /**
     * สร้างห้อง Small Quarters ด้วยค่าจาก {@link GameConfig}
     */
    public SmallQuarters() {
        super("Small Quarters", GameConfig.SMALL_QUARTERS_CREW, GameConfig.SMALL_QUARTERS_PROTECTION);
    }
}