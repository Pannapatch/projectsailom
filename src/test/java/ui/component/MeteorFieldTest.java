package ui.component;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

class MeteorFieldTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void shouldInitializeWithDefaultSettings()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            Pane layer = new Pane();

            MeteorField meteorField = new MeteorField(layer);

            assertTrue(layer.isMouseTransparent());

            meteorField.stop();
        });
    }

    @Test
    void shouldInitializeWithCustomDelay()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            Pane layer = new Pane();

            MeteorField meteorField = new MeteorField(
                    layer,
                    1.5,
                    2.0
            );

            assertTrue(layer.isMouseTransparent());

            meteorField.stop();
        });
    }

    @Test
    void shouldStartAndStopWithoutErrors()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            Pane layer = new Pane();
            MeteorField meteorField = new MeteorField(layer);

            assertDoesNotThrow(meteorField::start);

            meteorField.stop();

            assertTrue(layer.getChildren().isEmpty());
        });
    }

    @Test
    void shouldAllowRepeatedStartAndStop()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            Pane layer = new Pane();
            MeteorField meteorField = new MeteorField(layer);

            meteorField.start();
            meteorField.start();

            assertDoesNotThrow(meteorField::stop);
            assertDoesNotThrow(meteorField::stop);

            assertTrue(layer.getChildren().isEmpty());
        });
    }

    @Test
    void shouldClearLayerChildrenWhenStopped()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            Pane layer = new Pane();
            MeteorField meteorField = new MeteorField(layer);

            layer.getChildren().add(new Circle(10));

            assertFalse(layer.getChildren().isEmpty());

            meteorField.stop();

            assertTrue(layer.getChildren().isEmpty());
        });
    }
}
