package ui.menu;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import ui.component.MeteorField;
import ui.component.SpaceBackground;

/**
 * หน้าเริ่มเกม แสดงชื่อเกมและปุ่ม START GAME แล้วต่อด้วยหน้าเนื้อเรื่อง {@link StoryScreen}
 */
public class StartScreen {

    /** โหนดรากของหน้าจอ */
    private final StackPane root = new StackPane();
    /** เรียกเมื่อเนื้อเรื่องจบ */
    private final Runnable onStoryComplete;
    private final SpaceBackground background;
    private final Pane meteorLayer = new Pane();
    private final MeteorField meteorField;
    /** หน้าเนื้อเรื่อง */
    private final StoryScreen storyScreen;
    private VBox startContent;
    private Button startButton;
    /** ป้องกันการกดเริ่มซ้ำ */
    private boolean starting = false;

    /**
     * สร้างอ็อบเจกต์ {@code StartScreen} ตามค่าที่กำหนด
     *
     * @param onStoryComplete เรียกเมื่อผู้เล่นอ่านเนื้อเรื่องจบ
     */
    public StartScreen(Runnable onStoryComplete) {
        this.onStoryComplete = onStoryComplete;

        background = new SpaceBackground("/images/space_background.jpg");
        meteorField = new MeteorField(meteorLayer);
        storyScreen = new StoryScreen();

        createScreen();
        meteorField.start();
        storyScreen.setOnFinished(() -> {if (this.onStoryComplete != null) this.onStoryComplete.run();});
    }

    /** ซ้อนฉากหลัง อุกกาบาต เนื้อหาหน้าเริ่ม และหน้าเนื้อเรื่อง */
    private void createScreen() {
        root.setPrefSize(1200, 750);
        root.getChildren().add(background);

        meteorLayer.setMouseTransparent(true);
        root.getChildren().add(meteorLayer);

        createStartContent();

        storyScreen.prefWidthProperty().bind(root.widthProperty());
        storyScreen.prefHeightProperty().bind(root.heightProperty());

        root.getChildren().add(storyScreen);
    }

    /** สร้างชื่อเกม คำบรรยาย และปุ่ม START GAME */
    private void createStartContent() {
        Label title = new Label("FINAL MINUTES");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 55));
        title.setStyle("-fx-letter-spacing: 5px;");

        Label subtitle = new Label("THE LAST WIND");
        subtitle.setTextFill(Color.rgb(215, 220, 230, 0.8));
        subtitle.setFont(Font.font("Arial", FontWeight.LIGHT, 18));
        subtitle.setStyle("-fx-letter-spacing: 8px;");

        Label systemText = new Label("INTERSTELLAR VESSEL  -  EMERGENCY SYSTEM");
        systemText.setTextFill(Color.rgb(190, 195, 210, 0.55));
        systemText.setFont(Font.font("Arial", 10));

        startButton = new Button("START GAME");

        styleStartButton();

        startButton.setOnAction(event -> beginStory());

        VBox titleGroup = new VBox(12, title, subtitle);
        titleGroup.setAlignment(Pos.CENTER);

        VBox buttonGroup = new VBox(18, startButton, systemText);
        buttonGroup.setAlignment(Pos.CENTER);

        startContent = new VBox(75, titleGroup, buttonGroup);
        startContent.setAlignment(Pos.CENTER);

        StackPane.setAlignment(startContent, Pos.CENTER);
        root.getChildren().add(startContent);
    }

    /** ตกแต่งปุ่ม START GAME */
    private void styleStartButton() {
        startButton.setTextFill(Color.WHITE);
        startButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        startButton.setPadding(new Insets(14, 48, 14, 48));
        startButton.setBackground(javafx.scene.layout.Background.EMPTY);
        startButton.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                Color.rgb(230, 235, 245, 0.75),
                javafx.scene.layout.BorderStrokeStyle.SOLID,
                javafx.scene.layout.CornerRadii.EMPTY,
                new javafx.scene.layout.BorderWidths(1)
        )));
        startButton.setStyle("-fx-background-color: rgba(255,255,255,0.035);" + "-fx-cursor: hand;");
        startButton.setOnMouseEntered(event -> startButton.setStyle("-fx-background-color: rgba(255,255,255,0.15);" + "-fx-cursor: hand;"));
        startButton.setOnMouseExited(event -> startButton.setStyle("-fx-background-color: rgba(255,255,255,0.035);" + "-fx-cursor: hand;"));
    }

    /** ซ่อนหน้าเริ่มด้วยแอนิเมชันแล้วเริ่มหน้าเนื้อเรื่อง */
    private void beginStory() {
        if (starting) return;
        starting = true;
        startButton.setDisable(true);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(0.25), startButton);
        scale.setToX(1.08);
        scale.setToY(1.08);

        FadeTransition buttonFade = new FadeTransition(Duration.seconds(0.4), startButton);
        buttonFade.setToValue(0);

        ParallelTransition buttonAnimation = new ParallelTransition(scale, buttonFade);

        FadeTransition contentFade = new FadeTransition(Duration.seconds(0.7), startContent);
        contentFade.setToValue(0);

        ParallelTransition transition = new ParallelTransition(buttonAnimation, contentFade);

        transition.setOnFinished(event -> {startContent.setVisible(false);storyScreen.start();});
        transition.play();
    }

    /**
     * คืนโหนดรากของหน้าจอ
     *
     * @return โหนดรากของหน้าจอ
     */
    public StackPane getRoot() {return root;}

    /** หยุดแอนิเมชันอุกกาบาตและฉากหลัง */
    public void stop() {
        meteorField.stop();
        background.stopAnimations();
    }
}
