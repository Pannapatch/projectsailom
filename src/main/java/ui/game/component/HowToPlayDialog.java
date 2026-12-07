package ui.game.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * ปุ่ม "?" และหน้าต่างคู่มือการเล่น 6 หัวข้อ
 * แจ้งผ่าน callback เมื่อเปิดและปิด เพื่อให้หน้าเกมหยุดและเล่นต่อได้
 */
public class HowToPlayDialog extends StackPane {

    /** ฉากหลังมืดที่มีหน้าต่างคู่มือ */
    private final StackPane overlay = new StackPane();
    private final Runnable onOpen;
    private final Runnable onClose;

    /**
     * สร้างอ็อบเจกต์ {@code HowToPlayDialog} ตามค่าที่กำหนด
     *
     * @param onOpen เรียกเมื่อเปิดคู่มือ
     * @param onClose เรียกเมื่อปิดคู่มือ
     */
    public HowToPlayDialog(Runnable onOpen, Runnable onClose) {
        this.onOpen = onOpen;
        this.onClose = onClose;
        setPickOnBounds(false);

        Button helpButton = new Button("?");
        helpButton.setFocusTraversable(false);
        helpButton.setPrefSize(30, 30);
        helpButton.setMinSize(30, 30);
        helpButton.setMaxSize(30, 30);
        helpButton.setStyle(
                "-fx-background-color: rgba(235,242,246,0.24);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: Arial;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-border-color: rgba(255,255,255,0.75);" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;"
        );
        helpButton.setOnMouseEntered(event ->
                helpButton.setStyle(
                        "-fx-background-color: rgba(235,242,246,0.48);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-family: Arial;" +
                                "-fx-font-size: 18px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 50%;" +
                                "-fx-border-color: rgba(255,255,255,0.95);" +
                                "-fx-border-radius: 50%;" +
                                "-fx-border-width: 1;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 0;"
                )
        );
        helpButton.setOnMouseExited(event ->
                helpButton.setStyle(
                        "-fx-background-color: rgba(235,242,246,0.24);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-family: Arial;" +
                                "-fx-font-size: 18px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 50%;" +
                                "-fx-border-color: rgba(255,255,255,0.75);" +
                                "-fx-border-radius: 50%;" +
                                "-fx-border-width: 1;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 0;"
                )
        );

        StackPane.setAlignment(helpButton, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(helpButton, new Insets(0, 24, 22, 0));
        helpButton.setOnAction(event -> open());

        overlay.setVisible(false);
        overlay.setManaged(false);
        overlay.setPickOnBounds(true);
        overlay.setStyle("-fx-background-color: rgba(8, 15, 22, 0.68);");
        overlay.setOnMouseClicked(event -> {
            if (event.getTarget() == overlay) {
                close();
                event.consume();
            }
        });

        overlay.getChildren().add(createDialog());
        getChildren().addAll(helpButton, overlay);
    }

    /**
     * คืนหน้าต่างคู่มือพร้อมเนื้อหาแบบเลื่อนได้
     *
     * @return หน้าต่างคู่มือพร้อมเนื้อหาแบบเลื่อนได้
     */
    private VBox createDialog() {
        Label heading = new Label("HOW TO PLAY");
        heading.setStyle(
                "-fx-font-family: Arial;" +
                        "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #344B5B;" +
                        "-fx-letter-spacing: 2px;"
        );

        Label subtitle = new Label("COMMAND CENTER  //  OPERATION GUIDE");
        subtitle.setStyle(
                "-fx-font-family: Arial;" +
                        "-fx-font-size: 10px;" +
                        "-fx-text-fill: #8495A2;" +
                        "-fx-letter-spacing: 1.5px;"
        );

        Button closeButton = new Button("✕");
        closeButton.setFocusTraversable(false);
        closeButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #71818D;" +
                        "-fx-font-size: 19px;" +
                        "-fx-cursor: hand;"
        );
        closeButton.setOnAction(event -> close());

        VBox titleText = new VBox(6, heading, subtitle);
        StackPane headingArea = new StackPane(titleText, closeButton);
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        VBox content = new VBox(
                15,
                createSection(
                        "01",
                        "MISSION OBJECTIVE",
                        "Your rescue fleet will arrive in 7 minutes. " +
                                "Keep as many crew members alive as possible " +
                                "until the mission timer reaches zero."
                ),
                createSection(
                        "02",
                        "RESTORE ROOM SECURITY",
                        "Select a compartment on the ship map to open " +
                                "its Security Terminal. Each room has its own " +
                                "protection timer. Restore its security before " +
                                "the protection runs out."
                ),
                createSection(
                        "03",
                        "PASSWORD PROTOCOLS",
                        "Create a password that satisfies every rule " +
                                "displayed in the Security Terminal. Submit it " +
                                "when all requirements are fulfilled."
                ),
                createSection(
                        "04",
                        "PROTECTION TIME BONUS",
                        "A successful password submission restores " +
                                "additional protection time equal to 50% of " +
                                "that room's initial protection time."
                ),
                createSection(
                        "05",
                        "SPECIAL ABILITIES",
                        "Veteran Quarters can request crew assistance " +
                                "for an additional 60 seconds of protection. " +
                                "Security Control can complete a signal sequence " +
                                "to gain another 60 seconds."
                ),
                createSection(
                        "06",
                        "SURVIVAL GRADE",
                        "Your final grade depends on how many crew " +
                                "members survive. Save everyone to achieve " +
                                "the highest survival grade."
                )
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;"
        );
        scrollPane.setPrefViewportHeight(390);
        scrollPane.setMaxHeight(430);

        Label closing = new Label("SAVE EVERY CREW MEMBER. SURVIVE UNTIL RESCUE.");
        closing.setWrapText(true);
        closing.setAlignment(Pos.CENTER);
        closing.setStyle(
                "-fx-font-family: Arial;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #657D8D;" +
                        "-fx-letter-spacing: 1px;"
        );

        VBox dialog = new VBox(18, headingArea, scrollPane, closing);
        dialog.setAlignment(Pos.TOP_CENTER);
        dialog.setPadding(new Insets(28, 30, 24, 30));
        dialog.setMaxWidth(590);
        dialog.setMaxHeight(570);
        dialog.setStyle(
                "-fx-background-color: #F4F6F7;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #C6D0D7;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1.2;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 28, 0.2, 0, 8);"
        );

        dialog.setOnMouseClicked(event -> event.consume());
        return dialog;
    }

    /**
     * คืนกล่องเนื้อหาหนึ่งหัวข้อ
     *
     * @param number หมายเลขหัวข้อ
     * @param title ชื่อหัวข้อ
     * @param description คำอธิบาย
     * @return กล่องเนื้อหาหนึ่งหัวข้อ
     */
    private VBox createSection(String number, String title, String description) {
        Label numberLabel = new Label(number);
        numberLabel.setMinWidth(30);
        numberLabel.setAlignment(Pos.CENTER);
        numberLabel.setStyle(
                "-fx-background-color: #DCE5EA;" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: #526B7B;" +
                        "-fx-font-family: Arial;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 5 7 5;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-family: Arial;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #405767;" +
                        "-fx-letter-spacing: 0.8px;"
        );

        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setStyle(
                "-fx-font-family: Arial;" +
                        "-fx-font-size: 11px;" +
                        "-fx-text-fill: #687985;" +
                        "-fx-line-spacing: 3px;"
        );

        VBox text = new VBox(6, titleLabel, descriptionLabel);
        HBox row = new HBox(12, numberLabel, text);
        row.setAlignment(Pos.TOP_LEFT);

        VBox section = new VBox(row);
        section.setPadding(new Insets(12));
        section.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #E0E6EA;" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1;"
        );
        return section;
    }

    /**
     * เปิดคู่มือและเรียก {@code onOpen}
     */
    public void open() {
        if (overlay.isVisible()) return;
        overlay.setManaged(true);
        overlay.setVisible(true);
        overlay.toFront();
        if (onOpen != null) onOpen.run();
    }

    /**
     * ปิดคู่มือและเรียก {@code onClose}
     */
    public void close() {
        if (!overlay.isVisible()) return;
        overlay.setVisible(false);
        overlay.setManaged(false);
        if (onClose != null) onClose.run();
    }

    /**
     * คืนค่า {@code true} ถ้าคู่มือเปิดอยู่
     *
     * @return {@code true} ถ้าคู่มือเปิดอยู่
     */
    public boolean isOpen() {
        return overlay.isVisible();
    }
}
