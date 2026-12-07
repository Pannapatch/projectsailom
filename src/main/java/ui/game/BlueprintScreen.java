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
import model.Room;
import model.RoomStatus;
import model.SecurityControl;
import model.VeteranQuarters;
import ui.component.MeteorField;
import ui.component.SpaceBackground;
import ui.game.component.GameSpeedController;
import ui.game.component.HowToPlayDialog;
import ui.game.component.SecurityTerminal;
import ui.game.component.SignalSequencePane;
import ui.game.shipmap.RoomCardView;
import ui.game.shipmap.ShipMapView;
import ui.game.component.MissionResultScreen;

import java.util.Locale;

public class BlueprintScreen extends StackPane {

    private static final double MISSION_DURATION_SECONDS = 7 * 60;

    private final GameManager gameManager;
    private final GameSpeedController speedController = new GameSpeedController();

    private final Label crewLabel = new Label();
    private final Label missionTimerLabel = new Label("07:00");
    private final Label missionMessageLabel = new Label("DISTRESS SIGNAL TRANSMITTED  -  RESCUE FLEET ETA: 07:00");

    private final ProgressBar missionProgress = new ProgressBar(1.0);

    private final StackPane terminalLayer = new StackPane();
    private final StackPane miniGameLayer = new StackPane();

    private final MissionResultScreen missionResultScreen;

    private final SecurityTerminal securityTerminal;
    private final HowToPlayDialog howToPlayDialog;

    private final SpaceBackground spaceBackground;
    private final Pane meteorLayer;
    private final MeteorField meteorField;

    private boolean gameTimerActive;
    private boolean shouldResumeAfterHelp;

    private ShipMapView shipMap;
    private SignalSequencePane activeMiniGame;

    private Point2D terminalOrigin = Point2D.ZERO;

    private long previousFrame;

    private double missionRemaining = MISSION_DURATION_SECONDS;

    private boolean terminalOpen;
    private boolean missionFinished;

    private boolean announcedSixMinutes;
    private boolean announcedThreeMinutes;
    private boolean announcedOneMinute;

    private final AnimationTimer gameTimer;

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

    public void start() {

        if (missionFinished) return;
        previousFrame = 0;
        gameTimer.start();
        meteorField.start();
        gameTimerActive = true;
    }

    public void stop() {

        gameTimer.stop();
        meteorField.stop();
        gameTimerActive = false;
        shouldResumeAfterHelp = false;

        securityTerminal.stopTerminalGlow();
        spaceBackground.stopAnimations();

        if (activeMiniGame != null) activeMiniGame.dispose();
    }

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

    private void refreshTerminal() {
        if (terminalOpen) securityTerminal.refresh();
    }

    private void handleTerminalRoomUpdated() {
        shipMap.updateRooms();
        refreshCrewCount();
    }

    private void requestVeteranAssistance() {
        Room room = securityTerminal.getSelectedRoom();

        if (!(room instanceof VeteranQuarters veteran)) return;
        if (veteran.getStatus() == RoomStatus.BREACHED || veteran.isAssistanceUsed()) return;

        veteran.requestAssistance();
        securityTerminal.setMessage("CREW ASSISTANCE CONFIRMED  :  " + "+60 SECONDS OF PROTECTION ADDED.");
        securityTerminal.refresh();
        shipMap.updateRooms();
    }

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

    private void refreshCrewCount() {crewLabel.setText(gameManager.getSurvivingCrewCount() + " / " + gameManager.getTotalCrewCount());}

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

    private void showMissionResult() {missionResultScreen.show();}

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

    private String roomTimerText(Room room) {
        if (room.getStatus() == RoomStatus.BREACHED) return "LOST";
        double time = room.getStatus() == RoomStatus.CRITICAL ? room.getCriticalTime() : room.getProtectionTime();
        int seconds = Math.max(0, (int) Math.ceil(time));

        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private void pauseGameForHelp() {
        shouldResumeAfterHelp = gameTimerActive;
        if (shouldResumeAfterHelp) {
            gameTimer.stop();
            gameTimerActive = false;
        }
    }

    private void resumeGameAfterHelp() {
        if (shouldResumeAfterHelp && !missionFinished) {
            previousFrame = 0;
            gameTimer.start();
            gameTimerActive = true;
        }
        shouldResumeAfterHelp = false;
    }
}
