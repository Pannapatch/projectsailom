package ui.menu;

import javafx.scene.Node;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoryScreenTest {

    @BeforeAll
    static void startJavaFX() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void shouldCreateThreeStoryLabels() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            assertEquals(3, screen.getChildren().size());

            assertInstanceOf(Label.class, screen.getChildren().get(0));
            assertInstanceOf(Label.class, screen.getChildren().get(1));
            assertInstanceOf(Label.class, screen.getChildren().get(2));
        });
    }

    @Test
    void shouldInitiallyBeHidden() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            assertFalse(screen.isVisible());
            assertEquals(0, screen.getOpacity(), 0.001);
        });
    }

    @Test
    void shouldInitiallyHideReadyPrompt() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            Label readyText = (Label) screen.getChildren().get(1);

            assertEquals("ARE YOU READY?", readyText.getText());
            assertFalse(readyText.isVisible());
            assertEquals(0, readyText.getOpacity(), 0.001);
        });
    }

    @Test
    void shouldDisplayContinuePromptInitially() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            Label continueText = (Label) screen.getChildren().get(2);

            assertEquals("CLICK TO CONTINUE", continueText.getText());
            assertTrue(continueText.isMouseTransparent());
        });
    }

    @Test
    void storyTextShouldBeWrappedAndMouseTransparent() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            Label storyText = (Label) screen.getChildren().get(0);

            assertTrue(storyText.isWrapText());
            assertTrue(storyText.isMouseTransparent());
            assertEquals(780, storyText.getMaxWidth(), 0.001);
        });
    }

    @Test
    void readyPromptShouldBeMouseTransparent() throws Exception {
        FxTestSupport.runAndWait(() -> {
            StoryScreen screen = new StoryScreen();

            Label readyText = (Label) screen.getChildren().get(1);

            assertTrue(readyText.isMouseTransparent());
        });
    }
}
