package main;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import manager.AudioManager;
import manager.GameManager;
import ui.game.BlueprintScreen;
import ui.menu.StartScreen;

/**
 * คลาสแอปพลิเคชัน JavaFX หลักของเกม
 * สร้างหน้าต่าง หน้าเริ่มเกม และหน้าศูนย์บัญชาการ ({@link BlueprintScreen})
 * จัดการการเปลี่ยนฉากจากหน้าเริ่มไปหน้าเกม และคืนทรัพยากรเมื่อปิดโปรแกรม
 */
public class Main extends Application {

    /** หน้าเริ่มเกมและเนื้อเรื่อง */
    private StartScreen startScreen;
    /** หน้าศูนย์บัญชาการซึ่งเป็นที่เล่นเกมจริง */
    private BlueprintScreen blueprintScreen;
    /** โหนดรากที่ซ้อนหน้าเริ่มและหน้าเกมไว้ เพื่อทำเอฟเฟกต์เปลี่ยนฉาก */
    private StackPane transitionRoot;

    /**
     * สร้าง {@link GameManager} หน้าจอทั้งหมด และ {@link Scene} ขนาด 1280x720
     * ตั้งค่าให้ทุกปุ่มเล่นเสียงคลิก แสดงหน้าต่างแบบเต็มจอ และเริ่มเพลงเมนู
     *
     * @param stage หน้าต่างหลักที่ JavaFX ส่งมา
     */
    @Override
    public void start(Stage stage) {
        GameManager gameManager = new GameManager();

        blueprintScreen = new BlueprintScreen(gameManager);
        startScreen = new StartScreen(this::transitionToBlueprint);
        transitionRoot = new StackPane();

        transitionRoot.getChildren().addAll(startScreen.getRoot(), blueprintScreen);

        blueprintScreen.setOpacity(0);
        blueprintScreen.setVisible(false);

        Scene scene = new Scene(transitionRoot, 1280, 720);

        scene.addEventFilter(
                ActionEvent.ACTION,
                event -> {
                    if (event.getTarget() instanceof ButtonBase) AudioManager.getInstance().playButtonClick();
                }
        );

        stage.setTitle("FINAL MINUTES: THE LAST WIND");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        AudioManager.getInstance().playMainMenuMusic();
    }

    /**
     * เปลี่ยนจากหน้าเนื้อเรื่องไปหน้าศูนย์บัญชาการด้วยการเฟดและซูม
     * เปลี่ยนเพลงเป็นเพลงแผนที่ และเริ่ม Game Loop เมื่อแอนิเมชันจบ
     */
    private void transitionToBlueprint() {
        AudioManager.getInstance().playTacticalMapMusic();
        blueprintScreen.setVisible(true);
        blueprintScreen.setOpacity(0);
        blueprintScreen.setScaleX(1.025);
        blueprintScreen.setScaleY(1.025);

        FadeTransition storyFade = new FadeTransition(Duration.seconds(2.0), startScreen.getRoot());
        storyFade.setFromValue(1);
        storyFade.setToValue(0);

        FadeTransition blueprintFade = new FadeTransition(Duration.seconds(2.2), blueprintScreen);
        blueprintFade.setFromValue(0);
        blueprintFade.setToValue(1);

        ScaleTransition blueprintZoom = new ScaleTransition(Duration.seconds(2.2), blueprintScreen);
        blueprintZoom.setFromX(1.025);
        blueprintZoom.setFromY(1.025);
        blueprintZoom.setToX(1);
        blueprintZoom.setToY(1);

        ParallelTransition transition = new ParallelTransition(storyFade, blueprintFade, blueprintZoom);

        transition.setOnFinished(event -> {
            startScreen.getRoot().setVisible(false);
            startScreen.getRoot().setMouseTransparent(true);

            blueprintScreen.setOpacity(1);
            blueprintScreen.setScaleX(1);
            blueprintScreen.setScaleY(1);

            blueprintScreen.start();
        });

        transition.play();
    }

    /** หยุดแอนิเมชันของทุกหน้าจอและคืนทรัพยากรเสียงเมื่อปิดโปรแกรม */
    @Override
    public void stop() {
        if (startScreen != null) {
            startScreen.stop();
        }

        if (blueprintScreen != null) {
            blueprintScreen.stop();
        }

        AudioManager.getInstance().dispose();
    }

    /**
     * จุดเริ่มต้นสำรองสำหรับรันคลาสนี้โดยตรง
     *
     * @param args อาร์กิวเมนต์จากบรรทัดคำสั่ง
     */
    public static void main(String[] args) {
        launch(args);
    }
}
