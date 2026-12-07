package ui.game.shipmap;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import manager.GameManager;
import model.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** แผนผังยานที่วาดตัวยาน ทางเดิน และการ์ดห้อง 6 ใบ ย่อขนาดตามพื้นที่โดยรักษาสัดส่วน */
public final class ShipMapView extends StackPane {

    /** ความกว้างต้นแบบของแผนที่ (พิกเซล) */
    public static final double MAP_WIDTH = 1000;
    /** ความสูงต้นแบบของแผนที่ (พิกเซล) */
    public static final double MAP_HEIGHT = 580;

    private final GameManager gameManager;
    /** ตรวจว่าขณะนี้ห้ามคลิกห้องหรือไม่ */
    private final Supplier<Boolean> interactionBlocked;

    private final Pane drawing = new Pane();
    /** การ์ดห้องทั้งหมด */
    private final List<RoomCardView> roomCards = new ArrayList<>();
    private final Group scaledMap = new Group();
    private final Scale mapScale = new Scale(1, 1, 0, 0);

    /**
     * สร้างอ็อบเจกต์ {@code ShipMapView} ตามค่าที่กำหนด
     *
     * @param gameManager ตัวจัดการเกมที่ให้รายการห้อง
     * @param openRoom เรียกเมื่อผู้เล่นคลิกห้อง
     * @param interactionBlocked คืน {@code true} เมื่อห้ามคลิกห้อง
     * @param timerFormatter แปลงห้องเป็นข้อความเวลา
     */
    public ShipMapView(GameManager gameManager, Consumer<Room> openRoom, Supplier<Boolean> interactionBlocked, Function<Room, String> timerFormatter) {
        this.gameManager = gameManager;
        this.interactionBlocked = interactionBlocked;
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: transparent;");
        configureDrawing();
        ShipMapGeometry.drawOn(drawing);
        addRoomCards(timerFormatter, openRoom);

        scaledMap.getChildren().add(drawing);
        scaledMap.setManaged(false);
        scaledMap.getTransforms().add(mapScale);
        getChildren().add(scaledMap);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        widthProperty().addListener((obs, oldValue, newValue) -> scaleMap());
        heightProperty().addListener((obs, oldValue, newValue) -> scaleMap());
        scaleMap();
    }

    /** กำหนดขนาดพื้นที่วาดให้เท่ากับขนาดต้นแบบ */
    private void configureDrawing() {
        drawing.setPrefSize(MAP_WIDTH, MAP_HEIGHT);
        drawing.setMinSize(MAP_WIDTH, MAP_HEIGHT);
        drawing.setMaxSize(MAP_WIDTH, MAP_HEIGHT);
    }

    /** ย่อแผนที่ให้พอดีพื้นที่ (ไม่ขยายเกิน 1 เท่า) และจัดกึ่งกลาง */
    private void scaleMap() {
        double width = getWidth();
        double height = getHeight();

        if (width <= 0 || height <= 0) return;
        double scale = Math.min(1.0, Math.min(width / MAP_WIDTH, height / MAP_HEIGHT));

        mapScale.setX(scale);
        mapScale.setY(scale);
        scaledMap.setLayoutX((width - MAP_WIDTH * scale) / 2.0);

        scaledMap.setLayoutY((height - MAP_HEIGHT * scale) / 2.0);
    }

    /**
     * สร้างการ์ดห้องตามตำแหน่งใน {@link ShipMapRoomLayout}
     *
     * @param timerFormatter แปลงห้องเป็นข้อความเวลา
     * @param openRoom เรียกเมื่อคลิกห้อง
     */
    private void addRoomCards(
            Function<Room, String> timerFormatter,
            Consumer<Room> openRoom) {

        double[][] positions = ShipMapRoomLayout.getPositions();
        List<Room> rooms = gameManager.getRooms();

        for (int i = 0; i < rooms.size() && i < positions.length; i++) {
            double[] p = positions[i];
            RoomCardView card = new RoomCardView(rooms.get(i),
                    p[0], p[1], p[2], p[3],
                    timerFormatter,
                    null,
                    null,
                    view -> {
                        if (!interactionBlocked.get()) openRoom.accept(view.getRoom());
                    }
            );
            roomCards.add(card);
            drawing.getChildren().add(card);
        }
    }

    /** อัปเดตหน้าตาการ์ดห้องทุกใบตามสถานะล่าสุด */
    public void updateRooms() {roomCards.forEach(RoomCardView::updateAppearance);}

    /**
     * คืนการ์ดของห้องนั้น หรือ {@code null} ถ้าไม่พบ
     *
     * @param room ห้องที่ต้องการ
     * @return การ์ดของห้องนั้น หรือ {@code null} ถ้าไม่พบ
     */
    public RoomCardView getRoomCard(Room room) {
        for (RoomCardView card : roomCards) {
            if (card.getRoom() == room) return card;
        }
        return null;
    }
}
