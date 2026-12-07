package ui.game.component;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import manager.AudioManager;
import manager.GameManager;
import model.Room;
import model.RoomStatus;
import model.SecurityControl;
import model.VeteranQuarters;
import validation.PasswordRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * หน้าต่าง Security Terminal ของห้อง
 * <p>แสดงสถานะห้อง เวลาคงเหลือ โบนัสรหัสผ่าน และกฎ PROTOCOL ของรอบปัจจุบัน
 * ตรวจรหัสผ่านแบบเรียลไทม์ขณะพิมพ์ (PASS / NOT MET) และแสดงปุ่มความสามารถพิเศษ
 * เฉพาะ Veteran Quarters และ Security Control</p>
 */
public class SecurityTerminal extends StackPane {

    /** ตัวจัดการตรรกะเกมที่ใช้ตรวจและส่งรหัสผ่าน */
    private final GameManager gameManager;

    private final Runnable onClose;
    private final Runnable onVeteranAssistance;
    private final Runnable onMiniGame;
    private final Runnable onRoomUpdated;

    private final Label terminalStatus = new Label();
    private final Label terminalTimer = new Label();
    private final Label passwordBonusLabel = new Label();
    private final Label terminalMessage = new Label();
    private final Label validationSummary = new Label();

    private final VBox rulesBox = new VBox(9);
    /** ช่องพิมพ์รหัสผ่าน */
    private final TextField passwordField = new TextField();

    /** กฎที่แสดงอยู่ในหน้าต่าง */
    private final List<PasswordRule> displayedRules = new ArrayList<>();
    /** ป้ายสถานะ PASS / NOT MET ของแต่ละกฎ */
    private final List<Label> ruleStatusLabels = new ArrayList<>();

    private final Button submitButton = terminalButton("SUBMIT PASSWORD");
    private final Button veteranAssistButton = terminalButton("REQUEST CREW ASSISTANCE (+60 SEC)");
    private final Button miniGameButton = terminalButton("OPEN SIGNAL ROUTING (+60 SEC)");

    private final DropShadow terminalGlow = new DropShadow();

    private Timeline terminalGlowAnimation;

    /** ห้องที่เปิด Terminal อยู่ */
    private Room selectedRoom;

    /** ล็อกการส่งซ้ำหลังส่งสำเร็จ ระหว่างรอปิดหน้าต่าง */
    private boolean submissionLocked = false;

    /**
     * สร้างอ็อบเจกต์ {@code SecurityTerminal} ตามค่าที่กำหนด
     *
     * @param gameManager ตัวจัดการตรรกะเกม
     * @param onClose เรียกเมื่อต้องปิด Terminal
     * @param onVeteranAssistance เรียกเมื่อกดขอ Crew Assistance
     * @param onMiniGame เรียกเมื่อกดเปิดมินิเกม
     * @param onRoomUpdated เรียกเมื่อข้อมูลห้องเปลี่ยน
     * @throws IllegalArgumentException ถ้า {@code gameManager} เป็น {@code null}
     */
    public SecurityTerminal(GameManager gameManager, Runnable onClose, Runnable onVeteranAssistance, Runnable onMiniGame, Runnable onRoomUpdated) {
        if (gameManager == null) throw new IllegalArgumentException("GameManager cannot be null.");
        this.gameManager = gameManager;
        this.onClose = onClose;
        this.onVeteranAssistance = onVeteranAssistance;
        this.onMiniGame = onMiniGame;
        this.onRoomUpdated = onRoomUpdated;

        createTerminal();
        passwordField.textProperty().addListener((obs, oldText, newText) -> refreshRuleIndicators());
    }

    /** สร้างส่วนประกอบและเลย์เอาต์ทั้งหมดของ Terminal */
    private void createTerminal() {
        setMaxSize(760, 590);
        setPrefSize(700, 560);
        setPadding(new Insets(26));
        setStyle(
                "-fx-background-color: #536675;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: rgba(255,255,255,0.90);" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1.4;"
        );

        terminalGlow.setColor(Color.rgb(225, 242, 255, 0.55));
        terminalGlow.setRadius(24);
        terminalGlow.setSpread(0.12);
        terminalGlow.setOffsetX(0);
        terminalGlow.setOffsetY(0);
        setEffect(terminalGlow);

        Label heading = new Label("SECURITY TERMINAL");
        heading.setTextFill(Color.WHITE);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        heading.setStyle("-fx-letter-spacing: 3px;");

        terminalStatus.setTextFill(Color.WHITE);
        terminalStatus.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        terminalTimer.setTextFill(Color.WHITE);
        terminalTimer.setFont(Font.font("Arial", FontWeight.BOLD, 34));

        passwordBonusLabel.setTextFill(Color.rgb(220, 245, 255));
        passwordBonusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        Label rulesTitle = new Label("ACTIVE SECURITY PROTOCOLS");
        rulesTitle.setTextFill(Color.rgb(255, 255, 255, 0.90));
        rulesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        rulesTitle.setStyle("-fx-letter-spacing: 1.2px;");

        rulesBox.setPadding(new Insets(12, 14, 12, 14));
        rulesBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.10);" +
                        "-fx-background-radius: 7;" +
                        "-fx-border-color: rgba(255,255,255,0.42);" +
                        "-fx-border-radius: 7;"
        );
        rulesBox.setMaxHeight(190);

        passwordField.setPromptText("Enter password");
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setStyle(
                "-fx-control-inner-background: #AEBBC6;" +
                        "-fx-text-fill: #263746;" +
                        "-fx-prompt-text-fill: #526575;" +
                        "-fx-background-color: #AEBBC6;" +
                        "-fx-background-radius: 7;" +
                        "-fx-border-color: rgba(255,255,255,0.85);" +
                        "-fx-border-radius: 7;" +
                        "-fx-border-width: 1.2;"
        );

        validationSummary.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        validationSummary.setTextFill(Color.rgb(255, 255, 255, 0.88));

        submitButton.setOnAction(event -> submitPassword());

        Button back = terminalButton("BACK TO COMMAND CENTER");
        back.setOnAction(event -> {if (onClose != null) onClose.run();});
        veteranAssistButton.setOnAction(event -> {if (onVeteranAssistance != null) onVeteranAssistance.run();});
        miniGameButton.setOnAction(event -> {if (onMiniGame != null) {onMiniGame.run();}});

        terminalMessage.setTextFill(Color.WHITE);
        terminalMessage.setFont(Font.font("Arial", 11));
        terminalMessage.setWrapText(true);

        HBox specialActions = new HBox(10, veteranAssistButton, miniGameButton);
        specialActions.setAlignment(Pos.CENTER_LEFT);

        HBox actions = new HBox(12, submitButton, back);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox content = new VBox(12, heading, terminalStatus, terminalTimer, passwordBonusLabel, rulesTitle, rulesBox, validationSummary, passwordField, specialActions, terminalMessage, actions);
        content.setAlignment(Pos.TOP_LEFT);

        getChildren().setAll(content);
        StackPane.setAlignment(content, Pos.TOP_LEFT);
    }

    /**
     * คืนปุ่มที่ตกแต่งตามธีมของ Terminal
     *
     * @param text ข้อความบนปุ่ม
     * @return ปุ่มที่ตกแต่งตามธีมของ Terminal
     */
    private Button terminalButton(String text) {
        Button button = new Button(text);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        button.setPadding(new Insets(10, 15, 10, 15));
        button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.14);" +
                        "-fx-border-color: rgba(255,255,255,0.72);" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-cursor: hand;"
        );
        button.setOnMouseEntered(event -> button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.28);" +
                        "-fx-border-color: white;" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        ));
        button.setOnMouseExited(event -> button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.14);" +
                        "-fx-border-color: rgba(255,255,255,0.72);" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        ));
        return button;
    }

    /**
     * เปิด Terminal สำหรับห้องที่เลือก ล้างช่องรหัสผ่าน และแสดงกฎของรอบปัจจุบัน
     *
     * @param room ห้องที่ต้องการ (ไม่ทำอะไรถ้าเป็น {@code null})
     */
    public void open(Room room) {
        if (room == null) return;
        selectedRoom = room;
        submissionLocked = false;
        passwordField.clear();
        passwordField.setDisable(false);
        submitButton.setDisable(false);
        terminalMessage.setText("");

        rebuildRules();
        refresh();
        startTerminalGlow();
    }

    /** ล้างห้องที่เลือก กฎที่แสดง และช่องรหัสผ่าน */
    public void clearSelection() {
        stopTerminalGlow();
        selectedRoom = null;
        submissionLocked = false;
        displayedRules.clear();
        ruleStatusLabels.clear();
        rulesBox.getChildren().clear();
        passwordField.clear();
        passwordField.setDisable(false);
        submitButton.setDisable(false);
    }

    /**
     * คืนห้องที่เปิด Terminal อยู่ หรือ {@code null}
     *
     * @return ห้องที่เปิด Terminal อยู่ หรือ {@code null}
     */
    public Room getSelectedRoom() {return selectedRoom;}

    /**
     * กำหนดข้อความแจ้งผู้เล่น ({@code null} จะแสดงเป็นข้อความว่าง)
     *
     * @param message ข้อความแจ้งผู้เล่น ({@code null} จะแสดงเป็นข้อความว่าง)
     */
    public void setMessage(String message) {terminalMessage.setText(message == null ? "" : message);}

    /** อัปเดตสถานะ เวลา โบนัส และสถานะปุ่มทั้งหมดตามข้อมูลห้องล่าสุด */
    public void refresh() {
        if (selectedRoom == null) return;

        terminalStatus.setText(selectedRoom.getName().toUpperCase(Locale.ROOT) + "  //  " + selectedRoom.getStatus() + "  //  " + selectedRoom.getCrewCount() + " CREW");

        double bonusSeconds = gameManager.getPasswordSuccessBonus(selectedRoom);
        passwordBonusLabel.setText("PASSWORD SUCCESS BONUS  :  +" + formatBonusTime(bonusSeconds));

        boolean breached = selectedRoom.getStatus() == RoomStatus.BREACHED;
        if (breached) {
            terminalTimer.setText("BREACHED");
            terminalTimer.setTextFill(Color.rgb(255, 125, 135));
        } else if (selectedRoom.getStatus() == RoomStatus.CRITICAL) {
            terminalTimer.setText(String.format(Locale.ROOT, "00:%02d", (int) Math.ceil(selectedRoom.getCriticalTime())));
            terminalTimer.setTextFill(Color.rgb(255, 165, 165));
        } else {terminalTimer.setText(roomTimerText(selectedRoom));
            terminalTimer.setTextFill(Color.WHITE);
        }

        passwordField.setDisable(breached || submissionLocked);
        submitButton.setDisable(breached || submissionLocked);
        veteranAssistButton.setVisible(selectedRoom instanceof VeteranQuarters);
        veteranAssistButton.setManaged(selectedRoom instanceof VeteranQuarters);
        miniGameButton.setVisible(selectedRoom instanceof SecurityControl);
        miniGameButton.setManaged(selectedRoom instanceof SecurityControl);

        if (selectedRoom instanceof VeteranQuarters veteran) {
            veteranAssistButton.setDisable(breached || veteran.isAssistanceUsed());
            veteranAssistButton.setText(veteran.isAssistanceUsed() ? "ASSISTANCE ALREADY USED" : "REQUEST CREW ASSISTANCE (+60 SEC)");
        }

        if (selectedRoom instanceof SecurityControl security) {
            boolean coolingDown = security.isMiniGameOnCooldown();
            miniGameButton.setDisable(breached || coolingDown);
            if (breached){
                miniGameButton.setText("SECURITY CONTROL OFFLINE");
            } else if (coolingDown) {
                int remaining = (int) Math.ceil(security.getMiniGameCooldownRemaining());
                miniGameButton.setText(String.format(Locale.ROOT, "SIGNAL ROUTING RECHARGING  %02d:%02d", remaining / 60, remaining % 60));
            } else { miniGameButton.setText("OPEN SIGNAL ROUTING (+60 SEC)");}
        }
    }

    /** สร้างรายการกฎ PROTOCOL ของรอบปัจจุบันใหม่ */
    private void rebuildRules() {
        rulesBox.getChildren().clear();
        displayedRules.clear();
        ruleStatusLabels.clear();

        if (selectedRoom == null) return;
        int index = 1;
        for (PasswordRule rule : gameManager.getActiveRules(selectedRoom)) {
            displayedRules.add(rule);

            Label description = new Label(String.format(Locale.ROOT, "PROTOCOL %02d  |  %s", index++, rule.getDescription()));
            description.setTextFill(Color.rgb(255, 255, 255, 0.96));
            description.setFont(Font.font("Arial", 11));
            description.setWrapText(true);
            description.setMaxWidth(520);

            Label result = new Label("NOT MET");
            result.setTextFill(Color.rgb(255, 155, 155));
            result.setFont(Font.font("Arial", FontWeight.BOLD, 9));
            ruleStatusLabels.add(result);

            HBox row = new HBox(10, description, result);
            row.setAlignment(Pos.CENTER_LEFT);
            rulesBox.getChildren().add(row);
        }
        refreshRuleIndicators();
    }

    /** ตรวจรหัสผ่านที่พิมพ์กับแต่ละกฎ แล้วแสดง PASS / NOT MET และข้อความสรุป */
    private void refreshRuleIndicators() {
        if (selectedRoom == null || ruleStatusLabels.size() != displayedRules.size()) return;
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        for (int i = 0; i < displayedRules.size(); i++) {
            boolean valid;
            try {
                valid = displayedRules.get(i).isValid(password);
            } catch (RuntimeException ex) {
                valid = false;
            }

            Label result = ruleStatusLabels.get(i);
            result.setText(valid ? "PASS" : "NOT MET");
            result.setTextFill(valid ? Color.rgb(215, 255, 230) : Color.rgb(255, 155, 155));}

        if (password.isEmpty()) {
            validationSummary.setText("TYPE A PASSWORD TO CHECK THE ACTIVE RULES.");
            validationSummary.setTextFill(Color.WHITE);
        } else {
            boolean valid = gameManager.isPasswordValid(selectedRoom, password);
            validationSummary.setText(valid ? "ALL ACTIVE RULES SATISFIED : READY TO SUBMIT" : "SOME ACTIVE RULES ARE NOT SATISFIED YET");
            validationSummary.setTextFill(valid ? Color.rgb(215, 255, 230) : Color.rgb(255, 195, 145));
        }
    }

    /**
     * ส่งรหัสผ่านให้ {@link GameManager#submitPassword(Room, String)}
     * ถ้าสำเร็จจะเล่นเสียง แสดงโบนัส และปิด Terminal หลัง 1.2 วินาที ถ้าไม่สำเร็จจะแสดง ACCESS DENIED
     */
    private void submitPassword() {
        if (selectedRoom == null || submissionLocked) return;
        if (selectedRoom.getStatus() == RoomStatus.BREACHED) {
            terminalMessage.setText("ACCESS DENIED  :  THIS COMPARTMENT HAS BEEN BREACHED.");
            return;
        }
        double bonusSeconds = gameManager.getPasswordSuccessBonus(selectedRoom);
        boolean accepted = gameManager.submitPassword(selectedRoom, passwordField.getText());

        if (accepted) {
            submissionLocked = true;
            passwordField.setDisable(true);
            submitButton.setDisable(true);
            AudioManager.getInstance().playPasswordSuccess();
            terminalMessage.setText("ACCESS ACCEPTED  :  PROTECTION RESTORED.\n" + "ADDITIONAL PROTECTION TIME  :  +" + formatBonusTime(bonusSeconds));
            refresh();

            PauseTransition closeDelay = new PauseTransition(Duration.seconds(1.2));
            closeDelay.setOnFinished(event -> {
                if (onClose != null) onClose.run();
            });
            closeDelay.play();
        } else {
            AudioManager.getInstance().playPasswordFailed();
            terminalMessage.setText("ACCESS DENIED  :  PASSWORD DOES NOT SATISFY ALL ACTIVE PROTOCOLS.");
            refresh();
        }
    }

    /**
     * คืนเวลารูปแบบ {@code mm:ss}
     *
     * @param seconds เวลา (วินาที)
     * @return เวลารูปแบบ {@code mm:ss}
     */
    private String formatBonusTime(double seconds) {
        int totalSeconds = (int) Math.ceil(seconds);
        return String.format(Locale.ROOT, "%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    /**
     * คืนเวลาคงเหลือรูปแบบ {@code mm:ss} หรือ {@code LOST}
     *
     * @param room ห้องที่ต้องการ
     * @return เวลาคงเหลือรูปแบบ {@code mm:ss} หรือ {@code LOST}
     */
    private String roomTimerText(Room room) {
        if (room.getStatus() == RoomStatus.BREACHED) return "LOST";
        double time = room.getStatus() == RoomStatus.CRITICAL ? room.getCriticalTime() : room.getProtectionTime();
        int seconds = Math.max(0, (int) Math.ceil(time));

        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    /** เริ่มแอนิเมชันเรืองแสงรอบ Terminal */
    public void startTerminalGlow() {
        stopTerminalGlow();
        terminalGlow.setColor(Color.rgb(225, 242, 255, 0.42));
        terminalGlow.setRadius(22);
        terminalGlowAnimation = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(terminalGlow.radiusProperty(), 22, Interpolator.EASE_BOTH),
                        new KeyValue(terminalGlow.colorProperty(), Color.rgb(225, 242, 255, 0.34), Interpolator.EASE_BOTH)),
                new KeyFrame(
                        Duration.seconds(1.8),
                        new KeyValue(terminalGlow.radiusProperty(), 30, Interpolator.EASE_BOTH),
                        new KeyValue(terminalGlow.colorProperty(), Color.rgb(225, 242, 255, 0.58), Interpolator.EASE_BOTH)),
                new KeyFrame(
                        Duration.seconds(3.6),
                        new KeyValue(terminalGlow.radiusProperty(), 22, Interpolator.EASE_BOTH),
                        new KeyValue(terminalGlow.colorProperty(), Color.rgb(225, 242, 255, 0.34), Interpolator.EASE_BOTH))
        );

        terminalGlowAnimation.setCycleCount(Timeline.INDEFINITE);
        terminalGlowAnimation.play();
    }

    /** หยุดแอนิเมชันเรืองแสงรอบ Terminal */
    public void stopTerminalGlow() {
        if (terminalGlowAnimation != null) {
            terminalGlowAnimation.stop();
            terminalGlowAnimation = null;
        }

        terminalGlow.setRadius(0);
        terminalGlow.setColor(Color.TRANSPARENT);
    }
}
