package model;

/**
 * ห้อง Storage Room ห้องทั่วไปที่ไม่มีความสามารถพิเศษ
 * จำนวนลูกเรือและเวลาป้องกันมาจาก {@link GameConfig#STORAGE_ROOM_CREW} และ
 * {@link GameConfig#STORAGE_ROOM_PROTECTION}
 */
public class StorageRoom extends Room {

    /**
     * สร้างห้อง Storage Room ด้วยค่าจาก {@link GameConfig}
     */
    public StorageRoom() {
        super("Storage Room", GameConfig.STORAGE_ROOM_CREW, GameConfig.STORAGE_ROOM_PROTECTION);
    }
}