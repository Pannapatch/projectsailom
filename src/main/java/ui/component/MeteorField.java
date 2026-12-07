package ui.component;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MeteorField {

    private final Pane layer;
    private final Random random = new Random();

    private final double minimumDelay;
    private final double delayVariation;

    private final List<Animation> activeAnimations = new ArrayList<>();

    private boolean running;
    private PauseTransition nextMeteor;

    public MeteorField(Pane layer) {
        this(layer, 2.8, 2.7);
    }

    public MeteorField(Pane layer, double minimumDelay, double delayVariation) {
        this.layer = layer;
        this.minimumDelay = minimumDelay;
        this.delayVariation = delayVariation;
        this.layer.setMouseTransparent(true);
    }

    public void start() {
        if (running) return;
        running = true;
        scheduleNextMeteor();
    }

    public void stop() {
        running = false;

        if (nextMeteor != null) {
            nextMeteor.stop();
            nextMeteor = null;
        }

        for (Animation animation : new ArrayList<>(activeAnimations)) animation.stop();
        activeAnimations.clear();
        layer.getChildren().clear();
    }

    private void scheduleNextMeteor() {
        if (!running) return;

        nextMeteor = new PauseTransition(Duration.seconds(minimumDelay + random.nextDouble() * delayVariation));
        activeAnimations.add(nextMeteor);

        nextMeteor.setOnFinished(event -> {
            activeAnimations.remove(nextMeteor);
            if (!running) return;
            createMeteor();
            scheduleNextMeteor();
        });
        nextMeteor.play();
    }

    private void createMeteor() {
        double width = layer.getWidth();
        double height = layer.getHeight();

        if (!running || width <= 0 || height <= 0) return;

        double startX = width * (0.05 + random.nextDouble() * 0.65);

        double startY = -35;

        double horizontalDistance = width * (0.25 + random.nextDouble() * 0.15);

        double verticalDistance = height * (0.65 + random.nextDouble() * 0.2);

        horizontalDistance += random.nextDouble() * 70 - 35;

        double dx = horizontalDistance;
        double dy = verticalDistance;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0) return;

        double directionX = dx / distance;
        double directionY = dy / distance;

        double tailLength = 55 + random.nextDouble() * 25;

        Line tail = new Line(-directionX * tailLength, -directionY * tailLength, 0, 0);

        tail.setStroke(
                new LinearGradient(
                        -directionX * tailLength,
                        -directionY * tailLength,
                        0,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.TRANSPARENT),
                        new Stop(0.65, Color.rgb(225, 230, 240, 0.4)),
                        new Stop(1, Color.rgb(255, 255, 255, 0.95))
                )
        );

        tail.setStrokeWidth(1.1);

        Circle head = new Circle(1.3, Color.WHITE);
        head.setEffect(new javafx.scene.effect.Glow(0.65));

        Group meteor = new Group(tail, head);
        meteor.setLayoutX(startX);
        meteor.setLayoutY(startY);
        meteor.setOpacity(0);

        layer.getChildren().add(meteor);

        double duration = 3.2 + random.nextDouble() * 1.8;

        TranslateTransition movement = new TranslateTransition(Duration.seconds(duration), meteor);
        movement.setToX(dx);
        movement.setToY(dy);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.25), meteor);

        fadeIn.setFromValue(0);
        fadeIn.setToValue(0.9);

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.35), meteor);

        fadeOut.setFromValue(0.9);
        fadeOut.setToValue(0);

        PauseTransition visiblePause = new PauseTransition(Duration.seconds(duration - 0.6));
        SequentialTransition visibility = new SequentialTransition(fadeIn, visiblePause, fadeOut);
        ParallelTransition animation = new ParallelTransition(movement, visibility);

        activeAnimations.add(animation);

        animation.setOnFinished(event -> {
            layer.getChildren().remove(meteor);
            activeAnimations.remove(animation);
        });

        animation.play();
    }
}
