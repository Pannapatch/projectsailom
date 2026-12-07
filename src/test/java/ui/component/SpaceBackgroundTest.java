package ui.component;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.scene.image.ImageView;

class SpaceBackgroundTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void shouldCreateDefaultBackground()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            SpaceBackground background = new SpaceBackground();

            assertNotNull(background);
            assertEquals(4, background.getChildren().size());
            assertInstanceOf(
                    ImageView.class,
                    background.getChildren().get(0)
            );

            assertDoesNotThrow(background::stopAnimations);
        });
    }

    @Test
    void shouldCreateBlueprintBackground()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            SpaceBackground background = new SpaceBackground(true);

            assertNotNull(background);
            assertEquals(4, background.getChildren().size());

            assertDoesNotThrow(background::stopAnimations);
        });
    }

    @Test
    void shouldCreateBackgroundUsingCustomImagePath()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            SpaceBackground background =
                    new SpaceBackground("/images/ship_background.jpg");

            assertNotNull(background);
            assertInstanceOf(
                    ImageView.class,
                    background.getChildren().get(0)
            );

            background.stopAnimations();
        });
    }

    @Test
    void shouldRejectMissingBackgroundImage()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new SpaceBackground("/images/missing.jpg")
            );
        });
    }

    @Test
    void shouldAllowStoppingAnimationsMultipleTimes()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            SpaceBackground background = new SpaceBackground();

            assertDoesNotThrow(background::stopAnimations);
            assertDoesNotThrow(background::stopAnimations);
        });
    }
}
