package ui.game.component;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import model.SecurityControl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignalSequencePaneTest {

    @BeforeAll
    static void setUp() throws InterruptedException {
        FxTestSupport.startToolkit();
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

    @Test
    void constructorShouldThrowWhenSecurityControlIsNull() throws Exception {
        FxTestSupport.runAndWait(() ->
                assertThrows(
                        NullPointerException.class,
                        () -> new SignalSequencePane(null, () -> {}, () -> {})
                )
        );
    }

    @Test
    void availableSecurityControlShouldCreateFiveSignalChoices()
            throws Exception {
        FxTestSupport.runAndWait(() -> {
            SignalSequencePane pane = new SignalSequencePane(
                    new SecurityControl(), () -> {}, () -> {}
            );

            try {
                assertNotNull(findLabel(pane, "10.0s"));

                long signalButtons = pane.lookupAll(".button").stream()
                        .filter(node -> node instanceof Button)
                        .map(Button.class::cast)
                        .filter(button -> button.getText().matches(
                                "●\\n(RED|BLUE|GREEN|YELLOW|PURPLE)"
                        ))
                        .count();

                assertEquals(5, signalButtons);
            } finally {
                pane.dispose();
            }
        });
    }

    @Test
    void breachedSecurityControlShouldShowOfflineStatus()
            throws Exception {
        FxTestSupport.runAndWait(() -> {
            SecurityControl security = new SecurityControl();
            security.update(100_000);

            SignalSequencePane pane = new SignalSequencePane(
                    security, () -> {}, () -> {}
            );

            try {
                assertNotNull(findLabel(pane, "OFFLINE"));
                assertNotNull(findLabel(
                        pane,
                        "ACCESS DENIED // SECURITY CONTROL HAS BEEN BREACHED."
                ));
            } finally {
                pane.dispose();
            }
        });
    }

    @Test
    void securityControlOnCooldownShouldShowRechargingStatus()
            throws Exception {
        FxTestSupport.runAndWait(() -> {
            SecurityControl security = new SecurityControl();

            assertTrue(security.completeMiniGame());

            SignalSequencePane pane = new SignalSequencePane(
                    security, () -> {}, () -> {}
            );

            try {
                assertNotNull(findLabel(pane, "RECHARGING"));
                assertNotNull(findLabel(
                        pane,
                        "SIGNAL ROUTING RECHARGING // READY IN 01:00"
                ));
            } finally {
                pane.dispose();
            }
        });
    }

    @Test
    void disposeShouldNotThrow() throws Exception {
        FxTestSupport.runAndWait(() -> {
            SignalSequencePane pane = new SignalSequencePane(
                    new SecurityControl(), () -> {}, () -> {}
            );

            assertDoesNotThrow(pane::dispose);
        });
    }
}