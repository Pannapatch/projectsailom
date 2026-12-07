
package ui.component;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * ฉากหลังอวกาศที่ประกอบด้วยภาพพื้นหลัง เนบิวลา ดาวกะพริบ และขอบมืด พร้อมแอนิเมชันเคลื่อนไหวช้า ๆ
 */
public class SpaceBackground extends Pane {

    private final Random random = new Random();
    /** แอนิเมชันทั้งหมด เพื่อหยุดได้ภายหลัง */
    private final List<Animation> animations = new ArrayList<>();
    /** ใช้รูปแบบหน้าแผนที่ (ซูมและอิ่มตัวสีมากขึ้น) หรือไม่ */
    private final boolean blueprintStyle;

    private ImageView background;
    private ColorAdjust backgroundLight;

    /**
     * สร้างฉากหลังด้วยภาพยานแบบปกติ
     *
     * @throws IllegalArgumentException ถ้าไม่พบไฟล์ภาพ
     */
    public SpaceBackground() {
        this("/images/ship_background.jpg", false);
    }

    /**
     * สร้างอ็อบเจกต์ {@code SpaceBackground} ตามค่าที่กำหนด
     *
     * @param imagePath พาธภาพพื้นหลังใน resources
     * @throws IllegalArgumentException ถ้าไม่พบไฟล์ภาพ
     */
    public SpaceBackground(String imagePath) {
        this(imagePath, false);
    }

    /**
     * สร้างอ็อบเจกต์ {@code SpaceBackground} ตามค่าที่กำหนด
     *
     * @param blueprintStyle {@code true} สำหรับรูปแบบหน้าแผนที่
     * @throws IllegalArgumentException ถ้าไม่พบไฟล์ภาพ
     */
    public SpaceBackground(boolean blueprintStyle) {
        this("/images/ship_background.jpg", blueprintStyle);
    }

    /**
     * สร้างอ็อบเจกต์ {@code SpaceBackground} ตามค่าที่กำหนด
     *
     * @param imagePath พาธภาพพื้นหลัง
     * @param blueprintStyle {@code true} สำหรับรูปแบบหน้าแผนที่
     * @throws IllegalArgumentException ถ้าไม่พบไฟล์ภาพ
     */
    private SpaceBackground(String imagePath, boolean blueprintStyle) {
        this.blueprintStyle = blueprintStyle;

        setPickOnBounds(false);

        createBackgroundImage(imagePath);
        createNebula();
        createStars();
        createVignette();
        startBackgroundAnimations();
    }

    /**
     * กำหนดพาธภาพพื้นหลัง
     *
     * @param imagePath พาธภาพพื้นหลัง
     * @throws IllegalArgumentException ถ้าไม่พบไฟล์ภาพ
     */
    private void createBackgroundImage(String imagePath) {

        var imageStream = getClass().getResourceAsStream(imagePath);

        if (imageStream == null) throw new IllegalArgumentException("Background image not founded: " + imagePath);

        Image image = new Image(imageStream);

        background = new ImageView(image);
        background.setPreserveRatio(false);
        background.setMouseTransparent(true);

        double zoom = blueprintStyle ? 1.35 : 1.15;

        background.fitWidthProperty().bind(widthProperty().multiply(zoom));
        background.fitHeightProperty().bind(heightProperty().multiply(zoom));
        background.layoutXProperty().bind(widthProperty().subtract(background.fitWidthProperty()).divide(2));
        background.layoutYProperty().bind(heightProperty().subtract(background.fitHeightProperty()).divide(2));
        backgroundLight = new ColorAdjust();
        backgroundLight.setBrightness(-0.20);
        backgroundLight.setContrast(0.06);
        backgroundLight.setSaturation(blueprintStyle ? 0.20 : 0.12);
        background.setEffect(backgroundLight);

        getChildren().add(background);
    }

    /** สร้างกลุ่มเนบิวลาเรืองแสง */
    private void createNebula() {

        Pane nebulaLayer = new Pane();

        nebulaLayer.prefWidthProperty().bind(widthProperty());
        nebulaLayer.prefHeightProperty().bind(heightProperty());

        nebulaLayer.setMouseTransparent(true);

        double purpleAlpha = blueprintStyle ? 0.17 : 0.075;
        double blueAlpha = blueprintStyle ? 0.12 : 0.065;
        double violetAlpha = blueprintStyle ? 0.15 : 0.055;

        Circle nebulaOne = createNebulaCircle(
                blueprintStyle ? 520 : 300,
                Color.rgb(145, 105, 205, purpleAlpha)
        );

        Circle nebulaTwo = createNebulaCircle(
                blueprintStyle ? 560 : 360,
                Color.rgb(92, 115, 190, blueAlpha)
        );

        Circle nebulaThree = createNebulaCircle(
                blueprintStyle ? 430 : 240,
                Color.rgb(165, 105, 190, violetAlpha)
        );

        nebulaOne.layoutXProperty().bind(widthProperty().multiply(0.22));
        nebulaOne.layoutYProperty().bind(heightProperty().multiply(0.36));

        nebulaTwo.layoutXProperty().bind(widthProperty().multiply(0.78));
        nebulaTwo.layoutYProperty().bind(heightProperty().multiply(0.68));

        nebulaThree.layoutXProperty().bind(widthProperty().multiply(0.55));
        nebulaThree.layoutYProperty().bind(heightProperty().multiply(0.18));

        nebulaLayer.getChildren().addAll(nebulaOne, nebulaTwo, nebulaThree);

        if (blueprintStyle) {

            Circle nebulaFour = createNebulaCircle(480, Color.rgb(125, 75, 190, 0.13));
            Circle nebulaFive = createNebulaCircle(390, Color.rgb(175, 125, 220, 0.10));

            nebulaFour.layoutXProperty().bind(widthProperty().multiply(0.92));
            nebulaFour.layoutYProperty().bind(heightProperty().multiply(0.20));

            nebulaFive.layoutXProperty().bind(widthProperty().multiply(0.12));
            nebulaFive.layoutYProperty().bind(heightProperty().multiply(0.82));

            nebulaLayer.getChildren().addAll(nebulaFour, nebulaFive);

            animateNebula(nebulaFour, -18, 25);
            animateNebula(nebulaFive, 22, -18);
        }

        getChildren().add(nebulaLayer);

        animateNebula(nebulaOne, 20, 35);
        animateNebula(nebulaTwo, -25, -20);
        animateNebula(nebulaThree, 15, -25);
    }

    /**
     * คืนวงกลมเบลอสำหรับเนบิวลา
     *
     * @param radius รัศมี
     * @param color สี
     * @return วงกลมเบลอสำหรับเนบิวลา
     */
    private Circle createNebulaCircle(double radius, Color color) {
        Circle circle = new Circle(radius);

        circle.setFill(
                new RadialGradient(
                        0,
                        0,
                        0.5,
                        0.5,
                        0.5,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, color),
                        new Stop(1, Color.TRANSPARENT)
                )
        );

        circle.setMouseTransparent(true);
        return circle;
    }

    /**
     * กำหนดวงกลมเนบิวลา
     *
     * @param circle วงกลมเนบิวลา
     * @param distanceX ระยะเลื่อนแนวนอน
     * @param distanceY ระยะเลื่อนแนวตั้ง
     */
    private void animateNebula(Circle circle, double distanceX, double distanceY) {
        TranslateTransition drift = new TranslateTransition(
                Duration.seconds(22 + random.nextInt(10)),
                circle
        );

        drift.setFromX(0);
        drift.setFromY(0);
        drift.setToX(distanceX);
        drift.setToY(distanceY);
        drift.setAutoReverse(true);
        drift.setCycleCount(Animation.INDEFINITE);

        FadeTransition fade = new FadeTransition(Duration.seconds(15 + random.nextInt(8)), circle);

        fade.setFromValue(0.65);
        fade.setToValue(1.0);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);

        ParallelTransition animation = new ParallelTransition(drift, fade);

        animation.play();
        animations.add(animation);
    }

    /** สร้างดาวแบบสุ่มพร้อมแอนิเมชันกะพริบ */
    private void createStars() {

        Pane starLayer = new Pane();

        starLayer.prefWidthProperty().bind(widthProperty());
        starLayer.prefHeightProperty().bind(heightProperty());

        starLayer.setMouseTransparent(true);

        int starCount = blueprintStyle ? 190 : 100;

        for (int i = 0; i < starCount; i++) {

            Circle star = new Circle(0.5 + random.nextDouble() * (blueprintStyle ? 1.5 : 1.2));

            star.setFill(
                    blueprintStyle
                            ? Color.rgb(225, 220, 255)
                            : Color.rgb(225, 225, 255)
            );

            star.setOpacity(0.15 + random.nextDouble() * 0.55);
            star.layoutXProperty().bind(widthProperty().multiply(random.nextDouble()));
            star.layoutYProperty().bind(heightProperty().multiply(random.nextDouble()));

            starLayer.getChildren().add(star);

            FadeTransition twinkle = new FadeTransition(Duration.seconds(1.5 + random.nextDouble() * 4), star);

            twinkle.setFromValue(0.15);

            twinkle.setToValue(blueprintStyle ? 0.95 : 0.85);

            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Animation.INDEFINITE);

            twinkle.setDelay(Duration.seconds(random.nextDouble() * 4));

            twinkle.play();
            animations.add(twinkle);
        }

        getChildren().add(starLayer);
    }

    /** สร้างขอบมืดรอบภาพ */
    private void createVignette() {

        Rectangle vignette = new Rectangle();

        vignette.widthProperty().bind(widthProperty());
        vignette.heightProperty().bind(heightProperty());

        double edgeDarkness = blueprintStyle ? 0.78 : 0.72;

        vignette.setFill(
                new RadialGradient(
                        0,
                        0,
                        0.5,
                        0.5,
                        0.55,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(
                                0.48,
                                Color.rgb(0, 0, 0, 0.04)
                        ),
                        new Stop(
                                0.72,
                                Color.rgb(0, 0, 0, 0.22)
                        ),
                        new Stop(
                                1.0,
                                Color.rgb(0, 0, 0, edgeDarkness)
                        )
                )
        );

        vignette.setMouseTransparent(true);

        getChildren().add(vignette);
    }

    /** เริ่มแอนิเมชันซูมและแสงของภาพพื้นหลัง */
    private void startBackgroundAnimations() {

        if (background != null) {
            Timeline backgroundDrift;

            if (blueprintStyle) {

                backgroundDrift = new Timeline(

                        new KeyFrame(
                                Duration.ZERO,
                                new KeyValue(background.translateXProperty(), -45),
                                new KeyValue(background.translateYProperty(), -45)),
                        new KeyFrame(
                                Duration.seconds(22),
                                new KeyValue(background.translateXProperty(), 45),
                                new KeyValue(background.translateYProperty(), 45)),
                        new KeyFrame(
                                Duration.seconds(44),
                                new KeyValue(background.translateXProperty(), -45),
                                new KeyValue(background.translateYProperty(), -45))
                );

            } else {

                backgroundDrift = new Timeline(

                        new KeyFrame(
                                Duration.ZERO,
                                new KeyValue(background.translateXProperty(), -15),
                                new KeyValue(background.translateYProperty(), -15)),
                        new KeyFrame(
                                Duration.seconds(20),
                                new KeyValue(background.translateXProperty(), -5),
                                new KeyValue(background.translateYProperty(), -23)),
                        new KeyFrame(
                                Duration.seconds(40),
                                new KeyValue(background.translateXProperty(), -15),
                                new KeyValue(background.translateYProperty(), -15))
                );
            }

            backgroundDrift.setCycleCount(Animation.INDEFINITE);
            backgroundDrift.play();

            animations.add(backgroundDrift);
        }

        if (backgroundLight != null) {

            Timeline brightnessAnimation = new Timeline(

                    new KeyFrame(Duration.ZERO, new KeyValue(backgroundLight.brightnessProperty(), -0.20)),
                    new KeyFrame(Duration.seconds(12), new KeyValue(backgroundLight.brightnessProperty(), 0.02)),
                    new KeyFrame(Duration.seconds(24), new KeyValue(backgroundLight.brightnessProperty(), -0.20))
            );

            brightnessAnimation.setCycleCount(Animation.INDEFINITE);
            brightnessAnimation.play();

            animations.add(brightnessAnimation);
        }
    }

    /** หยุดแอนิเมชันทั้งหมดของฉากหลัง */
    public void stopAnimations() {
        for (Animation animation : new ArrayList<>(animations)) animation.stop();
        animations.clear();
    }
}
