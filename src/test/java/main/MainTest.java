
package main;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @BeforeAll
    static void startJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        } catch (IllegalStateException e) {
            Platform.runLater(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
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
    void shouldInitializeApplicationAndStopSuccessfully() throws Exception {
        runOnFxThread(() -> {
            Main main = new Main();
            Stage stage = new Stage();

            try {
                main.start(stage);

                assertEquals(
                        "FINAL MINUTES: THE LAST WIND",
                        stage.getTitle()
                );

                assertEquals(900, stage.getMinWidth(), 0.001);
                assertEquals(600, stage.getMinHeight(), 0.001);

                assertTrue(stage.isShowing());

                Scene scene = stage.getScene();

                assertNotNull(scene);
                assertInstanceOf(StackPane.class, scene.getRoot());

                StackPane root = (StackPane) scene.getRoot();

                assertEquals(2, root.getChildren().size());

                assertTrue(root.getChildren().get(0).isVisible());
                assertFalse(root.getChildren().get(1).isVisible());

                assertEquals(
                        0,
                        root.getChildren().get(1).getOpacity(),
                        0.001
                );

            } finally {
                main.stop();
                stage.close();
            }
        });
    }
}
