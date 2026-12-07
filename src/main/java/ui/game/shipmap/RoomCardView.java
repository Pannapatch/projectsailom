package ui.game.shipmap;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import model.Room;
import model.RoomStatus;
import manager.AudioManager;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * การ์ดห้องบนแผนผังยาน แสดงชื่อ เวลา จำนวนลูกเรือ และสถานะ
 * สีของการ์ดเปลี่ยนตามสถานะ และเล่นเสียงเมื่อห้องเพิ่งถูกบุกรุก
 */
public final class RoomCardView extends StackPane {

    /** ห้องที่การ์ดนี้แสดง */
    private final Room room;
    private final Rectangle outline;
    private final Label timerLabel = new Label();
    private final Label statusLabel = new Label();

    private final double mapX;
    private final double mapY;
    private final double cardWidth;
    private final double cardHeight;

    /** ฟังก์ชันแปลงห้องเป็นข้อความเวลา */
    private final Function<Room, String> timerFormatter;
    private final DropShadow hoverGlow = new DropShadow();

    private Timeline glowTransition;
    private boolean hovering;
    private RoomStatus lastGlowStatus;
    /** สถานะครั้งก่อน ใช้ตรวจว่าห้องเพิ่งเปลี่ยนเป็น BREACHED หรือไม่ */
    private RoomStatus previousStatus;

    /**
     * สร้างอ็อบเจกต์ {@code RoomCardView} ตามค่าที่กำหนด
     *
     * @param room ห้องที่แสดง
     * @param x ตำแหน่ง x บนแผนที่
     * @param y ตำแหน่ง y บนแผนที่
     * @param width ความกว้างการ์ด
     * @param height ความสูงการ์ด
     * @param timerFormatter แปลงห้องเป็นข้อความเวลา
     * @param onHover เรียกเมื่อเมาส์เข้า (อาจเป็น {@code null})
     * @param onExit เรียกเมื่อเมาส์ออก (อาจเป็น {@code null})
     * @param onClick เรียกเมื่อคลิกการ์ด (อาจเป็น {@code null})
     */
    public RoomCardView(Room room, double x, double y, double width, double height, Function<Room, String> timerFormatter, Consumer<RoomCardView> onHover, Consumer<RoomCardView> onExit, Consumer<RoomCardView> onClick) {
        this.room = room;
        this.mapX = x;
        this.mapY = y;
        this.cardWidth = width;
        this.cardHeight = height;
        this.timerFormatter = timerFormatter;

        outline = new Rectangle(width, height);
        outline.setArcWidth(8);
        outline.setArcHeight(8);
        outline.setStrokeWidth(1.3);

        Label name = new Label(room.getName().toUpperCase(Locale.ROOT));
        name.setTextFill(Color.WHITE);
        name.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        name.setMaxWidth(width - 18);

        timerLabel.setTextFill(Color.WHITE);
        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 23));

        Label crew = new Label(room.getCrewCount() + " CREW MEMBERS");
        crew.setTextFill(Color.rgb(255, 255, 255, 0.94));
        crew.setFont(Font.font("Arial", 9));

        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 8));
        statusLabel.setStyle("-fx-letter-spacing: 1.5px;");

        VBox content = new VBox(5, name, timerLabel, crew, statusLabel);
        content.setAlignment(Pos.CENTER);
        content.setMouseTransparent(true);

        getChildren().addAll(outline, content);
        setLayoutX(x);
        setLayoutY(y);
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        setCursor(Cursor.HAND);
        setPickOnBounds(true);

        hoverGlow.setRadius(0);
        hoverGlow.setSpread(0.18);
        hoverGlow.setColor(Color.TRANSPARENT);
        hoverGlow.setOffsetX(0);
        hoverGlow.setOffsetY(0);
        setEffect(hoverGlow);

        setOnMouseEntered(event -> {
            hovering = true;
            lastGlowStatus = room.getStatus();
            if (onHover != null) onHover.accept(this);
            animateGlow(true);
        });

        setOnMouseExited(event -> {
            hovering = false;
            lastGlowStatus = null;
            if (onExit != null) onExit.accept(this);
            animateGlow(false);
        });

        setOnMouseClicked(event -> {
            event.consume();
            AudioManager.getInstance().playButtonClick();
            if (onClick != null) onClick.accept(this);
        });
        previousStatus = room.getStatus();
        updateAppearance();
    }

    /**
     * คืนห้องที่การ์ดนี้แสดง
     *
     * @return ห้องที่การ์ดนี้แสดง
     */
    public Room getRoom() {
        return room;
    }
    /**
     * คืนตำแหน่ง x บนแผนที่
     *
     * @return ตำแหน่ง x บนแผนที่
     */
    public double getMapX() {
        return mapX;
    }
    /**
     * คืนตำแหน่ง y บนแผนที่
     *
     * @return ตำแหน่ง y บนแผนที่
     */
    public double getMapY() {
        return mapY;
    }
    /**
     * คืนความกว้างการ์ด
     *
     * @return ความกว้างการ์ด
     */
    public double getCardWidth() {
        return cardWidth;
    }
    /**
     * คืนความสูงการ์ด
     *
     * @return ความสูงการ์ด
     */
    public double getCardHeight() {
        return cardHeight;
    }
    /**
     * กำหนด{@code true} เพื่อแสดงแสงเรือง หรือ {@code false} เพื่อซ่อน
     *
     * @param show {@code true} เพื่อแสดงแสงเรือง หรือ {@code false} เพื่อซ่อน
     */
    private void animateGlow(boolean show) {
        if (glowTransition != null) glowTransition.stop();
        Color targetColor = show ? getStatusGlowColor() : Color.TRANSPARENT;
        double targetRadius = show ? 30 : 0;
        glowTransition = new Timeline(
                new KeyFrame(Duration.millis(320),
                        new KeyValue(hoverGlow.colorProperty(), targetColor, Interpolator.EASE_BOTH),
                        new KeyValue(hoverGlow.radiusProperty(), targetRadius, Interpolator.EASE_BOTH)
                )
        );
        glowTransition.play();
    }

    /**
     * คืนสีแสงเรืองตามสถานะห้อง
     *
     * @return สีแสงเรืองตามสถานะห้อง
     */
    private Color getStatusGlowColor() {
        return switch (room.getStatus()) {
            case SECURE -> Color.rgb(145, 190, 155, 0.48);
            case CRITICAL -> Color.rgb(220, 155, 85, 0.42);
            case BREACHED -> Color.rgb(210, 85, 90, 0.42);
        };
    }

    /** เปลี่ยนสีพื้นการ์ดตามสถานะห้อง */
    private void updateBackgroundColor() {
        switch (room.getStatus()) {
            case SECURE -> outline.setFill(Color.rgb(105, 112, 122, 0.70));
            case CRITICAL -> outline.setFill(Color.rgb(166, 105, 48, 0.94));
            case BREACHED -> outline.setFill(Color.rgb(133, 43, 59, 0.97));
        }
    }

    /** อัปเดตสี ข้อความสถานะ และเวลา และเล่นเสียงเมื่อห้องเพิ่งเปลี่ยนเป็น BREACHED */
    public void updateAppearance() {
        RoomStatus status = room.getStatus();
        if (previousStatus != RoomStatus.BREACHED && status == RoomStatus.BREACHED) AudioManager.getInstance().playRoomBreach();
        previousStatus = status;
        switch (status) {
            case SECURE -> {
                outline.setStroke(Color.rgb(190, 225, 245, 0.98));
                timerLabel.setTextFill(Color.WHITE);
                statusLabel.setText("SECURE");
                statusLabel.setTextFill(Color.rgb(220, 240, 255));
            }
            case CRITICAL -> {
                outline.setStroke(Color.rgb(255, 185, 105, 0.98));
                timerLabel.setTextFill(Color.rgb(255, 220, 175));
                statusLabel.setText("CRITICAL");
                statusLabel.setTextFill(Color.rgb(255, 195, 125));
            }
            case BREACHED -> {
                outline.setStroke(Color.rgb(255, 95, 110, 0.98));
                timerLabel.setTextFill(Color.rgb(255, 165, 170));
                statusLabel.setText("BREACHED");
                statusLabel.setTextFill(Color.rgb(255, 125, 140));
            }
        }

        updateBackgroundColor();
        timerLabel.setText(timerFormatter.apply(room));
        if (hovering && status != lastGlowStatus) {
            lastGlowStatus = status;
            animateGlow(true);
        }
    }
}
