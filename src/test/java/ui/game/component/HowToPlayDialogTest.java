package ui.game.component;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import javafx.scene.control.Button;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HowToPlayDialogTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    @Test
    void shouldStartClosed()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            HowToPlayDialog dialog = new HowToPlayDialog(null, null);

            assertFalse(dialog.isOpen());
        });
    }

    @Test
    void shouldOpenAndCallOnOpen()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            AtomicInteger openCount = new AtomicInteger();

            HowToPlayDialog dialog = new HowToPlayDialog(
                    openCount::incrementAndGet,
                    null
            );

            dialog.open();

            assertTrue(dialog.isOpen());
            assertEquals(1, openCount.get());
        });
    }

    @Test
    void shouldCloseAndCallOnClose()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            AtomicInteger closeCount = new AtomicInteger();

            HowToPlayDialog dialog = new HowToPlayDialog(
                    null,
                    closeCount::incrementAndGet
            );

            dialog.open();
            dialog.close();

            assertFalse(dialog.isOpen());
            assertEquals(1, closeCount.get());
        });
    }

    @Test
    void shouldNotCallCallbacksWhenOpeningOrClosingRepeatedly()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            AtomicInteger openCount = new AtomicInteger();
            AtomicInteger closeCount = new AtomicInteger();

            HowToPlayDialog dialog = new HowToPlayDialog(
                    openCount::incrementAndGet,
                    closeCount::incrementAndGet
            );

            dialog.open();
            dialog.open();

            assertEquals(1, openCount.get());

            dialog.close();
            dialog.close();

            assertEquals(1, closeCount.get());
        });
    }

    @Test
    void shouldOpenWhenHelpButtonIsClicked()
            throws InterruptedException, ExecutionException {

        FxTestSupport.runAndWait(() -> {
            AtomicInteger openCount = new AtomicInteger();

            HowToPlayDialog dialog = new HowToPlayDialog(
                    openCount::incrementAndGet,
                    null
            );

            Button helpButton = (Button) dialog.getChildren().get(0);

            helpButton.fire();

            assertTrue(dialog.isOpen());
            assertEquals(1, openCount.get());
        });
    }
}
