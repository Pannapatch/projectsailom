
package validation;

/**
 * ทวีปที่ใช้ใน {@link CountryRule}
 */
public enum Continent {
    /** ทวีปเอเชีย */
    ASIA("Asia"),
    /** ทวีปยุโรป */
    EUROPE("Europe"),
    /** ทวีปแอฟริกา */
    AFRICA("Africa"),
    /** ทวีปอเมริกาเหนือ */
    NORTH_AMERICA("North America"),
    /** ทวีปอเมริกาใต้ */
    SOUTH_AMERICA("South America"),
    /** ทวีปโอเชียเนีย */
    OCEANIA("Oceania"),
    /** ทวีปแอนตาร์กติกา (ไม่มีรายชื่อประเทศ จึงไม่ถูกสุ่ม) */
    ANTARCTICA("Antarctica");

    /** ชื่อทวีปสำหรับแสดงผล */
    private final String displayName;

    /**
     * สร้างอ็อบเจกต์ {@code Continent} ตามค่าที่กำหนด
     *
     * @param displayName ชื่อทวีปสำหรับแสดงผล
     */
    Continent(String displayName) {
        this.displayName = displayName;
    }

    /**
     * คืนชื่อทวีปสำหรับแสดงผล
     *
     * @return ชื่อทวีปสำหรับแสดงผล
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * คืนชื่อทวีปสำหรับแสดงผล
     *
     * @return ชื่อทวีปสำหรับแสดงผล
     */
    @Override
    public String toString() {
        return displayName;
    }
}
