package ui.game.component;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import manager.GameManager;

/**
 * หน้าสรุปผลภารกิจ (Mission Debriefing) แสดงเกรด ข้อความประเมิน และจำนวนผู้รอด ผู้สูญหาย และลูกเรือทั้งหมด
 */
public final class MissionResultScreen extends StackPane {

    /** ตัวจัดการเกมที่ใช้อ่านผลลัพธ์ */
    private final GameManager gameManager;
    /** เรียกเมื่อผู้เล่นกดเริ่มภารกิจใหม่ */
    private final Runnable onRestart;

    private final VBox card = new VBox(11);

    private ParallelTransition activeTransition;
    private boolean transitioning;

    /**
     * สร้างอ็อบเจกต์ {@code MissionResultScreen} ตามค่าที่กำหนด
     *
     * @param gameManager ตัวจัดการเกม
     * @param onRestart เรียกเมื่อกดปุ่มเริ่มใหม่
     * @throws IllegalArgumentException ถ้าพารามิเตอร์ใดเป็น {@code null}
     */
    public MissionResultScreen(GameManager gameManager, Runnable onRestart) {
        if (gameManager == null || onRestart == null) throw new IllegalArgumentException("GameManager and onRestart cannot be null.");
        this.gameManager = gameManager;
        this.onRestart = onRestart;

        setAlignment(Pos.CENTER);
        setPadding(new Insets(20));
        setPickOnBounds(true);
        setStyle("-fx-background-color: rgba(5,7,10,0.7);");
        setVisible(false);
        setOpacity(0);

        configureCard();
        getChildren().add(card);
    }

    /** ตั้งค่ารูปแบบการ์ดผลลัพธ์ */
    private void configureCard() {

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(23, 32, 23, 32));
        card.setMaxWidth(610);
        card.setMaxHeight(520);
        card.setFillWidth(true);
        card.setStyle(
                "-fx-background-color: rgba(20,25,25,0.70);" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #FFFFFF, #D8DDE4;" +
                        "-fx-border-width: 1.2, 1;" +
                        "-fx-border-insets: 0, 5;" +
                        "-fx-border-radius: 6, 3;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(220, 225, 235, 0.20));
        shadow.setRadius(30);
        shadow.setSpread(0.08);
        shadow.setOffsetX(0);
        shadow.setOffsetY(0);

        card.setEffect(shadow);
    }

    /**
     * สร้างเนื้อหาจากผลล่าสุดแล้วแสดงพร้อมแอนิเมชัน ปุ่มเป็น REPLAY MISSION เมื่อได้เกรด S หรือ ONE MORE CHANCE ในกรณีอื่น
     */
    public void show() {
        if (activeTransition != null) {
            activeTransition.stop();
            activeTransition = null;
        }

        transitioning = false;
        card.getChildren().clear();

        card.setOpacity(1);
        card.setTranslateY(0);
        card.setScaleX(1);
        card.setScaleY(1);

        int survivors = gameManager.getSurvivingCrewCount();
        int totalCrew = gameManager.getTotalCrewCount();
        int lostCrew = gameManager.getLostCrewCount();

        String grade = gameManager.getSurvivalGrade().name();

        Label systemLabel = createLabel("INTERSTELLAR VESSEL  |  CENTRAL COMMAND", 9, Color.rgb(180, 187, 197), true);
        Label heading = createLabel("MISSION DEBRIEFING", 21, Color.WHITE, true);
        Label subheading = createLabel("RESCUE OPERATION COMPLETE", 9, Color.rgb(195, 201, 210), true);

        VBox header = new VBox(5, systemLabel, heading, subheading);
        header.setAlignment(Pos.CENTER);

        Region topDivider = createDivider();

        Label gradeValue = createLabel(grade, 60, Color.WHITE, true);
        gradeValue.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-effect: dropshadow(gaussian, " +
                        "rgba(255,255,255,0.28), 14, 0.25, 0, 0);"
        );

        Label evaluation = new Label(gameManager.getEvaluationMessage());
        evaluation.setTextFill(Color.rgb(225, 229, 235));
        evaluation.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        evaluation.setWrapText(true);
        evaluation.setTextAlignment(TextAlignment.CENTER);
        evaluation.setAlignment(Pos.CENTER);
        evaluation.setMaxWidth(490);

        VBox gradeBlock = new VBox(2, gradeValue, evaluation);
        gradeBlock.setAlignment(Pos.CENTER);
        gradeBlock.setPadding(new Insets(3, 0, 5, 0));

        Label survivorsValue = createLabel(String.valueOf(survivors), 25, Color.WHITE, true);
        Label lostValue = createLabel(String.valueOf(lostCrew), 25, Color.rgb(190, 196, 205), true);
        Label totalValue = createLabel(String.valueOf(totalCrew), 25, Color.WHITE, true);

        VBox survivorsBlock = createStatBlock("SURVIVORS", survivorsValue);
        VBox lostBlock = createStatBlock("LOST CREW", lostValue);
        VBox totalBlock = createStatBlock("TOTAL CREW", totalValue);

        HBox statistics = new HBox(10, survivorsBlock, lostBlock, totalBlock);
        statistics.setAlignment(Pos.CENTER);

        Region middleDivider = createDivider();

        Label reportFooter = createLabel("END OF REPORT", 13, Color.WHITE, true);
        reportFooter.setPadding(new Insets(2, 0, 2, 0));

        Button restartButton = new Button("S".equals(grade) ? "REPLAY MISSION" : "ONE MORE CHANCE");
        restartButton.setTextFill(Color.WHITE);
        restartButton.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        restartButton.setPadding(new Insets(11, 34, 11, 34));

        String normalStyle =
                "-fx-background-color: #343a42;" +
                        "-fx-border-color: #D8DDE4;" +
                        "-fx-border-width: 1.2;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-radius: 3;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: #626a75;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 1.4;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-radius: 3;" +
                        "-fx-cursor: hand;";

        restartButton.setStyle(normalStyle);

        DropShadow buttonGlow = new DropShadow();
        buttonGlow.setColor(Color.rgb(220, 225, 235, 0.30));
        buttonGlow.setRadius(14);
        buttonGlow.setSpread(0.06);

        restartButton.setEffect(buttonGlow);

        restartButton.setOnMouseEntered(event -> {if (!transitioning) {restartButton.setStyle(hoverStyle);}});
        restartButton.setOnMouseExited(event -> {restartButton.setStyle(normalStyle);});
        restartButton.setOnAction(event -> {playRestartTransition();});

        card.getChildren().addAll(header, topDivider, gradeBlock, statistics, middleDivider, reportFooter, restartButton);

        setVisible(true);
        setOpacity(0);

        card.setOpacity(0);
        card.setTranslateY(18);
        card.setScaleX(0.95);
        card.setScaleY(0.95);

        FadeTransition backgroundFade = new FadeTransition(Duration.millis(500), this);
        backgroundFade.setFromValue(0);
        backgroundFade.setToValue(1);
        backgroundFade.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition cardFade = new FadeTransition(Duration.millis(600), card);
        cardFade.setFromValue(0);
        cardFade.setToValue(1);
        cardFade.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scale = new ScaleTransition(Duration.millis(600), card);
        scale.setFromX(0.95);
        scale.setFromY(0.95);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(600), card);
        slide.setFromY(18);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        activeTransition = new ParallelTransition(backgroundFade, cardFade, scale, slide);
        activeTransition.setOnFinished(event -> {activeTransition = null;});
        activeTransition.play();
    }

    /**
     * คืนกล่องสถิติหนึ่งช่อง
     *
     * @param title หัวข้อสถิติ
     * @param value ป้ายแสดงค่า
     * @return กล่องสถิติหนึ่งช่อง
     */
    private VBox createStatBlock(String title, Label value) {
        Label caption = createLabel(title, 9, Color.rgb(185, 192, 202), true);

        VBox block = new VBox(5, value, caption);
        block.setAlignment(Pos.CENTER);
        block.setPadding(new Insets(10, 8, 10, 8));
        block.setMaxWidth(Double.MAX_VALUE);
        block.setPrefWidth(150);
        block.setStyle(
                "-fx-background-color: rgba(255,255,255,0.045);" +
                        "-fx-border-color: rgba(220,225,232,0.45);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-radius: 3;"
        );

        HBox.setHgrow(block, javafx.scene.layout.Priority.ALWAYS);
        return block;
    }

    /**
     * คืนป้ายข้อความ
     *
     * @param text ข้อความ
     * @param size ขนาดตัวอักษร
     * @param color สีตัวอักษร
     * @param bold {@code true} สำหรับตัวหนา
     * @return ป้ายข้อความ
     */
    private Label createLabel(String text, double size, Color color, boolean bold) {
        Label label = new Label(text);
        label.setTextFill(color);
        label.setFont(Font.font("Arial", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        label.setTextAlignment(TextAlignment.CENTER);
        label.setWrapText(true);
        return label;
    }

    /**
     * คืนเส้นคั่น
     *
     * @return เส้นคั่น
     */
    private Region createDivider() {
        Region divider = new Region();

        divider.setPrefHeight(1);
        divider.setMaxWidth(Double.MAX_VALUE);
        divider.setStyle("-fx-background-color: #929aa5;");
        return divider;
    }

    /**
     * ซ่อนหน้าสรุปผลพร้อมแอนิเมชัน แล้วเรียก {@code onRestart}
     */
    private void playRestartTransition() {
        if (transitioning) return;
        transitioning = true;

        if (activeTransition != null) {
            activeTransition.stop();
            activeTransition = null;
        }

        FadeTransition fade = new FadeTransition(Duration.millis(450), this);
        fade.setFromValue(getOpacity());
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition scale = new ScaleTransition(Duration.millis(450), card);
        scale.setFromX(1);
        scale.setFromY(1);
        scale.setToX(0.96);
        scale.setToY(0.96);
        scale.setInterpolator(Interpolator.EASE_IN);

        TranslateTransition slide = new TranslateTransition(Duration.millis(450), card);
        slide.setToY(12);
        slide.setInterpolator(Interpolator.EASE_IN);

        activeTransition = new ParallelTransition(fade, scale, slide);
        activeTransition.setOnFinished(event -> {
            setVisible(false);
            setOpacity(0);

            card.setOpacity(1);
            card.setScaleX(1);
            card.setScaleY(1);
            card.setTranslateY(0);

            activeTransition = null;
            onRestart.run();
        });
        activeTransition.play();
    }

    /** ซ่อนหน้าสรุปผลทันทีโดยไม่มีแอนิเมชัน */
    public void hide() {
        if (activeTransition != null) {
            activeTransition.stop();
            activeTransition = null;
        }

        transitioning = false;
        setVisible(false);
        setOpacity(0);

        card.setOpacity(1);
        card.setScaleX(1);
        card.setScaleY(1);
        card.setTranslateY(0);
    }
}
