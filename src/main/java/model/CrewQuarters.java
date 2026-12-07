package model;

/**
 * ห้อง Crew Quarters ห้องทั่วไปที่ไม่มีความสามารถพิเศษ
 * จำนวนลูกเรือและเวลาป้องกันมาจาก {@link GameConfig#CREW_QUARTERS_CREW} และ
 * {@link GameConfig#CREW_QUARTERS_PROTECTION}
 */
public class CrewQuarters extends Room {

    /**
     * สร้างห้อง Crew Quarters ด้วยค่าจาก {@link GameConfig}
     */
    public CrewQuarters() {
        super("Crew Quarters", GameConfig.CREW_QUARTERS_CREW, GameConfig.CREW_QUARTERS_PROTECTION);
    }
}
