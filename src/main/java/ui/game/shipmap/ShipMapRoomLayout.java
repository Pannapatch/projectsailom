package ui.game.shipmap;

/**
 * ตำแหน่งและขนาดของการ์ดห้องบนแผนที่ เรียงตามลำดับห้องใน {@code GameManager}
 */
public final class ShipMapRoomLayout {

    /** ป้องกันการสร้างอ็อบเจกต์ของคลาสยูทิลิตี */
    private ShipMapRoomLayout() {}
    /**
     * คืนอาร์เรย์ของ {@code {x, y, width, height}} สำหรับห้องทั้ง 6 ห้อง
     *
     * @return อาร์เรย์ของ {@code {x, y, width, height}} สำหรับห้องทั้ง 6 ห้อง
     */
    public static double[][] getPositions() {
        return new double[][]{
                {65, 215, 220, 130},
                {390, 70, 190, 110},
                {700, 155, 210, 120},
                {690, 360, 210, 120},
                {390, 405, 190, 100},
                {80, 390, 190, 90}
        };
    }
}
