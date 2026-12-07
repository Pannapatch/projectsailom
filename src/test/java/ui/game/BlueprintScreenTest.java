package ui.game;

import javafx.application.Platform;
import manager.GameManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class BlueprintScreenTest {

    @BeforeAll
    static void startJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(latch::countDown);
        }

        latch.await();
    }

    private void runOnFxThread(Runnable action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        FutureTask<Void> task = new FutureTask<>(() -> {
            action.run();
            return null;
        });

        Platform.runLater(task);
        task.get();
    }

    @Test
    void shouldCreateScreenWithValidGameManager() throws Exception {
        runOnFxThread(() -> {
            BlueprintScreen screen = new BlueprintScreen(new GameManager());

            assertNotNull(screen);
            assertFalse(screen.getChildren().isEmpty());
        });
    }

    @Test
    void shouldThrowExceptionWhenGameManagerIsNull() throws Exception {
        runOnFxThread(() ->
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new BlueprintScreen(null)
                )
        );
    }

    @Test
    void shouldStartAndStopWithoutThrowingException() throws Exception {
        runOnFxThread(() -> {
            BlueprintScreen screen = new BlueprintScreen(new GameManager());

            assertDoesNotThrow(screen::start);
            assertDoesNotThrow(screen::stop);
        });
    }

    @Test
    void shouldAllowStopToBeCalledMoreThanOnce() throws Exception {
        runOnFxThread(() -> {
            BlueprintScreen screen = new BlueprintScreen(new GameManager());

            screen.start();

            assertDoesNotThrow(() -> {
                screen.stop();
                screen.stop();
            });
        });
    }

    @Test
    void shouldAllowScreenToStartAgainAfterStopping() throws Exception {
        runOnFxThread(() -> {
            BlueprintScreen screen = new BlueprintScreen(new GameManager());

            screen.start();
            screen.stop();

            assertDoesNotThrow(screen::start);
            screen.stop();
        });
    }
}
