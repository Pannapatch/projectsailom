package ui.menu;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/** หน้าเล่าเรื่อง 6 ประโยค คลิกเพื่ออ่านทีละประโยค แล้วแสดง "ARE YOU READY?" ก่อนเข้าสู่เกม */
public class StoryScreen extends StackPane {

    /** ประโยคเนื้อเรื่องทั้งหมด */
    private final String[] story = {
            "I am the onboard artificial intelligence of an interstellar vessel, entrusted with the safety of this ship and everyone aboard.",
            "For years, I have guided this vessel through the vastness of space, protecting the 150 crew members who call it home.",
            "Without warning, our vessel has been intercepted by an unknown group of hostile raiders. Their identity, motives, and intentions remain a mystery.",
            "The attack has begun. Critical systems are failing, security has been compromised, and six compartments are now at risk of being breached.",
            "I cannot stop the attackers, but I can still protect the crew by securing each compartment and buying them more time.",
            "Protect the crew. Secure the compartments. Keep as many lives as possible from being lost. Every second counts."
    };

    private final Label storyText = new Label();
    private final Label readyText = new Label("ARE YOU READY?");
    private final Label continueText = new Label("CLICK TO CONTINUE");

    /** ลำดับประโยคที่แสดงอยู่ */
    private int currentIndex;
    /** กำลังเล่นแอนิเมชันอยู่ (ไม่รับการคลิก) */
    private boolean transitioning;
    /** กำลังแสดง "ARE YOU READY?" อยู่ */
    private boolean showingReady;

    /** เรียกเมื่อเนื้อเรื่องจบ */
    private Runnable onFinished;

    private FadeTransition promptAnimation;
    private FadeTransition readyPulse;

    /**
     * สร้างหน้าเนื้อเรื่องที่ยังซ่อนอยู่ จนกว่าจะเรียก {@link #start()}
     */
    public StoryScreen() {
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setAlignment(Pos.CENTER);

        storyText.setTextFill(Color.WHITE);
        storyText.setFont(Font.font("Arial", 23));
        storyText.setWrapText(true);
        storyText.setTextAlignment(TextAlignment.CENTER);
        storyText.setAlignment(Pos.CENTER);
        storyText.setMaxWidth(780);
        storyText.setMouseTransparent(true);

        readyText.setTextFill(Color.rgb(220, 235, 255, 0.96));
        readyText.setFont(Font.font("Arial", FontWeight.BOLD, 38));
        readyText.setStyle("-fx-letter-spacing: 5px;");
        readyText.setAlignment(Pos.CENTER);
        readyText.setMouseTransparent(true);
        readyText.setOpacity(0);
        readyText.setVisible(false);

        DropShadow readyGlow = new DropShadow();
        readyGlow.setColor(Color.rgb(145, 195, 255, 0.55));
        readyGlow.setRadius(18);
        readyGlow.setSpread(0.12);
        readyText.setEffect(readyGlow);

        continueText.setTextFill(Color.rgb(220, 225, 235, 0.7));
        continueText.setFont(Font.font("Arial", 11));
        continueText.setMouseTransparent(true);

        StackPane.setAlignment(storyText, Pos.CENTER);
        StackPane.setAlignment(readyText, Pos.CENTER);
        StackPane.setAlignment(continueText, Pos.BOTTOM_RIGHT);

        StackPane.setMargin(continueText, new Insets(0, 45, 35, 0));
        getChildren().addAll(storyText, readyText, continueText);

        promptAnimation = new FadeTransition(Duration.seconds(1.2), continueText);
        promptAnimation.setFromValue(0.3);
        promptAnimation.setToValue(1);
        promptAnimation.setAutoReverse(true);
        promptAnimation.setCycleCount(FadeTransition.INDEFINITE);

        readyPulse = new FadeTransition(Duration.seconds(1.8), readyText);
        readyPulse.setFromValue(0.82);
        readyPulse.setToValue(1.0);
        readyPulse.setAutoReverse(true);
        readyPulse.setCycleCount(FadeTransition.INDEFINITE);

        setOnMouseClicked(event -> advance());
        setVisible(false);
        setOpacity(0);
    }

    /** แสดงหน้าเนื้อเรื่องและเริ่มจากประโยคแรก */
    public void start() {
        currentIndex = 0;
        transitioning = false;
        showingReady = false;

        storyText.setScaleX(1);
        storyText.setScaleY(1);
        storyText.setOpacity(1);
        storyText.setVisible(true);

        readyText.setVisible(false);
        readyText.setOpacity(0);
        readyText.setScaleX(1);
        readyText.setScaleY(1);

        setVisible(true);
        setOpacity(1);

        promptAnimation.playFromStart();
        showSentence();
    }

    /** แสดงประโยคปัจจุบันด้วยการเฟดเข้า */
    private void showSentence() {
        storyText.setText(story[currentIndex]);
        storyText.setOpacity(0);
        storyText.setScaleX(1);
        storyText.setScaleY(1);
        storyText.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.2), storyText);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(event -> transitioning = false);

        transitioning = true;
        fadeIn.play();
    }

    /** ไปยังประโยคถัดไป หน้า "ARE YOU READY?" หรือจบเนื้อเรื่อง ตามลำดับ */
    private void advance() {
        if (transitioning || !isVisible()) return;
        transitioning = true;

        if (showingReady) {
            finishStory();
            return;
        }

        if (currentIndex == story.length - 1) {
            showReadyPrompt();
            return;
        }

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.4), storyText);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(event -> {
            currentIndex++;
            showSentence();
        });
        fadeOut.play();
    }

    /** แสดงข้อความ "ARE YOU READY?" พร้อมแอนิเมชัน */
    private void showReadyPrompt() {
        FadeTransition storyFade = new FadeTransition(Duration.seconds(0.45), storyText);
        storyFade.setToValue(0);
        storyFade.setOnFinished(event -> {
            storyText.setVisible(false);
            readyText.setVisible(true);
            readyText.setOpacity(0);
            readyText.setScaleX(0.92);
            readyText.setScaleY(0.92);

            FadeTransition readyFade = new FadeTransition(Duration.seconds(1.0), readyText);
            readyFade.setFromValue(0);
            readyFade.setToValue(1);

            ScaleTransition readyScale = new ScaleTransition(Duration.seconds(1.0), readyText);
            readyScale.setFromX(0.92);
            readyScale.setFromY(0.92);
            readyScale.setToX(1);
            readyScale.setToY(1);

            ParallelTransition appear = new ParallelTransition(readyFade, readyScale);

            appear.setOnFinished(finishEvent -> {
                showingReady = true;
                transitioning = false;
                readyPulse.playFromStart();
            });

            appear.play();
        });

        storyFade.play();
    }

    /**
     * ซูมข้อความออกแล้วเรียก {@code onFinished}
     */
    private void finishStory() {
        promptAnimation.stop();
        if (readyPulse != null) readyPulse.stop();

        ScaleTransition zoom = new ScaleTransition(Duration.seconds(1.0), readyText);
        zoom.setToX(5.5);
        zoom.setToY(5.5);

        FadeTransition fade = new FadeTransition(Duration.seconds(1.0), readyText);
        fade.setToValue(0);

        ParallelTransition transition = new ParallelTransition(zoom, fade);

        transition.setOnFinished(event -> {
            setVisible(false);
            if (onFinished != null) onFinished.run();
        });

        transition.play();
    }

    /**
     * กำหนดเรียกเมื่อเนื้อเรื่องจบ
     *
     * @param onFinished เรียกเมื่อเนื้อเรื่องจบ
     */
    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }
}
