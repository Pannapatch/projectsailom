package ui.game.component;

import manager.GameManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MissionResultScreenTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void constructorShouldThrowWhenGameManagerIsNull() throws Exception {
        FxTestSupport.runAndWait(() ->
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new MissionResultScreen(null, () -> {})
                )
        );
    }

    @Test
    void constructorShouldThrowWhenRestartCallbackIsNull() throws Exception {
        FxTestSupport.runAndWait(() ->
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new MissionResultScreen(new GameManager(), null)
                )
        );
    }

    @Test
    void constructorShouldAcceptValidArguments() throws Exception {
        FxTestSupport.runAndWait(() -> {
            assertDoesNotThrow(() ->
                    new MissionResultScreen(new GameManager(), () -> {})
            );
        });
    }
}