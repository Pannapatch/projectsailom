package ui.menu;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartScreenTest {

    @BeforeAll
    static void startJavaFX() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    private Button findStartButton(Parent parent) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof Button button
                    && "START GAME".equals(button.getText())) {
                return button;
            }

            if (node instanceof Parent child) {
                Button result = findStartButton(child);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    @Test
    void shouldCreateScreenWithRootPane() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StartScreen screen = new StartScreen(null);

            assertNotNull(screen.getRoot());
            assertInstanceOf(StackPane.class, screen.getRoot());

            screen.stop();
        });
    }

    @Test
    void shouldCreateAllMainScreenLayers() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StartScreen screen = new StartScreen(null);

            // Background, meteor layer, start content, story screen
            assertEquals(4, screen.getRoot().getChildren().size());

            screen.stop();
        });
    }

    @Test
    void shouldCreateStartGameButton() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StartScreen screen = new StartScreen(null);

            Button button = findStartButton(screen.getRoot());

            assertNotNull(button);
            assertEquals("START GAME", button.getText());
            assertFalse(button.isDisabled());

            screen.stop();
        });
    }

    @Test
    void shouldKeepStoryScreenHiddenInitially() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StartScreen screen = new StartScreen(null);

            Node storyScreen = screen.getRoot()
                    .getChildren()
                    .get(3);

            assertFalse(storyScreen.isVisible());

            screen.stop();
        });
    }

    @Test
    void shouldAllowStopToBeCalledMoreThanOnce() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StartScreen screen = new StartScreen(null);

            assertDoesNotThrow(() -> {
                screen.stop();
                screen.stop();
            });
        });
    }
}
