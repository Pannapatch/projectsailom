package manager;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * ควบคุมความเร็วของเวลาในเกม สลับระหว่าง 1x กับ 10x ด้วยปุ่มเดียว
 * ปุ่มจะเปลี่ยนเป็นสีส้มเมื่อเร่งเป็น 10x
 */
public class GameSpeedController {

    /** ตัวคูณความเร็วปัจจุบัน (1.0 หรือ 10.0) */
    private double speed = 1.0;
    /** ปุ่มที่แสดงและสลับความเร็ว */
    private final Button speedButton = new Button();

    /** สร้างปุ่มความเร็วเริ่มต้นที่ 1x */
    public GameSpeedController() {
        speedButton.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        speedButton.setTextFill(javafx.scene.paint.Color.WHITE);
        speedButton.setPadding(new Insets(8, 14, 8, 14));

        updateButton();

        speedButton.setOnAction(event -> toggleSpeed());
    }

    /** สลับความเร็วระหว่าง 1x กับ 10x แล้วอัปเดตปุ่ม */
    private void toggleSpeed() {
        speed = (speed == 1.0) ? 10.0 : 1.0;
        updateButton();
    }

    /** อัปเดตข้อความและสีของปุ่มตามความเร็วปัจจุบัน */
    private void updateButton() {
        speedButton.setText("SPEED: " + (int) speed + "x");
        if (speed == 10.0) {speedButton.setStyle(
                    "-fx-background-color: rgba(145,85,35,0.95);" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: rgba(255,195,110,0.95);" +
                            "-fx-border-radius: 5;" +
                            "-fx-border-width: 1.5;" +
                            "-fx-cursor: hand;"
            );
        } else {speedButton.setStyle(
                    "-fx-background-color: rgba(30,60,80,0.9);" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: rgba(120,190,220,0.8);" +
                            "-fx-border-radius: 5;" +
                            "-fx-border-width: 1;" +
                            "-fx-cursor: hand;"
            );
        }
    }

    /**
     * คืนตัวคูณความเร็วปัจจุบัน
     *
     * @return ตัวคูณความเร็วปัจจุบัน
     */
    public double getSpeed() {
        return speed;
    }
    /**
     * คืนปุ่มสำหรับวางในหน้าจอ
     *
     * @return ปุ่มสำหรับวางในหน้าจอ
     */
    public Button getButton() {
        return speedButton;
    }

    /** คืนความเร็วเป็น 1x เมื่อเริ่มภารกิจใหม่ */
    public void reset() {
        speed = 1.0;
        updateButton();
    }
}
