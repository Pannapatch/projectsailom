package ui.game.component;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GameSpeedController {

    private double speed = 1.0;
    private final Button speedButton = new Button();

    public GameSpeedController() {
        speedButton.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        speedButton.setTextFill(javafx.scene.paint.Color.WHITE);
        speedButton.setPadding(new Insets(8, 14, 8, 14));

        updateButton();

        speedButton.setOnAction(event -> toggleSpeed());
    }

    private void toggleSpeed() {
        speed = (speed == 1.0) ? 10.0 : 1.0;
        updateButton();
    }

    private void updateButton() {
        speedButton.setText("SPEED: " + (int) speed + "x");
        if (speed == 3.0) {speedButton.setStyle(
                    "-fx-background-color: rgba(145,85,35,0.95);" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: rgba(255,195,110,0.95);" +
                            "-fx-border-radius: 5;" +
                            "-fx-border-width: 1.5;" +
                            "-fx-cursor: hand;"
            );
        } else {speedButton.setStyle(
                    "-fx-background-color: rgba(30,60,80,0.9);" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: rgba(120,190,220,0.8);" +
                            "-fx-border-radius: 5;" +
                            "-fx-border-width: 1;" +
                            "-fx-cursor: hand;"
            );
        }
    }

    public double getSpeed() {
        return speed;
    }
    public Button getButton() {
        return speedButton;
    }

    public void reset() {
        speed = 1.0;
        updateButton();
    }
}
