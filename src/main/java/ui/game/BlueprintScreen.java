package ui.game;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import manager.AudioManager;
import manager.GameManager;
import manager.GameSpeedController;
import model.Room;
import model.RoomStatus;
import model.SecurityControl;
import model.VeteranQuarters;
import ui.component.MeteorField;
import ui.component.SpaceBackground;
import ui.game.component.HowToPlayDialog;
import ui.game.component.SecurityTerminal;
import ui.game.component.SignalSequencePane;
import ui.game.shipmap.RoomCardView;
import ui.game.shipmap.ShipMapView;
import ui.game.component.MissionResultScreen;

import java.util.Locale;

/**
 * หน้าศูนย์บัญชาการ (Command Center) ซึ่งเป็นหน้าเล่นเกมหลัก
 * <p>แสดงแผนผังยาน ตัวจับเวลาภารกิจ 7 นาที และจำนวนลูกเรือรอดชีวิต
 * เป็นที่อยู่ของ Game Loop ({@link AnimationTimer}) ที่ส่งเวลาให้ {@link GameManager}
 * ทุกเฟรม และซ้อนเลเยอร์ของ Security Terminal มินิเกม หน้าสรุปผล และคู่มือ</p>
 */
public class BlueprintScreen extends StackPane {

    /** ความยาวภารกิจ 7 นาที (วินาที) */
    private static final double MISSION_DURATION_SECONDS = 7 * 60;

    /** ตัวจัดการตรรกะเกม */
    private final GameManager gameManager;
    /** ตัวควบคุมความเร็วเกม 1x/10x */
    private final GameSpeedController speedController = new GameSpeedController();

    private final Label crewLabel = new Label();
    private final Label missionTimerLabel = new Label("07:00");
    private final Label missionMessageLabel = new Label("DISTRESS SIGNAL TRANSMITTED  -  RESCUE FLEET ETA: 07:00");

    private final ProgressBar missionProgress = new ProgressBar(1.0);

    /** เลเยอร์สำหรับแสดง Security Terminal */
    private final StackPane terminalLayer = new StackPane();
    /** เลเยอร์สำหรับแสดงมินิเกม Signal Routing */
    private final StackPane miniGameLayer = new StackPane();

    /** หน้าสรุปผลเมื่อภารกิจจบ */
    private final MissionResultScreen missionResultScreen;

    /** หน้าต่างป้อนรหัสผ่านของห้อง */
    private final SecurityTerminal securityTerminal;
    /** คู่มือการเล่นซึ่งหยุดเกมชั่วคราวเมื่อเปิด */
    private final HowToPlayDialog howToPlayDialog;

    private final SpaceBackground spaceBackground;
    private final Pane meteorLayer;
    private final MeteorField meteorField;

    private boolean gameTimerActive;
    private boolean shouldResumeAfterHelp;

    /** แผนผังยานและการ์ดห้อง */
    private ShipMapView shipMap;
    /**
     * มินิเกมที่เปิดอยู่ ({@code null} ถ้าไม่มี)
     */
    private SignalSequencePane activeMiniGame;

    private Point2D terminalOrigin = Point2D.ZERO;

    /** เวลาของเฟรมก่อนหน้า (นาโนวินาที) 0 หมายถึงยังไม่มีเฟรมก่อนหน้า */
    private long previousFrame;

    /** เวลาภารกิจที่เหลือ (วินาที) */
    private double missionRemaining = MISSION_DURATION_SECONDS;

    /** บอกว่า Security Terminal เปิดอยู่หรือไม่ */
    private boolean terminalOpen;
    /** บอกว่าภารกิจจบแล้วหรือไม่ */
    private boolean missionFinished;

    private boolean announcedSixMinutes;
    private boolean announcedThreeMinutes;
    private boolean announcedOneMinute;

    /** Game Loop ที่ทำงานทุกเฟรม */
    private final AnimationTimer gameTimer;

    /**
     * สร้างหน้าศูนย์บัญชาการและ Game Loop (ยังไม่เริ่มทำงานจนกว่าจะเรียก {@link #start()})
     * ในแต่ละเฟรม เวลาจริงถูกจำกัดไม่เกิน 0.25 วินาทีแล้วคูณด้วยความเร็วเกม
     *
     * @param gameManager ตัวจัดการตรรกะเกม
     * @throws IllegalArgumentException ถ้า {@code gameManager} เป็น {@code null}
     */
    public BlueprintScreen(GameManager gameManager) {

        if (gameManager == null) throw new IllegalArgumentException("GameManager cannot be null.");
        this.gameManager = gameManager;

        missionResultScreen = new MissionResultScreen(gameManager, this::restartMission);
        howToPlayDialog = new HowToPlayDialog(this::pauseGameForHelp, this::resumeGameAfterHelp);
        securityTerminal = new SecurityTerminal(gameManager, this::closeTerminal, this::requestVeteranAssistance, this::openSignalMiniGame, this::handleTerminalRoomUpdated);
        spaceBackground = new SpaceBackground(true);
        meteorLayer = new Pane();
        meteorLayer.setMouseTransparent(true);
        meteorField = new MeteorField(meteorLayer, 2.2, 2.0);
        getChildren().addAll(spaceBackground, meteorLayer, createMainLayout(), terminalLayer, miniGameLayer, missionResultScreen, howToPlayDialog);;

        configureOverlayLayers();
        updateMissionDisplay();
        refreshCrewCount();

        gameTimer = new AnimationTimer() {

            @Override
            public void handle(long now) {

                if (missionFinished) return;
                if (previousFrame != 0) {

                    double elapsed = Math.min((now - previousFrame) / 1_000_000_000.0, 0.25);
                    double scaledElapsed = elapsed * speedController.getSpeed();
                    if (scaledElapsed > 0) {
                        gameManager.update(scaledElapsed);
                        missionRemaining = Math.max(0, missionRemaining - scaledElapsed);
                        shipMap.updateRooms();
                        refreshTerminal();
                        refreshCrewCount();
                        updateMissionDisplay();
                        updateMilestoneMessage();
                        if (missionRemaining <= 0) {
                            finishMission();
                        }
                    }
                }

                previousFrame = now;
            }
        };
    }

    /** เริ่ม Game Loop และแอนิเมชันอุกกาบาต ไม่ทำอะไรถ้าภารกิจจบแล้ว */
    public void start() {

        if (missionFinished) return;
        previousFrame = 0;
        gameTimer.start();
        meteorField.start();
        gameTimerActive = true;
    }

    /** หยุด Game Loop แอนิเมชันทั้งหมด และมินิเกมที่เปิดอยู่ */
    public void stop() {

        gameTimer.stop();
        meteorField.stop();
        gameTimerActive = false;
        shouldResumeAfterHelp = false;

        securityTerminal.stopTerminalGlow();
        spaceBackground.stopAnimations();

        if (activeMiniGame != null) activeMiniGame.dispose();
    }

    /**
     * สร้างเลย์เอาต์หลัก: แถบหัว (ชื่อ ตัวจับเวลา ปุ่มความเร็ว จำนวนลูกเรือ) และแผนผังยาน
     *
     * @return โหนดเลย์เอาต์หลัก
     */
    private Node createMainLayout() {

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(16, 28, 16, 28));
        layout.setStyle("-fx-background-color: transparent;");

        Label title = new Label("COMMAND CENTER");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setStyle("-fx-letter-spacing: 3px;");

        Label subtitle = new Label("FINAL MINUTES : THE LAST WIND");
        subtitle.setTextFill(Color.rgb(255, 255, 255, 0.78));
        subtitle.setFont(Font.font("Arial", 9));
        subtitle.setStyle("-fx-letter-spacing: 1.7px;");

        VBox titleBlock = new VBox(6, title, subtitle);
        titleBlock.setAlignment(Pos.CENTER_LEFT);

        Label rescueTitle = new Label("RESCUE FLEET ARRIVAL");
        rescueTitle.setTextFill(Color.rgb(255, 255, 255, 0.88));
        rescueTitle.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        rescueTitle.setStyle("-fx-letter-spacing: 2px;");

        missionTimerLabel.setTextFill(Color.WHITE);
        missionTimerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 43));
        missionTimerLabel.setStyle("-fx-letter-spacing: 3px;");

        missionProgress.setMaxWidth(330);
        missionProgress.setPrefWidth(330);
        missionProgress.setPrefHeight(5);
        missionProgress.setStyle("-fx-accent: #ffffff;" + "-fx-control-inner-background: rgba(255,255,255,0.16);");

        missionMessageLabel.setTextFill(Color.rgb(255, 255, 255, 0.78));
        missionMessageLabel.setFont(Font.font("Arial", 9));
        missionMessageLabel.setStyle("-fx-letter-spacing: 0.8px;");

        VBox missionBlock = new VBox(3, rescueTitle, missionTimerLabel, missionProgress, missionMessageLabel);
        missionBlock.setAlignment(Pos.CENTER);

        Label crewCaption = new Label("SURVIVING CREW");
        crewCaption.setTextFill(Color.rgb(255, 255, 255, 0.82));
        crewCaption.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        crewCaption.setStyle("-fx-letter-spacing: 1.5px;");

        crewLabel.setTextFill(Color.WHITE);
        crewLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        VBox crewBlock = new VBox(7, crewCaption, crewLabel);
        crewBlock.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(titleBlock);
        header.setCenter(missionBlock);

        VBox rightBlock = new VBox(10, speedController.getButton(), crewBlock);
        rightBlock.setAlignment(Pos.CENTER_RIGHT);

        header.setRight(rightBlock);
        header.setPadding(new Insets(12, 14, 14, 14));
        header.setStyle(
                "-fx-background-color: rgba(15,20,30,0.52);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(220,220,255,0.48);" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, " +
                        "rgba(180,170,255,0.13), 16, 0.15, 0, 0);"
        );

        layout.setTop(header);

        shipMap = new ShipMapView(gameManager, this::openTerminal, () -> terminalOpen || missionFinished, this::roomTimerText);

        BorderPane.setMargin(shipMap, new Insets(10, 0, 8, 0));
        layout.setCenter(shipMap);

        Label footer = new Label("DEFENSE NETWORK");
        footer.setTextFill(Color.rgb(255, 255, 255, 0.76));
        footer.setFont(Font.font("Arial", 9));
        footer.setStyle("-fx-letter-spacing: 1.1px;");
        footer.setPadding(new Insets(10, 8, 2, 8));
        layout.setBottom(footer);

        return layout;
    }

    /** ตั้งค่าเลเยอร์ Terminal และมินิเกมให้ซ่อนไว้และดักการคลิกที่พื้นหลัง */
    private void configureOverlayLayers() {

        terminalLayer.setVisible(false);
        terminalLayer.setOpacity(0);
        terminalLayer.setStyle("-fx-background-color: rgba(0,0,0,0.22);");
        terminalLayer.setPickOnBounds(true);
        terminalLayer.setOnMouseClicked(event -> event.consume());

        miniGameLayer.setVisible(false);

        miniGameLayer.setStyle("-fx-background-color: rgba(0,0,0,0.18);");
        miniGameLayer.setPickOnBounds(true);
        miniGameLayer.setOnMouseClicked(event -> event.consume());
    }

    /**
     * เปิด Security Terminal ของห้องพร้อมแอนิเมชันขยายจากตำแหน่งการ์ดห้อง
     * ไม่ทำอะไรถ้า Terminal เปิดอยู่แล้วหรือภารกิจจบแล้ว
     *
     * @param room ห้องที่ผู้เล่นคลิก
     */
    private void openTerminal(Room room) {

        if (terminalOpen || missionFinished || room == null) return;
        terminalOpen = true;
        securityTerminal.open(room);
        refreshTerminal();

        RoomCardView card = shipMap.getRoomCard(room);
        if (card != null) {

            Point2D sceneCenter = card.localToScene(card.getBoundsInLocal().getWidth() / 2, card.getBoundsInLocal().getHeight() / 2);
            Point2D localCenter = sceneToLocal(sceneCenter);

            terminalOrigin = new Point2D(localCenter.getX() - getWidth() / 2, localCenter.getY() - getHeight() / 2);

        } else {
            terminalOrigin = Point2D.ZERO;
        }

        securityTerminal.setScaleX(0.08);
        securityTerminal.setScaleY(0.08);
        securityTerminal.setTranslateX(terminalOrigin.getX());
        securityTerminal.setTranslateY(terminalOrigin.getY());

        terminalLayer.getChildren().setAll(securityTerminal);
        terminalLayer.setVisible(true);

        securityTerminal.startTerminalGlow();

        FadeTransition dim = new FadeTransition(Duration.millis(160), terminalLayer);
        dim.setFromValue(0);
        dim.setToValue(1);

        ScaleTransition scale = new ScaleTransition(Duration.millis(200), securityTerminal);
        scale.setToX(1);
        scale.setToY(1);

        TranslateTransition move = new TranslateTransition(Duration.millis(200), securityTerminal);
        move.setToX(0);
        move.setToY(0);

        new ParallelTransition(dim, scale, move).play();
    }

    /** ปิด Security Terminal พร้อมแอนิเมชันย่อกลับไปที่การ์ดห้อง */
    private void closeTerminal() {

        if (!terminalOpen) return;
        terminalOpen = false;
        securityTerminal.stopTerminalGlow();

        ScaleTransition scale = new ScaleTransition(Duration.millis(300), securityTerminal);
        scale.setToX(0.08);
        scale.setToY(0.08);

        TranslateTransition move = new TranslateTransition(Duration.millis(300), securityTerminal);
        move.setToX(terminalOrigin.getX());
        move.setToY(terminalOrigin.getY());

        FadeTransition dim = new FadeTransition(Duration.millis(280), terminalLayer);
        dim.setToValue(0);

        ParallelTransition transition = new ParallelTransition(scale, move, dim);

        transition.setOnFinished(event -> {
            terminalLayer.setVisible(false);
            terminalLayer.getChildren().clear();

            securityTerminal.setTranslateX(0);
            securityTerminal.setTranslateY(0);
            securityTerminal.setScaleX(1);
            securityTerminal.setScaleY(1);

            securityTerminal.clearSelection();
        });
        transition.play();
    }

    /** รีเฟรชข้อมูลใน Terminal ถ้าเปิดอยู่ */
    private void refreshTerminal() {
        if (terminalOpen) securityTerminal.refresh();
    }

    /** อัปเดตแผนที่และจำนวนลูกเรือเมื่อข้อมูลห้องใน Terminal เปลี่ยน */
    private void handleTerminalRoomUpdated() {
        shipMap.updateRooms();
        refreshCrewCount();
    }

    /** ใช้ Crew Assistance ของ Veteran Quarters ที่เลือกอยู่ แล้วแสดงข้อความยืนยัน */
    private void requestVeteranAssistance() {
        Room room = securityTerminal.getSelectedRoom();

        if (!(room instanceof VeteranQuarters veteran)) return;
        if (veteran.getStatus() == RoomStatus.BREACHED || veteran.isAssistanceUsed()) return;

        veteran.requestAssistance();
        securityTerminal.setMessage("CREW ASSISTANCE CONFIRMED  :  " + "+60 SECONDS OF PROTECTION ADDED.");
        securityTerminal.refresh();
        shipMap.updateRooms();
    }

    /** เปิดมินิเกม Signal Routing ของ Security Control ถ้าพร้อมเล่น */
    private void openSignalMiniGame() {
        Room room = securityTerminal.getSelectedRoom();

        if (!(room instanceof SecurityControl security)) return;
        if (!security.isMiniGameAvailable()) return;

        SignalSequencePane pane = new SignalSequencePane(
                security, () -> {
                    securityTerminal.setMessage("SIGNAL ROUTED  :  " + "+60 SECONDS OF PROTECTION ADDED.");
                    securityTerminal.refresh();
                    shipMap.updateRooms();
                }, () -> {
                    if (activeMiniGame != null) activeMiniGame.dispose();
                    activeMiniGame = null;
                    miniGameLayer.getChildren().clear();
                    miniGameLayer.setVisible(false);
                }
        );

        activeMiniGame = pane;
        miniGameLayer.getChildren().setAll(pane);
        miniGameLayer.setVisible(true);
    }

    /** อัปเดตข้อความจำนวนลูกเรือรอดชีวิต / ทั้งหมด */
    private void refreshCrewCount() {crewLabel.setText(gameManager.getSurvivingCrewCount() + " / " + gameManager.getTotalCrewCount());}

    /** อัปเดตตัวจับเวลาและแถบความคืบหน้า เปลี่ยนเป็นสีแดงเมื่อเหลือไม่เกิน 1 นาที */
    private void updateMissionDisplay() {
        int seconds = (int) Math.ceil(missionRemaining);

        missionTimerLabel.setText(String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60));
        missionProgress.setProgress(missionRemaining / MISSION_DURATION_SECONDS);

        if (missionRemaining <= 60) {
            missionTimerLabel.setTextFill(Color.rgb(255, 145, 150));
            missionProgress.setStyle("-fx-accent: #ff9298;" + "-fx-control-inner-background: rgba(255,255,255,0.16);");
        } else {
            missionTimerLabel.setTextFill(Color.WHITE);
            missionProgress.setStyle("-fx-accent: #ffffff;" + "-fx-control-inner-background: rgba(255,255,255,0.16);");
        }
    }

    /** แสดงข้อความแจ้งเตือนเมื่อเวลาเหลือ 6, 3 และ 1 นาที (ครั้งละหนึ่งครั้ง) */
    private void updateMilestoneMessage() {
        if (!announcedSixMinutes && missionRemaining <= 360) {
            announcedSixMinutes = true;
            missionMessageLabel.setText("06:00 REMAINING  -  " + "RESCUE FLEET HAS CONFIRMED YOUR DISTRESS SIGNAL");
        }

        if (!announcedThreeMinutes && missionRemaining <= 180) {
            announcedThreeMinutes = true;
            missionMessageLabel.setText("03:00 REMAINING  -  " + "RESCUE FLEET IS APPROACHING THE VESSEL");
        }

        if (!announcedOneMinute && missionRemaining <= 60) {
            announcedOneMinute = true;
            missionMessageLabel.setText("WARNING  -  " + "ONE MINUTE UNTIL RESCUE FLEET ARRIVAL");
        }
    }

    /** จบภารกิจ: หยุด Game Loop ปิดหน้าต่างย่อย เล่นเสียงจบภารกิจ และแสดงหน้าสรุปผล */
    private void finishMission() {

        if (missionFinished) return;
        missionFinished = true;
        AudioManager.getInstance().playMissionComplete();
        AudioManager.getInstance().fadeOutMusic(3.0);
        missionRemaining = 0;
        gameTimer.stop();
        gameTimerActive = false;
        shouldResumeAfterHelp = false;

        securityTerminal.stopTerminalGlow();
        miniGameLayer.setVisible(false);
        if (activeMiniGame != null) activeMiniGame.dispose();
        activeMiniGame = null;
        miniGameLayer.getChildren().clear();

        terminalOpen = false;
        terminalLayer.setVisible(false);
        terminalLayer.getChildren().clear();
        securityTerminal.clearSelection();

        updateMissionDisplay();

        missionTimerLabel.setText("00:00");
        missionMessageLabel.setText("RESCUE FLEET ARRIVED  -  MISSION CONCLUDED");

        showMissionResult();
    }

    /** แสดงหน้าสรุปผลภารกิจ */
    private void showMissionResult() {missionResultScreen.show();}

    /** เริ่มภารกิจใหม่: รีเซ็ตเกม ความเร็ว ตัวจับเวลา ข้อความ และเริ่ม Game Loop อีกครั้ง */
    private void restartMission() {
        if (activeMiniGame != null) {
            activeMiniGame.dispose();
            activeMiniGame = null;
        }

        miniGameLayer.getChildren().clear();
        miniGameLayer.setVisible(false);

        securityTerminal.stopTerminalGlow();
        securityTerminal.clearSelection();

        terminalOpen = false;

        terminalLayer.setVisible(false);
        terminalLayer.getChildren().clear();

        securityTerminal.setTranslateX(0);
        securityTerminal.setTranslateY(0);
        securityTerminal.setScaleX(1);
        securityTerminal.setScaleY(1);

        gameManager.resetGame();
        AudioManager.getInstance().playTacticalMapMusic();
        speedController.reset();

        missionRemaining = MISSION_DURATION_SECONDS;
        missionFinished = false;
        previousFrame = 0;

        announcedSixMinutes = false;
        announcedThreeMinutes = false;
        announcedOneMinute = false;

        missionMessageLabel.setText("DISTRESS SIGNAL TRANSMITTED  -  " + "RESCUE FLEET ETA: 07:00");
        updateMissionDisplay();
        refreshCrewCount();
        shipMap.updateRooms();

        missionResultScreen.hide();

        gameTimer.start();
        gameTimerActive = true;
    }

    /**
     * คืนเวลาคงเหลือรูปแบบ {@code mm:ss} หรือ {@code LOST} ถ้าห้อง BREACHED
     *
     * @param room ห้องที่ต้องการ
     * @return เวลาคงเหลือรูปแบบ {@code mm:ss} หรือ {@code LOST} ถ้าห้อง BREACHED
     */
    private String roomTimerText(Room room) {
        if (room.getStatus() == RoomStatus.BREACHED) return "LOST";
        double time = room.getStatus() == RoomStatus.CRITICAL ? room.getCriticalTime() : room.getProtectionTime();
        int seconds = Math.max(0, (int) Math.ceil(time));

        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    /** หยุด Game Loop ชั่วคราวเมื่อเปิดคู่มือ และจำไว้ว่าต้องเล่นต่อหรือไม่ */
    private void pauseGameForHelp() {
        shouldResumeAfterHelp = gameTimerActive;
        if (shouldResumeAfterHelp) {
            gameTimer.stop();
            gameTimerActive = false;
        }
    }

    /** เล่นต่อหลังปิดคู่มือ ถ้าก่อนหน้านั้นเกมกำลังเดินอยู่ */
    private void resumeGameAfterHelp() {
        if (shouldResumeAfterHelp && !missionFinished) {
            previousFrame = 0;
            gameTimer.start();
            gameTimerActive = true;
        }
        shouldResumeAfterHelp = false;
    }
}
