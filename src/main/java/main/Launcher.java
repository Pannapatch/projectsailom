package main;

import javafx.application.Application;

/**
 * จุดเริ่มต้นของโปรแกรมที่ใช้รันเกม {@code FINAL MINUTES: THE LAST WIND}
 * แยกออกจาก {@link Main} ซึ่งสืบทอด {@link Application}
 * เพื่อให้รันจากไฟล์ JAR ที่รวมไลบรารี JavaFX ไว้แล้วได้
 */
public final class Launcher {

    /**
     * ป้องกันการสร้างอ็อบเจกต์ เพราะคลาสนี้มีเพียงเมธอด {@code main}
     */
    private Launcher() {
    }

    /**
     * เริ่มแอปพลิเคชัน JavaFX โดยเรียก {@link Main}
     *
     * @param args อาร์กิวเมนต์จากบรรทัดคำสั่ง ส่งต่อให้ JavaFX
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
