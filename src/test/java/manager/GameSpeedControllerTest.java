package manager;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ExecutionException;

import javafx.scene.control.Button;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ui.game.component.FxTestSupport;

class GameSpeedControllerTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void shouldStartAtNormalSpeed()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            GameSpeedController controller = new GameSpeedController();

            assertEquals(1.0, controller.getSpeed());
            assertEquals("SPEED: 1x", controller.getButton().getText());
        });
    }

    @Test
    void shouldToggleBetweenNormalAndFastSpeed()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            GameSpeedController controller = new GameSpeedController();
            Button button = controller.getButton();

            button.fire();

            assertEquals(10.0, controller.getSpeed());
            assertEquals("SPEED: 10x", button.getText());

            button.fire();

            assertEquals(1.0, controller.getSpeed());
            assertEquals("SPEED: 1x", button.getText());
        });
    }

    @Test
    void shouldResetSpeedToNormal()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            GameSpeedController controller = new GameSpeedController();

            controller.getButton().fire();

            controller.reset();

            assertEquals(1.0, controller.getSpeed());
            assertEquals("SPEED: 1x", controller.getButton().getText());
        });
    }

    @Test
    void shouldKeepNormalSpeedWhenResetRepeatedly()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            GameSpeedController controller = new GameSpeedController();

            controller.reset();
            controller.reset();

            assertEquals(1.0, controller.getSpeed());
            assertEquals("SPEED: 1x", controller.getButton().getText());
        });
    }
}
