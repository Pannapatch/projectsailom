package ui.game.component;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import model.RoomStatus;
import model.SecurityControl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * มินิเกม Signal Routing ของ Security Control
 * <p>ผู้เล่นต้องคลิกปุ่มสีที่ถูกสลับตำแหน่งให้ตรงกับลำดับเป้าหมาย 5 สีภายใน 10 วินาที
 * เลือกผิดจะเริ่มลำดับเดิมใหม่ หมดเวลาจะสุ่มลำดับใหม่ เมื่อสำเร็จจะเรียก
 * {@link SecurityControl#completeMiniGame()}</p>
 */
public final class SignalSequencePane extends StackPane {

    /**
     * สัญญาณสีหนึ่งสี
     *
     * @param name ชื่อสี
     * @param css รหัสสีสำหรับ CSS
     * @param color สีสำหรับ JavaFX
     */
    private record Signal(String name, String css, Color color) { }

    /** สัญญาณสีทั้ง 5 สี */
    private static final List<Signal> SIGNALS = List.of(
            new Signal("RED", "#ff5964", Color.web("#ff5964")),
            new Signal("BLUE", "#4da3ff", Color.web("#4da3ff")),
            new Signal("GREEN", "#48d6a0", Color.web("#48d6a0")),
            new Signal("YELLOW", "#ffd166", Color.web("#ffd166")),
            new Signal("PURPLE", "#b58cff", Color.web("#b58cff"))
    );

    /** ห้อง Security Control ที่เล่นมินิเกม */
    private final SecurityControl securityControl;
    private final Runnable onCompleted;
    private final Runnable onClose;

    private final Random random = new Random();

    private final HBox targetRow = new HBox(7);
    private final HBox choicesRow = new HBox(8);

    private final Label feedback = new Label();
    private final Label timerLabel = new Label("10.0s");

    /** ลำดับสีเป้าหมายของรอบปัจจุบัน */
    private final List<Signal> targetSequence = new ArrayList<>();
    private final List<Button> choiceButtons = new ArrayList<>();

    /** ตัวนับถอยหลัง อัปเดตทุก 100 มิลลิวินาที */
    private final Timeline countdown;

    private VBox panel;
    private boolean closing;

    /** เวลาเริ่มรอบปัจจุบัน (นาโนวินาที) */
    private long attemptStartedAt;
    /** ตำแหน่งของสีถัดไปที่ต้องเลือก */
    private int nextIndex;
    private boolean finished;

    /**
     * สร้างมินิเกม ถ้าห้อง BREACHED หรืออยู่ในคูลดาวน์จะแสดงข้อความแทนการเริ่มเกม
     *
     * @param securityControl ห้อง Security Control
     * @param onCompleted เรียกเมื่อเล่นสำเร็จและได้รับรางวัล
     * @param onClose เรียกเมื่อปิดมินิเกม
     */
    public SignalSequencePane(SecurityControl securityControl, Runnable onCompleted, Runnable onClose) {
        this.securityControl = securityControl;
        this.onCompleted = onCompleted;
        this.onClose = onClose;

        setAlignment(Pos.CENTER);
        setPadding(new Insets(12));
        setStyle("-fx-background-color: rgba(0,0,0,0.30);");

        Label title = new Label("SIGNAL ROUTING // SECURITY CONTROL");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        Label instruction = new Label("MEMORIZE THE FIVE-COLOR ORDER, THEN CLICK " + "THE MATCHING SIGNALS IN THAT ORDER.");
        instruction.setTextFill(Color.rgb(240, 245, 250, 0.88));
        instruction.setFont(Font.font("Arial", 9));
        instruction.setWrapText(true);
        instruction.setMaxWidth(430);
        instruction.setAlignment(Pos.CENTER);

        Label sequenceCaption = sectionLabel("TARGET SEQUENCE");
        targetRow.setAlignment(Pos.CENTER);

        Label choicesCaption = sectionLabel("SIGNAL CONTROLS // SHUFFLED");
        choicesRow.setAlignment(Pos.CENTER);

        timerLabel.setTextFill(Color.rgb(255, 235, 195));
        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 17));

        feedback.setTextFill(Color.WHITE);
        feedback.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        feedback.setWrapText(true);
        feedback.setAlignment(Pos.CENTER);
        feedback.setMaxWidth(440);

        Button close = actionButton("CLOSE TERMINAL");
        close.setOnAction(event -> animateClose());

        panel = new VBox(10, title, instruction, sequenceCaption, targetRow, choicesCaption, choicesRow, timerLabel, feedback, close);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20));
        panel.setMaxWidth(500);
        panel.setMaxHeight(430);
        panel.setStyle(
                "-fx-background-color: #536675;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: rgba(255,255,255,0.95);" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1.5;"
        );

        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(225, 242, 255, 0.48));
        glow.setRadius(25);
        glow.setSpread(0.12);
        glow.setOffsetX(0);
        glow.setOffsetY(0);
        panel.setEffect(glow);

        getChildren().add(panel);

        countdown = new Timeline(new KeyFrame(Duration.millis(100), event -> updateCountdown()));
        countdown.setCycleCount(Timeline.INDEFINITE);

        if (securityControl.getStatus() == RoomStatus.BREACHED) {
            finished = true;
            feedback.setText("ACCESS DENIED // SECURITY CONTROL HAS BEEN BREACHED.");
            timerLabel.setText("OFFLINE");

        } else if (!securityControl.isMiniGameAvailable()) {
            finished = true;
            int seconds = (int) Math.ceil(securityControl.getMiniGameCooldownRemaining());
            feedback.setText(String.format(Locale.ROOT, "SIGNAL ROUTING RECHARGING // READY IN %02d:%02d", seconds / 60, seconds % 60));
            timerLabel.setText("RECHARGING");

        } else {
            newAttempt(true);
        }

        playOpenAnimation();
    }

    /** แอนิเมชันเฟดและขยายเมื่อเปิดมินิเกม */
    private void playOpenAnimation() {
        panel.setOpacity(0);
        panel.setScaleX(0.88);
        panel.setScaleY(0.88);

        FadeTransition fade = new FadeTransition(Duration.millis(320), panel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scale = new ScaleTransition(Duration.millis(360), panel);
        scale.setFromX(0.88);
        scale.setFromY(0.88);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(fade, scale).play();
    }

    /**
     * หยุดตัวนับและปิดมินิเกมพร้อมแอนิเมชัน แล้วเรียก {@code onClose}
     */
    private void animateClose() {
        if (closing) return;
        closing = true;
        countdown.stop();

        FadeTransition fade = new FadeTransition(Duration.millis(240), panel);
        fade.setFromValue(panel.getOpacity());
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition scale = new ScaleTransition(Duration.millis(260), panel);
        scale.setFromX(panel.getScaleX());
        scale.setFromY(panel.getScaleY());
        scale.setToX(0.90);
        scale.setToY(0.90);
        scale.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition transition = new ParallelTransition(fade, scale);

        transition.setOnFinished(event -> onClose.run());
        transition.play();
    }

    /**
     * เริ่มรอบใหม่: สลับตำแหน่งปุ่ม รีเซ็ตตัวนับ และเริ่มจับเวลา 10 วินาที
     *
     * @param newSequence {@code true} เพื่อสุ่มลำดับเป้าหมายใหม่ หรือ {@code false} เพื่อใช้ลำดับเดิม
     */
    private void newAttempt(boolean newSequence) {
        if (closing) return;
        if (securityControl.getStatus() == RoomStatus.BREACHED) {
            finishAsUnavailable();
            return;
        }

        if (!securityControl.isMiniGameAvailable()) {
            finishAsCooldown();
            return;
        }

        if (newSequence) {
            targetSequence.clear();
            targetSequence.addAll(SIGNALS);
            Collections.shuffle(targetSequence, random);
        }

        nextIndex = 0;
        finished = false;
        targetRow.getChildren().clear();

        for (int i = 0; i < targetSequence.size(); i++) {
            targetRow.getChildren().add(sequenceTile(i + 1, targetSequence.get(i)));
        }

        choicesRow.getChildren().clear();
        choiceButtons.clear();

        List<Signal> choices = new ArrayList<>(SIGNALS);
        Collections.shuffle(choices, random);

        for (Signal signal : choices) {
            Button button = signalButton(signal);
            choiceButtons.add(button);
            choicesRow.getChildren().add(button);
        }

        feedback.setText("FOLLOW THE ORDER. YOU HAVE 10 SECONDS.");
        attemptStartedAt = System.nanoTime();
        timerLabel.setText("10.0s");
        countdown.playFromStart();
    }

    /**
     * คืนช่องแสดงสีเป้าหมาย
     *
     * @param index ลำดับที่ (เริ่มที่ 1)
     * @param signal สีของลำดับนั้น
     * @return ช่องแสดงสีเป้าหมาย
     */
    private StackPane sequenceTile(int index, Signal signal) {
        Label number = new Label(String.valueOf(index));
        number.setTextFill(Color.WHITE);
        number.setFont(Font.font("Arial", FontWeight.BOLD, 9));

        Label color = new Label("●");
        color.setTextFill(signal.color());
        color.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox tile = new VBox(2, number, color);
        tile.setAlignment(Pos.CENTER);
        tile.setPadding(new Insets(5, 8, 5, 8));
        tile.setStyle(
                "-fx-background-color: rgba(255,255,255,0.09);" +
                        "-fx-border-color: rgba(255,255,255,0.55);" +
                        "-fx-border-radius: 5;" +
                        "-fx-background-radius: 5;"
        );

        return new StackPane(tile);
    }

    /**
     * คืนปุ่มสีที่ผู้เล่นคลิกได้
     *
     * @param signal สีของปุ่ม
     * @return ปุ่มสีที่ผู้เล่นคลิกได้
     */
    private Button signalButton(Signal signal) {
        Button button = new Button("●\n" + signal.name());

        button.setTextFill(signal.color());
        button.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        button.setPrefSize(76, 68);
        button.setMinSize(76, 68);
        button.setMaxSize(76, 68);

        button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.09);" +
                        "-fx-border-color: " + signal.css() + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        );

        button.setOnAction(event -> chooseSignal(signal, button));
        return button;
    }

    /**
     * ตรวจสีที่ผู้เล่นเลือกกับลำดับเป้าหมาย และจบเกมเมื่อเลือกครบ 5 สี
     *
     * @param chosen สีที่เลือก
     * @param button ปุ่มที่ถูกคลิก
     */
    private void chooseSignal(Signal chosen, Button button) {
        if (finished || closing) return;

        if (securityControl.getStatus() == RoomStatus.BREACHED) {
            finishAsUnavailable();
            return;
        }

        if (!securityControl.isMiniGameAvailable()) {
            finishAsCooldown();
            return;
        }

        if (System.nanoTime() - attemptStartedAt >= 10_000_000_000L) {
            newAttempt(true);
            return;
        }

        Signal expected = targetSequence.get(nextIndex);
        if (chosen != expected) {
            feedback.setText("INCORRECT SIGNAL // SEQUENCE RESET. TRY AGAIN.");
            newAttempt(false);
            return;
        }

        button.setDisable(true);
        button.setOpacity(0.35);

        nextIndex++;

        if (nextIndex == targetSequence.size()) {
            countdown.stop();
            boolean rewardGranted = securityControl.completeMiniGame();
            finished = true;
            for (Button choice : choiceButtons) choice.setDisable(true);

            if (!rewardGranted) {
                feedback.setText("REWARD DENIED // SECURITY CONTROL IS UNAVAILABLE.");
                timerLabel.setText("DENIED");
                return;
            }

            timerLabel.setText("SUCCESS");
            feedback.setText("SIGNAL ROUTED // +60 SECONDS OF PROTECTION ADDED." + "\nNEXT ATTEMPT AVAILABLE AFTER 60 SECONDS.");

            onCompleted.run();

        } else {
            feedback.setText("SIGNAL ACCEPTED // " + nextIndex + " OF 5");
        }
    }

    /** อัปเดตเวลาที่เหลือ และสุ่มลำดับใหม่เมื่อหมดเวลา */
    private void updateCountdown() {
        if (finished || closing) return;

        if (securityControl.getStatus() == RoomStatus.BREACHED) {
            finishAsUnavailable();
            return;
        }

        if (!securityControl.isMiniGameAvailable()) {
            finishAsCooldown();
            return;
        }

        double elapsed = (System.nanoTime() - attemptStartedAt) / 1_000_000_000.0;
        double remaining = Math.max(0, 10.0 - elapsed);
        timerLabel.setText(String.format(Locale.ROOT, "%.1fs", remaining));

        if (remaining <= 0) {
            feedback.setText("TIME EXPIRED // A NEW SIGNAL ORDER HAS BEEN GENERATED.");
            newAttempt(true);
        }
    }

    /** จบมินิเกมเพราะห้อง BREACHED */
    private void finishAsUnavailable() {
        finished = true;
        countdown.stop();

        timerLabel.setText("OFFLINE");
        feedback.setText("ACCESS DENIED // SECURITY CONTROL HAS BEEN BREACHED.");
        for (Button choice : choiceButtons) choice.setDisable(true);
    }

    /** จบมินิเกมเพราะอยู่ในคูลดาวน์ */
    private void finishAsCooldown() {
        finished = true;
        countdown.stop();

        int seconds = (int) Math.ceil(securityControl.getMiniGameCooldownRemaining());

        timerLabel.setText("RECHARGING");
        feedback.setText(String.format(Locale.ROOT, "SIGNAL ROUTING RECHARGING // READY IN %02d:%02d", seconds / 60, seconds % 60));

        for (Button choice : choiceButtons) choice.setDisable(true);
    }

    /** หยุดตัวนับถอยหลังเมื่อมินิเกมถูกปิดจากภายนอก */
    public void dispose() {
        countdown.stop();
    }

    /** หยุดตัวนับถอยหลัง */
    private void stopTimer() {
        countdown.stop();
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.rgb(245, 248, 252));
        label.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        return label;
    }

    private Button actionButton(String text) {
        Button button = new Button(text);

        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        button.setPadding(new Insets(8, 14, 8, 14));

        button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.14);" +
                        "-fx-border-color: rgba(255,255,255,0.82);" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        );

        return button;
    }
}
