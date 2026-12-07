package ui.game.component;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import manager.GameManager;
import model.Room;
import model.SecurityControl;
import model.VeteranQuarters;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SecurityTerminalTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
    }

    private Button findButton(Parent parent, String text) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof Button button && button.getText().equals(text)) {
                return button;
            }

            if (node instanceof Parent child) {
                Button result = findButton(child, text);
                if (result != null) return result;
            }
        }
        return null;
    }

    private Label findLabel(Parent parent, String text) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof Label label && label.getText().equals(text)) {
                return label;
            }

            if (node instanceof Parent child) {
                Label result = findLabel(child, text);
                if (result != null) return result;
            }
        }
        return null;
    }

    @Test
    void constructorShouldThrowWhenGameManagerIsNull() throws Exception {
        FxTestSupport.runAndWait(() ->
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new SecurityTerminal(null, null, null, null, null)
                )
        );
    }

    @Test
    void openShouldSelectRoomAndDisplayItsInformation() throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();
            SecurityTerminal terminal =
                    new SecurityTerminal(manager, null, null, null, null);

            Room room = manager.getRooms().get(0);

            terminal.open(room);

            assertSame(room, terminal.getSelectedRoom());
            assertNotNull(findLabel(
                    terminal,
                    room.getName().toUpperCase() + "  //  " +
                            room.getStatus() + "  //  " +
                            room.getCrewCount() + " CREW"
            ));

            terminal.clearSelection();
        });
    }

    @Test
    void openShouldIgnoreNullRoom() throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();
            SecurityTerminal terminal =
                    new SecurityTerminal(manager, null, null, null, null);

            Room room = manager.getRooms().get(0);
            terminal.open(room);
            terminal.open(null);

            assertSame(room, terminal.getSelectedRoom());

            terminal.clearSelection();
        });
    }

    @Test
    void clearSelectionShouldRemoveSelectedRoom() throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();
            SecurityTerminal terminal =
                    new SecurityTerminal(manager, null, null, null, null);

            terminal.open(manager.getRooms().get(0));
            terminal.clearSelection();

            assertNull(terminal.getSelectedRoom());
        });
    }

    @Test
    void veteranAssistanceButtonShouldOnlyBeVisibleForVeteranQuarters()
            throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();
            SecurityTerminal terminal =
                    new SecurityTerminal(manager, null, null, null, null);

            VeteranQuarters veteran = manager.getRooms().stream()
                    .filter(VeteranQuarters.class::isInstance)
                    .map(VeteranQuarters.class::cast)
                    .findFirst()
                    .orElseThrow();

            Room normalRoom = manager.getRooms().get(0);

            terminal.open(normalRoom);

            Button assistButton = findButton(
                    terminal,
                    "REQUEST CREW ASSISTANCE (+60 SEC)"
            );

            assertNotNull(assistButton);
            assertFalse(assistButton.isVisible());

            terminal.open(veteran);

            assertTrue(assistButton.isVisible());

            terminal.clearSelection();
        });
    }

    @Test
    void miniGameButtonShouldOnlyBeVisibleForSecurityControl()
            throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();
            SecurityTerminal terminal =
                    new SecurityTerminal(manager, null, null, null, null);

            SecurityControl security = manager.getRooms().stream()
                    .filter(SecurityControl.class::isInstance)
                    .map(SecurityControl.class::cast)
                    .findFirst()
                    .orElseThrow();

            terminal.open(manager.getRooms().get(0));

            Button miniGameButton = findButton(
                    terminal,
                    "OPEN SIGNAL ROUTING (+60 SEC)"
            );

            assertNotNull(miniGameButton);
            assertFalse(miniGameButton.isVisible());

            terminal.open(security);

            assertTrue(miniGameButton.isVisible());
            assertFalse(miniGameButton.isDisabled());

            terminal.clearSelection();
        });
    }

    @Test
    void miniGameButtonShouldBeDisabledDuringCooldown() throws Exception {
        FxTestSupport.runAndWait(() -> {
            GameManager manager = new GameManager();

            SecurityControl security = manager.getRooms().stream()
                    .filter(SecurityControl.class::isInstance)
                    .map(SecurityControl.class::cast)
                    .findFirst()
                    .orElseThrow();

            assertTrue(security.completeMiniGame());

            SecurityTerminal terminal = new SecurityTerminal(
                    manager, null, null, null, null
            );

            terminal.open(security);

            Button miniGameButton = terminal.lookupAll(".button").stream()
                    .filter(Button.class::isInstance)
                    .map(Button.class::cast)
                    .filter(button -> button.getText().startsWith(
                            "SIGNAL ROUTING RECHARGING"
                    ))
                    .findFirst()
                    .orElse(null);

            assertNotNull(miniGameButton);
            assertTrue(miniGameButton.isDisabled());

            terminal.clearSelection();
        });
    }

    @Test
    void backButtonShouldInvokeCloseCallback() throws Exception {
        FxTestSupport.runAndWait(() -> {
            AtomicInteger closeCount = new AtomicInteger();

            SecurityTerminal terminal = new SecurityTerminal(
                    new GameManager(),
                    closeCount::incrementAndGet,
                    null,
                    null,
                    null
            );

            Button backButton = findButton(
                    terminal,
                    "BACK TO COMMAND CENTER"
            );

            assertNotNull(backButton);
            backButton.fire();

            assertEquals(1, closeCount.get());
        });
    }

    @Test
    void setMessageShouldHandleNullAsEmptyText() throws Exception {
        FxTestSupport.runAndWait(() -> {
            SecurityTerminal terminal = new SecurityTerminal(
                    new GameManager(), null, null, null, null
            );

            terminal.setMessage("Test message");
            assertNotNull(findLabel(terminal, "Test message"));

            terminal.setMessage(null);
            assertNotNull(findLabel(terminal, ""));
        });
    }
}